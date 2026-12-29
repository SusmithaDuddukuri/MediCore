package com.medicore.modules.pediatrics.admission;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for admissions. */
public final class PediatricsAdmissionTest {
    private PediatricsAdmissionTest() { }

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
        PediatricsAdmissionService service = new PediatricsAdmissionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PediatricsAdmission: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PediatricsAdmission: empty form rejected field by field");

        PediatricsAdmission created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PediatricsAdmission: create then find");
        Check.that(PediatricsAdmission.decode(created.encode()).equals(created), "PediatricsAdmission: encode and decode");
        Check.that(created.toForm().equals(first()), "PediatricsAdmission: form round trip");

        PediatricsAdmission changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PediatricsAdmission: patientName updated");
        Check.that(changed.admittedOn().equals("2026-03-15"),
                "PediatricsAdmission: admittedOn updated");
        Check.that(changed.ward().equals("Ward 2"),
                "PediatricsAdmission: ward updated");
        Check.that(changed.bedNumber().equals("4"),
                "PediatricsAdmission: bedNumber updated");
        Check.that(changed.priority().equals("Critical"),
                "PediatricsAdmission: priority updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "PediatricsAdmission: contactPhone updated");
        Check.that(changed.reason().equals("Reason 2"),
                "PediatricsAdmission: reason updated");
        Check.that(changed.deposit().equals("102.50"),
                "PediatricsAdmission: deposit updated");
        Check.that(new PediatricsAdmissionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PediatricsAdmission: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PediatricsAdmission: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PediatricsAdmission: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PediatricsAdmission: CSV has a header and one row");

        PediatricsAdmissionReport report = PediatricsAdmissionReport.of(service.all());
        Check.that(report.count() == 1, "PediatricsAdmission: report counts rows");
        Check.that(report.bedNumberTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PediatricsAdmission: total of bedNumber");
        Check.that(report.priorityCounts().get("Critical") == 1L,
                "PediatricsAdmission: count by priority");
        Check.that(report.depositTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PediatricsAdmission: total of deposit");
        Check.that(report.toHtml("/x").contains("Total entries"), "PediatricsAdmission: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("priority", "Critical");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PediatricsAdmission: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PediatricsAdmission: filters drop a mismatch");

        PediatricsAdmissionImporter importer = new PediatricsAdmissionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PediatricsAdmission: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PediatricsAdmission: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PediatricsAdmission: bad row refused");
        Check.that(service.all().size() == 2, "PediatricsAdmission: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PediatricsAdmission: delete");
        Check.that(service.find(created.id()).isEmpty(), "PediatricsAdmission: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PediatricsAdmission: no update after delete");
    }
}
