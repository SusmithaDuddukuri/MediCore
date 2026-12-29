package com.medicore.modules.infectiousdisease.admission;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for admissions. */
public final class InfectiousDiseaseAdmissionTest {
    private InfectiousDiseaseAdmissionTest() { }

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
        InfectiousDiseaseAdmissionService service = new InfectiousDiseaseAdmissionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "InfectiousDiseaseAdmission: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "InfectiousDiseaseAdmission: empty form rejected field by field");

        InfectiousDiseaseAdmission created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "InfectiousDiseaseAdmission: create then find");
        Check.that(InfectiousDiseaseAdmission.decode(created.encode()).equals(created), "InfectiousDiseaseAdmission: encode and decode");
        Check.that(created.toForm().equals(first()), "InfectiousDiseaseAdmission: form round trip");

        InfectiousDiseaseAdmission changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "InfectiousDiseaseAdmission: patientName updated");
        Check.that(changed.admittedOn().equals("2026-03-15"),
                "InfectiousDiseaseAdmission: admittedOn updated");
        Check.that(changed.ward().equals("Ward 2"),
                "InfectiousDiseaseAdmission: ward updated");
        Check.that(changed.bedNumber().equals("4"),
                "InfectiousDiseaseAdmission: bedNumber updated");
        Check.that(changed.priority().equals("Critical"),
                "InfectiousDiseaseAdmission: priority updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "InfectiousDiseaseAdmission: contactPhone updated");
        Check.that(changed.reason().equals("Reason 2"),
                "InfectiousDiseaseAdmission: reason updated");
        Check.that(changed.deposit().equals("102.50"),
                "InfectiousDiseaseAdmission: deposit updated");
        Check.that(new InfectiousDiseaseAdmissionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "InfectiousDiseaseAdmission: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "InfectiousDiseaseAdmission: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "InfectiousDiseaseAdmission: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "InfectiousDiseaseAdmission: CSV has a header and one row");

        InfectiousDiseaseAdmissionReport report = InfectiousDiseaseAdmissionReport.of(service.all());
        Check.that(report.count() == 1, "InfectiousDiseaseAdmission: report counts rows");
        Check.that(report.bedNumberTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "InfectiousDiseaseAdmission: total of bedNumber");
        Check.that(report.priorityCounts().get("Critical") == 1L,
                "InfectiousDiseaseAdmission: count by priority");
        Check.that(report.depositTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "InfectiousDiseaseAdmission: total of deposit");
        Check.that(report.toHtml("/x").contains("Total entries"), "InfectiousDiseaseAdmission: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("priority", "Critical");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "InfectiousDiseaseAdmission: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "InfectiousDiseaseAdmission: filters drop a mismatch");

        InfectiousDiseaseAdmissionImporter importer = new InfectiousDiseaseAdmissionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "InfectiousDiseaseAdmission: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "InfectiousDiseaseAdmission: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "InfectiousDiseaseAdmission: bad row refused");
        Check.that(service.all().size() == 2, "InfectiousDiseaseAdmission: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "InfectiousDiseaseAdmission: delete");
        Check.that(service.find(created.id()).isEmpty(), "InfectiousDiseaseAdmission: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "InfectiousDiseaseAdmission: no update after delete");
    }
}
