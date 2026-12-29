package com.medicore.modules.palliativecare.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class PalliativeCareDischargeTest {
    private PalliativeCareDischargeTest() { }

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
        PalliativeCareDischargeService service = new PalliativeCareDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PalliativeCareDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PalliativeCareDischarge: empty form rejected field by field");

        PalliativeCareDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PalliativeCareDischarge: create then find");
        Check.that(PalliativeCareDischarge.decode(created.encode()).equals(created), "PalliativeCareDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "PalliativeCareDischarge: form round trip");

        PalliativeCareDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PalliativeCareDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "PalliativeCareDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "PalliativeCareDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "PalliativeCareDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "PalliativeCareDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "PalliativeCareDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "PalliativeCareDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "PalliativeCareDischarge: summary updated");
        Check.that(new PalliativeCareDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PalliativeCareDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PalliativeCareDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PalliativeCareDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PalliativeCareDischarge: CSV has a header and one row");

        PalliativeCareDischargeReport report = PalliativeCareDischargeReport.of(service.all());
        Check.that(report.count() == 1, "PalliativeCareDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "PalliativeCareDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCareDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PalliativeCareDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "PalliativeCareDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PalliativeCareDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PalliativeCareDischarge: filters drop a mismatch");

        PalliativeCareDischargeImporter importer = new PalliativeCareDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PalliativeCareDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PalliativeCareDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PalliativeCareDischarge: bad row refused");
        Check.that(service.all().size() == 2, "PalliativeCareDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PalliativeCareDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "PalliativeCareDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PalliativeCareDischarge: no update after delete");
    }
}
