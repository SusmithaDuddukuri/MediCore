package com.medicore.modules.sportsmedicine.admission;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for admissions. */
public final class SportsMedicineAdmissionTest {
    private SportsMedicineAdmissionTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("admittedOn", "2026-02-15");
        form.put("ward", "Ward 1");
        form.put("bedNumber", "3");
        form.put("priority", "Urgent");
        form.put("contactPhone", "9000000001");
        form.put("reason", "Reason 1");
        form.put("deposit", "101.50");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("admittedOn", "2026-03-15");
        form.put("ward", "Ward 2");
        form.put("bedNumber", "4");
        form.put("priority", "Critical");
        form.put("contactPhone", "9000000002");
        form.put("reason", "Reason 2");
        form.put("deposit", "102.50");
        return form;
    }

    public static void run(Path dataDir) {
        SportsMedicineAdmissionService service = new SportsMedicineAdmissionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "SportsMedicineAdmission: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "SportsMedicineAdmission: empty form rejected field by field");

        SportsMedicineAdmission created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "SportsMedicineAdmission: create then find");
        Check.that(SportsMedicineAdmission.decode(created.encode()).equals(created), "SportsMedicineAdmission: encode and decode");
        Check.that(created.toForm().equals(first()), "SportsMedicineAdmission: form round trip");

        SportsMedicineAdmission changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "SportsMedicineAdmission: patientName updated");
        Check.that(changed.admittedOn().equals("2026-03-15"),
                "SportsMedicineAdmission: admittedOn updated");
        Check.that(changed.ward().equals("Ward 2"),
                "SportsMedicineAdmission: ward updated");
        Check.that(changed.bedNumber().equals("4"),
                "SportsMedicineAdmission: bedNumber updated");
        Check.that(changed.priority().equals("Critical"),
                "SportsMedicineAdmission: priority updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "SportsMedicineAdmission: contactPhone updated");
        Check.that(changed.reason().equals("Reason 2"),
                "SportsMedicineAdmission: reason updated");
        Check.that(changed.deposit().equals("102.50"),
                "SportsMedicineAdmission: deposit updated");
        Check.that(new SportsMedicineAdmissionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "SportsMedicineAdmission: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "SportsMedicineAdmission: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "SportsMedicineAdmission: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "SportsMedicineAdmission: CSV has a header and one row");

        SportsMedicineAdmissionReport report = SportsMedicineAdmissionReport.of(service.all());
        Check.that(report.count() == 1, "SportsMedicineAdmission: report counts rows");
        Check.that(report.bedNumberTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "SportsMedicineAdmission: total of bedNumber");
        Check.that(report.priorityCounts().get("Critical") == 1L,
                "SportsMedicineAdmission: count by priority");
        Check.that(report.depositTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "SportsMedicineAdmission: total of deposit");
        Check.that(report.toHtml("/x").contains("Total entries"), "SportsMedicineAdmission: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("priority", "Critical");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "SportsMedicineAdmission: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "SportsMedicineAdmission: filters drop a mismatch");

        SportsMedicineAdmissionImporter importer = new SportsMedicineAdmissionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "SportsMedicineAdmission: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "SportsMedicineAdmission: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "SportsMedicineAdmission: bad row refused");
        Check.that(service.all().size() == 2, "SportsMedicineAdmission: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "SportsMedicineAdmission: delete");
        Check.that(service.find(created.id()).isEmpty(), "SportsMedicineAdmission: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "SportsMedicineAdmission: no update after delete");
    }
}
