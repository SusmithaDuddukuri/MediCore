package com.medicore.modules.gastroenterology.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class GastroenterologyDischargeTest {
    private GastroenterologyDischargeTest() { }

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
        GastroenterologyDischargeService service = new GastroenterologyDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GastroenterologyDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GastroenterologyDischarge: empty form rejected field by field");

        GastroenterologyDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GastroenterologyDischarge: create then find");
        Check.that(GastroenterologyDischarge.decode(created.encode()).equals(created), "GastroenterologyDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "GastroenterologyDischarge: form round trip");

        GastroenterologyDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GastroenterologyDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "GastroenterologyDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "GastroenterologyDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "GastroenterologyDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "GastroenterologyDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "GastroenterologyDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "GastroenterologyDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "GastroenterologyDischarge: summary updated");
        Check.that(new GastroenterologyDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GastroenterologyDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GastroenterologyDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GastroenterologyDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GastroenterologyDischarge: CSV has a header and one row");

        GastroenterologyDischargeReport report = GastroenterologyDischargeReport.of(service.all());
        Check.that(report.count() == 1, "GastroenterologyDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "GastroenterologyDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GastroenterologyDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GastroenterologyDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "GastroenterologyDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GastroenterologyDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GastroenterologyDischarge: filters drop a mismatch");

        GastroenterologyDischargeImporter importer = new GastroenterologyDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GastroenterologyDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GastroenterologyDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GastroenterologyDischarge: bad row refused");
        Check.that(service.all().size() == 2, "GastroenterologyDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GastroenterologyDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "GastroenterologyDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GastroenterologyDischarge: no update after delete");
    }
}
