package com.medicore.modules.pulmonology.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class PulmonologyDischargeTest {
    private PulmonologyDischargeTest() { }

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
        PulmonologyDischargeService service = new PulmonologyDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PulmonologyDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PulmonologyDischarge: empty form rejected field by field");

        PulmonologyDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PulmonologyDischarge: create then find");
        Check.that(PulmonologyDischarge.decode(created.encode()).equals(created), "PulmonologyDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "PulmonologyDischarge: form round trip");

        PulmonologyDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PulmonologyDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "PulmonologyDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "PulmonologyDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "PulmonologyDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "PulmonologyDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "PulmonologyDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "PulmonologyDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "PulmonologyDischarge: summary updated");
        Check.that(new PulmonologyDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PulmonologyDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PulmonologyDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PulmonologyDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PulmonologyDischarge: CSV has a header and one row");

        PulmonologyDischargeReport report = PulmonologyDischargeReport.of(service.all());
        Check.that(report.count() == 1, "PulmonologyDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "PulmonologyDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PulmonologyDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PulmonologyDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "PulmonologyDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PulmonologyDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PulmonologyDischarge: filters drop a mismatch");

        PulmonologyDischargeImporter importer = new PulmonologyDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PulmonologyDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PulmonologyDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PulmonologyDischarge: bad row refused");
        Check.that(service.all().size() == 2, "PulmonologyDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PulmonologyDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "PulmonologyDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PulmonologyDischarge: no update after delete");
    }
}
