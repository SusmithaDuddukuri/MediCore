package com.medicore.modules.immunology.admission;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for admissions. */
public final class ImmunologyAdmissionTest {
    private ImmunologyAdmissionTest() { }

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
        ImmunologyAdmissionService service = new ImmunologyAdmissionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ImmunologyAdmission: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ImmunologyAdmission: empty form rejected field by field");

        ImmunologyAdmission created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ImmunologyAdmission: create then find");
        Check.that(ImmunologyAdmission.decode(created.encode()).equals(created), "ImmunologyAdmission: encode and decode");
        Check.that(created.toForm().equals(first()), "ImmunologyAdmission: form round trip");

        ImmunologyAdmission changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "ImmunologyAdmission: patientName updated");
        Check.that(changed.admittedOn().equals("2026-03-15"),
                "ImmunologyAdmission: admittedOn updated");
        Check.that(changed.ward().equals("Ward 2"),
                "ImmunologyAdmission: ward updated");
        Check.that(changed.bedNumber().equals("4"),
                "ImmunologyAdmission: bedNumber updated");
        Check.that(changed.priority().equals("Critical"),
                "ImmunologyAdmission: priority updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "ImmunologyAdmission: contactPhone updated");
        Check.that(changed.reason().equals("Reason 2"),
                "ImmunologyAdmission: reason updated");
        Check.that(changed.deposit().equals("102.50"),
                "ImmunologyAdmission: deposit updated");
        Check.that(new ImmunologyAdmissionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ImmunologyAdmission: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "ImmunologyAdmission: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ImmunologyAdmission: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ImmunologyAdmission: CSV has a header and one row");

        ImmunologyAdmissionReport report = ImmunologyAdmissionReport.of(service.all());
        Check.that(report.count() == 1, "ImmunologyAdmission: report counts rows");
        Check.that(report.bedNumberTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ImmunologyAdmission: total of bedNumber");
        Check.that(report.priorityCounts().get("Critical") == 1L,
                "ImmunologyAdmission: count by priority");
        Check.that(report.depositTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "ImmunologyAdmission: total of deposit");
        Check.that(report.toHtml("/x").contains("Total entries"), "ImmunologyAdmission: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("priority", "Critical");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ImmunologyAdmission: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ImmunologyAdmission: filters drop a mismatch");

        ImmunologyAdmissionImporter importer = new ImmunologyAdmissionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ImmunologyAdmission: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ImmunologyAdmission: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ImmunologyAdmission: bad row refused");
        Check.that(service.all().size() == 2, "ImmunologyAdmission: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ImmunologyAdmission: delete");
        Check.that(service.find(created.id()).isEmpty(), "ImmunologyAdmission: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ImmunologyAdmission: no update after delete");
    }
}
