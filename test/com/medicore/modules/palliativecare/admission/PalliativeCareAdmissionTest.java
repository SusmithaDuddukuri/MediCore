package com.medicore.modules.palliativecare.admission;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for admissions. */
public final class PalliativeCareAdmissionTest {
    private PalliativeCareAdmissionTest() { }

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
        PalliativeCareAdmissionService service = new PalliativeCareAdmissionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PalliativeCareAdmission: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PalliativeCareAdmission: empty form rejected field by field");

        PalliativeCareAdmission created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PalliativeCareAdmission: create then find");
        Check.that(PalliativeCareAdmission.decode(created.encode()).equals(created), "PalliativeCareAdmission: encode and decode");
        Check.that(created.toForm().equals(first()), "PalliativeCareAdmission: form round trip");

        PalliativeCareAdmission changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PalliativeCareAdmission: patientName updated");
        Check.that(changed.admittedOn().equals("2026-03-15"),
                "PalliativeCareAdmission: admittedOn updated");
        Check.that(changed.ward().equals("Ward 2"),
                "PalliativeCareAdmission: ward updated");
        Check.that(changed.bedNumber().equals("4"),
                "PalliativeCareAdmission: bedNumber updated");
        Check.that(changed.priority().equals("Critical"),
                "PalliativeCareAdmission: priority updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "PalliativeCareAdmission: contactPhone updated");
        Check.that(changed.reason().equals("Reason 2"),
                "PalliativeCareAdmission: reason updated");
        Check.that(changed.deposit().equals("102.50"),
                "PalliativeCareAdmission: deposit updated");
        Check.that(new PalliativeCareAdmissionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PalliativeCareAdmission: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PalliativeCareAdmission: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PalliativeCareAdmission: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PalliativeCareAdmission: CSV has a header and one row");

        PalliativeCareAdmissionReport report = PalliativeCareAdmissionReport.of(service.all());
        Check.that(report.count() == 1, "PalliativeCareAdmission: report counts rows");
        Check.that(report.bedNumberTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCareAdmission: total of bedNumber");
        Check.that(report.priorityCounts().get("Critical") == 1L,
                "PalliativeCareAdmission: count by priority");
        Check.that(report.depositTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PalliativeCareAdmission: total of deposit");
        Check.that(report.toHtml("/x").contains("Total entries"), "PalliativeCareAdmission: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("priority", "Critical");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PalliativeCareAdmission: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PalliativeCareAdmission: filters drop a mismatch");

        PalliativeCareAdmissionImporter importer = new PalliativeCareAdmissionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PalliativeCareAdmission: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PalliativeCareAdmission: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PalliativeCareAdmission: bad row refused");
        Check.that(service.all().size() == 2, "PalliativeCareAdmission: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PalliativeCareAdmission: delete");
        Check.that(service.find(created.id()).isEmpty(), "PalliativeCareAdmission: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PalliativeCareAdmission: no update after delete");
    }
}
