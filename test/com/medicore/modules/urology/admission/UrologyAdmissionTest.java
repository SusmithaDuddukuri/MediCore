package com.medicore.modules.urology.admission;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for admissions. */
public final class UrologyAdmissionTest {
    private UrologyAdmissionTest() { }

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
        UrologyAdmissionService service = new UrologyAdmissionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "UrologyAdmission: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "UrologyAdmission: empty form rejected field by field");

        UrologyAdmission created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "UrologyAdmission: create then find");
        Check.that(UrologyAdmission.decode(created.encode()).equals(created), "UrologyAdmission: encode and decode");
        Check.that(created.toForm().equals(first()), "UrologyAdmission: form round trip");

        UrologyAdmission changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "UrologyAdmission: patientName updated");
        Check.that(changed.admittedOn().equals("2026-03-15"),
                "UrologyAdmission: admittedOn updated");
        Check.that(changed.ward().equals("Ward 2"),
                "UrologyAdmission: ward updated");
        Check.that(changed.bedNumber().equals("4"),
                "UrologyAdmission: bedNumber updated");
        Check.that(changed.priority().equals("Critical"),
                "UrologyAdmission: priority updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "UrologyAdmission: contactPhone updated");
        Check.that(changed.reason().equals("Reason 2"),
                "UrologyAdmission: reason updated");
        Check.that(changed.deposit().equals("102.50"),
                "UrologyAdmission: deposit updated");
        Check.that(new UrologyAdmissionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "UrologyAdmission: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "UrologyAdmission: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "UrologyAdmission: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "UrologyAdmission: CSV has a header and one row");

        UrologyAdmissionReport report = UrologyAdmissionReport.of(service.all());
        Check.that(report.count() == 1, "UrologyAdmission: report counts rows");
        Check.that(report.bedNumberTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "UrologyAdmission: total of bedNumber");
        Check.that(report.priorityCounts().get("Critical") == 1L,
                "UrologyAdmission: count by priority");
        Check.that(report.depositTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "UrologyAdmission: total of deposit");
        Check.that(report.toHtml("/x").contains("Total entries"), "UrologyAdmission: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("priority", "Critical");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "UrologyAdmission: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "UrologyAdmission: filters drop a mismatch");

        UrologyAdmissionImporter importer = new UrologyAdmissionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "UrologyAdmission: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "UrologyAdmission: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "UrologyAdmission: bad row refused");
        Check.that(service.all().size() == 2, "UrologyAdmission: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "UrologyAdmission: delete");
        Check.that(service.find(created.id()).isEmpty(), "UrologyAdmission: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "UrologyAdmission: no update after delete");
    }
}
