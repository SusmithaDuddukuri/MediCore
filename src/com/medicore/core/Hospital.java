package com.medicore.core;

import com.medicore.data.Table;
import com.medicore.data.Validate;
import com.medicore.web.Html;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;
import com.medicore.web.Session;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** The hand-written part: patients, doctors, appointments, billing and the dashboard. */
public final class Hospital {
    static final List<String> GENDERS = List.of("Female", "Male", "Other");
    static final List<String> SPECIALTIES = Stream.concat(Stream.of("General Medicine"),
            com.medicore.modules.Registry.DEPARTMENTS.stream()).toList();
    static final List<String> VISIT_STATUS = List.of("Booked", "Completed", "Cancelled");
    static final List<String> BILL_STATUS = List.of("Unpaid", "Paid");

    private final Table<Patient> patients;
    private final Table<Doctor> doctors;
    private final Table<Appointment> appointments;
    private final Table<Bill> bills;

    public Hospital(Path dir) {
        patients = new Table<>(dir, "core-patients", Patient::encode, Patient::decode);
        doctors = new Table<>(dir, "core-doctors", Doctor::encode, Doctor::decode);
        appointments = new Table<>(dir, "core-appointments", Appointment::encode, Appointment::decode);
        bills = new Table<>(dir, "core-bills", Bill::encode, Bill::decode);
        seed();
    }

    public Table<Doctor> doctors() { return doctors; }
    public Table<Patient> patients() { return patients; }
    public Table<Appointment> appointments() { return appointments; }
    public Table<Bill> bills() { return bills; }

    private void seed() {
        if (patients.count() > 0 || doctors.count() > 0) return;
        patients.save(1, new Patient(1, "Asha Demo", "Female", "1990-04-12", "9000000001", "Sample Street, Pune"));
        patients.save(2, new Patient(2, "Ravi Demo", "Male", "1984-09-30", "9000000002", "Sample Road, Chennai"));
        doctors.save(1, new Doctor(1, "Dr. Meera Sample", "Cardiology", "9000000101", "meera@example.com", "800"));
        doctors.save(2, new Doctor(2, "Dr. Kiran Sample", "General Medicine", "9000000102", "kiran@example.com", "500"));
        appointments.save(1, new Appointment(1, 1, 1, LocalDate.now().plusDays(1).toString(), "10:00", "Check-up", "Booked"));
        appointments.save(2, new Appointment(2, 2, 2, LocalDate.now().toString(), "09:30", "Fever", "Booked"));
        appointments.save(3, new Appointment(3, 1, 1, LocalDate.now().toString(), "11:00", "Follow-up", "Booked"));
        bills.save(1, new Bill(1, 2, LocalDate.now().toString(), "Consultation", "500", "0", "Unpaid"));
    }

    private String patientName(long id) { return patients.find(id).map(Patient::name).orElse("Unknown"); }
    private String doctorName(long id) { return doctors.find(id).map(Doctor::name).orElse("Unknown"); }

    private List<String[]> patientOptions() {
        return patients.all().stream().map(p -> new String[]{Long.toString(p.id()), p.name() + " (#" + p.id() + ")"}).toList();
    }

    private List<String[]> doctorOptions() {
        return doctors.all().stream().map(d -> new String[]{Long.toString(d.id()), d.name() + " - " + d.department()}).toList();
    }

    private static boolean knows(Table<?> table, String id) {
        return id != null && id.matches("\\d{1,18}") && table.find(Long.parseLong(id)).isPresent();
    }

    private static String v(Map<String, String> form, String key) { return form.getOrDefault(key, ""); }

    public void register(Router router) {
        router.get("/", new Dashboards(this)::show);
        patientScreens().register(router);
        doctorScreens().register(router);
        appointmentScreens().register(router);
        billScreens().register(router);
        router.post("/appointments/{id}/complete", r -> {
            synchronized (appointments) {
                Appointment a = appointments.find(r.id()).filter(x -> sees(r.session(), x))
                        .orElseThrow(com.medicore.web.NotFoundException::new);
                if (a.status().equals("Booked"))
                    appointments.save(a.id(), new Appointment(a.id(), a.patientId(), a.doctorId(), a.date(), a.time(),
                            a.reason(), "Completed"));
            }
            r.session().flash("Appointment marked as completed");
            return Response.redirect("/appointments/" + r.id());
        });
        router.post("/bills/{id}/pay", r -> {
            synchronized (bills) {
                Bill b = bills.find(r.id()).orElseThrow(com.medicore.web.NotFoundException::new);
                bills.save(b.id(), new Bill(b.id(), b.patientId(), b.date(), b.description(), b.amount(), b.taxPercent(), "Paid"));
            }
            r.session().flash("Bill marked as paid");
            return Response.redirect("/bills/" + r.id());
        });
    }

    /** Doctors see their own visits, nurses their department's visits, everyone else all. */
    public boolean sees(Session s, Appointment a) {
        if (s.role().equals("DOCTOR")) return a.doctorId() == s.user().doctorId();
        if (s.role().equals("NURSE"))
            return doctors.find(a.doctorId()).map(d -> d.department().equals(s.user().department())).orElse(false);
        return true;
    }

    /** Doctors see only patients who have a visit with them. */
    public boolean sees(Session s, Patient p) {
        return !s.role().equals("DOCTOR")
                || appointments.all().stream().anyMatch(a -> a.patientId() == p.id() && a.doctorId() == s.user().doctorId());
    }

    public String patientLabel(long id) { return patientName(id); }
    public String doctorLabel(long id) { return doctorName(id); }

    private Crud<Patient> patientScreens() {
        return new Crud<>("/patients", "Patient", patients) {
            List<String> columns() { return List.of("Name", "Gender", "Date of birth", "Phone", "Address"); }
            List<String> cells(Patient p) { return List.of(p.name(), p.gender(), p.birthDate(), p.phone(), p.address()); }
            String toFormId(Patient p) { return Long.toString(p.id()); }
            Map<String, String> toForm(Patient p) {
                return new LinkedHashMap<>(Map.of("name", p.name(), "gender", p.gender(), "birthDate", p.birthDate(),
                        "phone", p.phone(), "address", p.address()));
            }
            Map<String, String> validate(Map<String, String> f, long id) {
                Map<String, String> e = new LinkedHashMap<>();
                Validate.text(e, "name", v(f, "name"), 80);
                Validate.choice(e, "gender", v(f, "gender"), GENDERS);
                Validate.date(e, "birthDate", v(f, "birthDate"));
                if (!e.containsKey("birthDate") && LocalDate.parse(v(f, "birthDate")).isAfter(LocalDate.now()))
                    e.put("birthDate", "Date of birth cannot be in the future");
                Validate.phone(e, "phone", v(f, "phone"));
                Validate.text(e, "address", v(f, "address"), 200);
                return e;
            }
            Patient fromForm(long id, Map<String, String> f) {
                return new Patient(id, v(f, "name"), v(f, "gender"), v(f, "birthDate"), v(f, "phone"), v(f, "address"));
            }
            String inputs(Map<String, String> f, Map<String, String> e) {
                return Html.field("name", "Name", "text", v(f, "name"), e.get("name"), true)
                        + Html.select("gender", "Gender", GENDERS, v(f, "gender"), e.get("gender"))
                        + Html.field("birthDate", "Date of birth", "date", v(f, "birthDate"), e.get("birthDate"), true)
                        + Html.field("phone", "Phone", "tel", v(f, "phone"), e.get("phone"), true)
                        + Html.field("address", "Address", "textarea", v(f, "address"), e.get("address"), true);
            }
            @Override boolean visible(Session s, Patient p) { return sees(s, p); }
            @Override String deleteBlocker(long id) {
                boolean used = appointments.all().stream().anyMatch(a -> a.patientId() == id)
                        || bills.all().stream().anyMatch(b -> b.patientId() == id);
                return used ? "This patient has appointments or bills, so it cannot be deleted" : null;
            }
        };
    }

    private Crud<Doctor> doctorScreens() {
        return new Crud<>("/doctors", "Doctor", doctors) {
            List<String> columns() { return List.of("Name", "Department", "Phone", "Email", "Fee"); }
            List<String> cells(Doctor d) { return List.of(d.name(), d.department(), d.phone(), d.email(), d.fee()); }
            String toFormId(Doctor d) { return Long.toString(d.id()); }
            Map<String, String> toForm(Doctor d) {
                return new LinkedHashMap<>(Map.of("name", d.name(), "department", d.department(), "phone", d.phone(),
                        "email", d.email(), "fee", d.fee()));
            }
            Map<String, String> validate(Map<String, String> f, long id) {
                Map<String, String> e = new LinkedHashMap<>();
                Validate.text(e, "name", v(f, "name"), 80);
                Validate.choice(e, "department", v(f, "department"), SPECIALTIES);
                Validate.phone(e, "phone", v(f, "phone"));
                Validate.email(e, "email", v(f, "email"));
                Validate.money(e, "fee", v(f, "fee"));
                return e;
            }
            Doctor fromForm(long id, Map<String, String> f) {
                return new Doctor(id, v(f, "name"), v(f, "department"), v(f, "phone"), v(f, "email"), v(f, "fee"));
            }
            String inputs(Map<String, String> f, Map<String, String> e) {
                return Html.field("name", "Name", "text", v(f, "name"), e.get("name"), true)
                        + Html.select("department", "Department", SPECIALTIES, v(f, "department"), e.get("department"))
                        + Html.field("phone", "Phone", "tel", v(f, "phone"), e.get("phone"), true)
                        + Html.field("email", "Email", "email", v(f, "email"), e.get("email"), true)
                        + Html.field("fee", "Consultation fee", "number", v(f, "fee"), e.get("fee"), true);
            }
            @Override String deleteBlocker(long id) {
                return appointments.all().stream().anyMatch(a -> a.doctorId() == id)
                        ? "This doctor has appointments, so it cannot be deleted" : null;
            }
        };
    }

    private Crud<Appointment> appointmentScreens() {
        return new Crud<>("/appointments", "Appointment", appointments) {
            List<String> columns() { return List.of("Patient", "Doctor", "Date", "Time", "Reason", "Status"); }
            List<String> cells(Appointment a) {
                return List.of(patientName(a.patientId()), doctorName(a.doctorId()), a.date(), a.time(), a.reason(), a.status());
            }
            String toFormId(Appointment a) { return Long.toString(a.id()); }
            @Override boolean visible(Session s, Appointment a) { return sees(s, a); }
            @Override String extraActions(Request request, Appointment a) {
                return request.session().role().equals("DOCTOR") && a.status().equals("Booked")
                        ? Html.postButton(request, "/appointments/" + a.id() + "/complete", "Mark completed", "", null) + " " : "";
            }
            Map<String, String> toForm(Appointment a) {
                return new LinkedHashMap<>(Map.of("patientId", Long.toString(a.patientId()), "doctorId",
                        Long.toString(a.doctorId()), "date", a.date(), "time", a.time(), "reason", a.reason(), "status", a.status()));
            }
            Map<String, String> validate(Map<String, String> f, long id) {
                Map<String, String> e = new LinkedHashMap<>();
                if (!knows(patients, f.get("patientId"))) e.put("patientId", "Choose a patient");
                if (!knows(doctors, f.get("doctorId"))) e.put("doctorId", "Choose a doctor");
                Validate.date(e, "date", v(f, "date"));
                Validate.time(e, "time", v(f, "time"));
                Validate.text(e, "reason", v(f, "reason"), 200);
                Validate.choice(e, "status", v(f, "status"), VISIT_STATUS);
                if (e.isEmpty() && v(f, "status").equals("Booked")) {
                    long doctor = Long.parseLong(f.get("doctorId"));
                    boolean clash = appointments.all().stream().anyMatch(a -> a.id() != id && a.doctorId() == doctor
                            && a.status().equals("Booked") && a.date().equals(f.get("date")) && a.time().equals(f.get("time")));
                    if (clash) e.put("time", "This doctor is already booked at that date and time");
                }
                return e;
            }
            Appointment fromForm(long id, Map<String, String> f) {
                return new Appointment(id, Long.parseLong(f.get("patientId")), Long.parseLong(f.get("doctorId")),
                        v(f, "date"), v(f, "time"), v(f, "reason"), v(f, "status"));
            }
            String inputs(Map<String, String> f, Map<String, String> e) {
                return Html.selectPairs("patientId", "Patient", patientOptions(), v(f, "patientId"), e.get("patientId"))
                        + Html.selectPairs("doctorId", "Doctor", doctorOptions(), v(f, "doctorId"), e.get("doctorId"))
                        + Html.field("date", "Date", "date", v(f, "date"), e.get("date"), true)
                        + Html.field("time", "Time", "time", v(f, "time"), e.get("time"), true)
                        + Html.field("reason", "Reason", "text", v(f, "reason"), e.get("reason"), true)
                        + Html.select("status", "Status", VISIT_STATUS, f.getOrDefault("status", "Booked"), e.get("status"));
            }
        };
    }

    private Crud<Bill> billScreens() {
        return new Crud<>("/bills", "Bill", bills) {
            List<String> columns() { return List.of("Patient", "Date", "Description", "Amount", "Tax %", "Total", "Status"); }
            List<String> cells(Bill b) {
                return List.of(patientName(b.patientId()), b.date(), b.description(), b.amount(), b.taxPercent(),
                        b.total().toPlainString(), b.status());
            }
            String toFormId(Bill b) { return Long.toString(b.id()); }
            Map<String, String> toForm(Bill b) {
                return new LinkedHashMap<>(Map.of("patientId", Long.toString(b.patientId()), "date", b.date(),
                        "description", b.description(), "amount", b.amount(), "taxPercent", b.taxPercent(), "status", b.status()));
            }
            Map<String, String> validate(Map<String, String> f, long id) {
                Map<String, String> e = new LinkedHashMap<>();
                if (!knows(patients, f.get("patientId"))) e.put("patientId", "Choose a patient");
                Validate.date(e, "date", v(f, "date"));
                Validate.text(e, "description", v(f, "description"), 200);
                Validate.money(e, "amount", v(f, "amount"));
                Validate.number(e, "taxPercent", v(f, "taxPercent"), 0, 28);
                Validate.choice(e, "status", v(f, "status"), BILL_STATUS);
                return e;
            }
            Bill fromForm(long id, Map<String, String> f) {
                return new Bill(id, Long.parseLong(f.get("patientId")), v(f, "date"), v(f, "description"),
                        v(f, "amount"), v(f, "taxPercent"), v(f, "status"));
            }
            String inputs(Map<String, String> f, Map<String, String> e) {
                return Html.selectPairs("patientId", "Patient", patientOptions(), v(f, "patientId"), e.get("patientId"))
                        + Html.field("date", "Date", "date", f.getOrDefault("date", LocalDate.now().toString()), e.get("date"), true)
                        + Html.field("description", "Description", "text", v(f, "description"), e.get("description"), true)
                        + Html.field("amount", "Amount", "number", v(f, "amount"), e.get("amount"), true)
                        + Html.field("taxPercent", "Tax percent", "number", f.getOrDefault("taxPercent", "0"), e.get("taxPercent"), true)
                        + Html.select("status", "Status", BILL_STATUS, f.getOrDefault("status", "Unpaid"), e.get("status"));
            }
            @Override String extraActions(Request request, Bill b) {
                return b.status().equals("Paid") ? ""
                        : Html.postButton(request, "/bills/" + b.id() + "/pay", "Mark as paid", "", null) + " ";
            }
        };
    }
}
