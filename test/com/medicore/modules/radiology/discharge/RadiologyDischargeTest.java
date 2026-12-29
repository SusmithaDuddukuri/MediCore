package com.medicore.modules.radiology.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class RadiologyDischargeTest {
    private RadiologyDischargeTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("dischargedOn", "2026-02-15");
        form.put("doctor", "Doctor 1");
        form.put("outcome", "Improved");
        form.put("followUpDays", "3");
        form.put("finalAmount", "101.50");
        form.put("contactPhone", "9000000001");
        form.put("summary", "Summary 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("dischargedOn", "2026-03-15");
        form.put("doctor", "Doctor 2");
        form.put("outcome", "Transferred");
        form.put("followUpDays", "4");
        form.put("finalAmount", "102.50");
        form.put("contactPhone", "9000000002");
        form.put("summary", "Summary 2");
        return form;
    }

    public static void run(Path dataDir) {
        RadiologyDischargeService service = new RadiologyDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "RadiologyDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "RadiologyDischarge: empty form rejected field by field");

        RadiologyDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "RadiologyDischarge: create then find");
        Check.that(RadiologyDischarge.decode(created.encode()).equals(created), "RadiologyDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "RadiologyDischarge: form round trip");

        RadiologyDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "RadiologyDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "RadiologyDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "RadiologyDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "RadiologyDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "RadiologyDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "RadiologyDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "RadiologyDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "RadiologyDischarge: summary updated");
        Check.that(new RadiologyDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "RadiologyDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "RadiologyDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "RadiologyDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "RadiologyDischarge: CSV has a header and one row");

        RadiologyDischargeReport report = RadiologyDischargeReport.of(service.all());
        Check.that(report.count() == 1, "RadiologyDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "RadiologyDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "RadiologyDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "RadiologyDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "RadiologyDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "RadiologyDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "RadiologyDischarge: filters drop a mismatch");

        RadiologyDischargeImporter importer = new RadiologyDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "RadiologyDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "RadiologyDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "RadiologyDischarge: bad row refused");
        Check.that(service.all().size() == 2, "RadiologyDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "RadiologyDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "RadiologyDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "RadiologyDischarge: no update after delete");
    }
}
