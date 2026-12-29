package com.medicore.modules.thoracicsurgery.admission;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for admissions. */
public final class ThoracicSurgeryAdmissionTest {
    private ThoracicSurgeryAdmissionTest() { }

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
        ThoracicSurgeryAdmissionService service = new ThoracicSurgeryAdmissionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ThoracicSurgeryAdmission: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ThoracicSurgeryAdmission: empty form rejected field by field");

        ThoracicSurgeryAdmission created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ThoracicSurgeryAdmission: create then find");
        Check.that(ThoracicSurgeryAdmission.decode(created.encode()).equals(created), "ThoracicSurgeryAdmission: encode and decode");
        Check.that(created.toForm().equals(first()), "ThoracicSurgeryAdmission: form round trip");

        ThoracicSurgeryAdmission changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "ThoracicSurgeryAdmission: patientName updated");
        Check.that(changed.admittedOn().equals("2026-03-15"),
                "ThoracicSurgeryAdmission: admittedOn updated");
        Check.that(changed.ward().equals("Ward 2"),
                "ThoracicSurgeryAdmission: ward updated");
        Check.that(changed.bedNumber().equals("4"),
                "ThoracicSurgeryAdmission: bedNumber updated");
        Check.that(changed.priority().equals("Critical"),
                "ThoracicSurgeryAdmission: priority updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "ThoracicSurgeryAdmission: contactPhone updated");
        Check.that(changed.reason().equals("Reason 2"),
                "ThoracicSurgeryAdmission: reason updated");
        Check.that(changed.deposit().equals("102.50"),
                "ThoracicSurgeryAdmission: deposit updated");
        Check.that(new ThoracicSurgeryAdmissionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ThoracicSurgeryAdmission: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "ThoracicSurgeryAdmission: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ThoracicSurgeryAdmission: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ThoracicSurgeryAdmission: CSV has a header and one row");

        ThoracicSurgeryAdmissionReport report = ThoracicSurgeryAdmissionReport.of(service.all());
        Check.that(report.count() == 1, "ThoracicSurgeryAdmission: report counts rows");
        Check.that(report.bedNumberTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ThoracicSurgeryAdmission: total of bedNumber");
        Check.that(report.priorityCounts().get("Critical") == 1L,
                "ThoracicSurgeryAdmission: count by priority");
        Check.that(report.depositTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "ThoracicSurgeryAdmission: total of deposit");
        Check.that(report.toHtml("/x").contains("Total entries"), "ThoracicSurgeryAdmission: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("priority", "Critical");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ThoracicSurgeryAdmission: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ThoracicSurgeryAdmission: filters drop a mismatch");

        ThoracicSurgeryAdmissionImporter importer = new ThoracicSurgeryAdmissionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ThoracicSurgeryAdmission: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ThoracicSurgeryAdmission: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ThoracicSurgeryAdmission: bad row refused");
        Check.that(service.all().size() == 2, "ThoracicSurgeryAdmission: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ThoracicSurgeryAdmission: delete");
        Check.that(service.find(created.id()).isEmpty(), "ThoracicSurgeryAdmission: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ThoracicSurgeryAdmission: no update after delete");
    }
}
