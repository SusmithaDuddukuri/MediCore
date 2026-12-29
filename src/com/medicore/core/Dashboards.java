package com.medicore.core;

import com.medicore.web.Html;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Session;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** A different home screen for each of the four roles. */
final class Dashboards {
    private final Hospital data;

    Dashboards(Hospital data) { this.data = data; }

    Response show(Request r) {
        String body = switch (r.session().role()) {
            case "ADMIN" -> admin(r);
            case "RECEPTIONIST" -> reception(r);
            case "DOCTOR" -> doctor(r);
            default -> nurse(r);
        };
        return Response.html(Html.page(r, "Dashboard", body));
    }

    private String admin(Request r) {
        BigDecimal[] money = money();
        long total = data.appointments().count();
        StringBuilder status = new StringBuilder("<div class=\"card\"><h2>Appointments by status</h2>");
        for (String name : Hospital.VISIT_STATUS) {
            long n = data.appointments().all().stream().filter(a -> a.status().equals(name)).count();
            status.append("<p class=\"meter\"><span>").append(name).append("</span><progress max=\"")
                  .append(Math.max(1, total)).append("\" value=\"").append(n).append("\"></progress><b>").append(n).append("</b></p>");
        }
        return hero("Hospital control centre", r, "Accounts, money and activity across the hospital.")
                + "<div class=\"grid\">" + tile("/patients", "Patients", data.patients().count())
                + tile("/doctors", "Doctors", data.doctors().count()) + tile("/users", "User accounts", r.session().userCount())
                + tile("/appointments", "Appointments", total) + tile("/bills", "Revenue collected", money[0])
                + tile("/bills", "Revenue pending", money[1]) + "</div>" + status.append("</div>")
                + actions(link("/users/new", "Add user"), link("/doctors/new", "Add doctor"), link("/departments", "All departments"));
    }

    private String reception(Request r) {
        BigDecimal[] money = money();
        String unpaid = data.bills().all().stream().filter(b -> b.status().equals("Unpaid")).map(b -> row(
                "/bills/" + b.id(), data.patientLabel(b.patientId()), b.description(), b.total().toPlainString()))
                .collect(Collectors.joining());
        return hero("Front desk", r, "Register patients, book visits and collect payments.")
                + actions(link("/patients/new", "Register patient"), link("/appointments/new", "Book appointment"),
                        link("/bills/new", "Create bill"))
                + "<div class=\"grid\">" + tile("/appointments", "Visits today", today(r.session()).size())
                + tile("/bills", "Amount to collect", money[1]) + tile("/doctors", "Doctors directory", data.doctors().count())
                + "</div>" + visits("Today's arrivals", today(r.session()))
                + table("Unpaid bills", List.of("Patient", "For", "Total"), unpaid);
    }

    private String doctor(Request r) {
        Session s = r.session();
        List<Appointment> upcoming = upcoming(s);
        long completed = data.appointments().all().stream().filter(a -> data.sees(s, a) && a.status().equals("Completed")).count();
        long patients = data.patients().all().stream().filter(p -> data.sees(s, p)).count();
        String dept = "/departments/" + slug(s);
        return hero("My clinic", r, "Your schedule and clinical work in " + s.user().department() + ".")
                + "<div class=\"grid\">" + tile("/appointments", "My visits today", today(s).size())
                + tile("/appointments", "My upcoming visits", upcoming.size()) + tile("/appointments", "Visits completed", completed)
                + tile("/patients", "My patients", patients) + "</div>" + visits("My schedule", upcoming)
                + actions(link(dept + "/prescriptions/new", "Write prescription"), link(dept + "/lab-orders/new", "Order lab test"),
                        link(dept + "/discharges/new", "Discharge patient"));
    }

    private String nurse(Request r) {
        Session s = r.session();
        String dept = "/departments/" + slug(s);
        return hero("Ward station", r, "Patient care for the " + s.user().department() + " ward.")
                + actions(link(dept + "/vitals/new", "Record vitals"), link(dept + "/diet-plans/new", "New diet plan"),
                        link(dept + "/maintenance/new", "Report a fault"), link(dept + "/incidents/new", "Report incident"))
                + "<div class=\"grid\">" + tile(dept + "/vitals", "Vital signs chart", "Open")
                + tile(dept + "/diet-plans", "Diet plans", "Open") + tile(dept + "/inventory", "Ward stock", "Open")
                + tile(dept + "/staff-roster", "Duty roster", "Open") + "</div>" + visits("Ward visits today", today(s));
    }

    private BigDecimal[] money() {
        BigDecimal paid = BigDecimal.ZERO, pending = BigDecimal.ZERO;
        for (Bill b : data.bills().all()) {
            if (b.status().equals("Paid")) paid = paid.add(b.total());
            else pending = pending.add(b.total());
        }
        return new BigDecimal[]{paid, pending};
    }

    private List<Appointment> upcoming(Session s) {
        String day = LocalDate.now().toString();
        return data.appointments().all().stream()
                .filter(a -> data.sees(s, a) && a.status().equals("Booked") && a.date().compareTo(day) >= 0)
                .sorted(Comparator.comparing((Appointment a) -> a.date() + a.time())).toList();
    }

    private List<Appointment> today(Session s) {
        String day = LocalDate.now().toString();
        return upcoming(s).stream().filter(a -> a.date().equals(day)).toList();
    }

    private String visits(String title, List<Appointment> list) {
        String rows = list.stream().limit(8).map(a -> row("/appointments/" + a.id(), data.patientLabel(a.patientId()),
                data.doctorLabel(a.doctorId()), a.date() + " " + a.time())).collect(Collectors.joining());
        return table(title, List.of("Patient", "Doctor", "When"), rows);
    }

    private static String table(String title, List<String> heads, String rows) {
        return "<h2>" + Html.esc(title) + "</h2><table><thead><tr><th>" + String.join("</th><th>", heads)
                + "</th><th>Open</th></tr></thead><tbody>"
                + (rows.isEmpty() ? "<tr><td colspan=\"4\">Nothing here right now</td></tr>" : rows) + "</tbody></table>";
    }

    private static String row(String href, String a, String b, String c) {
        return "<tr><td>" + Html.esc(a) + "</td><td>" + Html.esc(b) + "</td><td>" + Html.esc(c)
                + "</td><td><a href=\"" + href + "\">View</a></td></tr>";
    }

    private static String slug(Session s) { return s.user().department().toLowerCase().replace(' ', '-'); }

    private static String hero(String title, Request r, String text) {
        return "<section class=\"hero\"><h1>" + title + "</h1><p>Welcome, " + Html.esc(r.session().user().fullName())
                + ". " + Html.esc(text) + "</p></section>";
    }

    private static String tile(String href, String label, Object value) {
        return "<a class=\"card tile\" href=\"" + href + "\"><strong>" + Html.esc(value) + "</strong><span>" + label + "</span></a>";
    }

    private static String link(String href, String label) { return "<a class=\"button\" href=\"" + href + "\">" + label + "</a>"; }
    private static String actions(String... links) { return "<p class=\"actions\">" + String.join(" ", links) + "</p>"; }
}
