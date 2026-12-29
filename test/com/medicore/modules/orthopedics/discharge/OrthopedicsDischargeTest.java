package com.medicore.modules.orthopedics.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class OrthopedicsDischargeTest {
    private OrthopedicsDischargeTest() { }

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
        OrthopedicsDischargeService service = new OrthopedicsDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OrthopedicsDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OrthopedicsDischarge: empty form rejected field by field");

        OrthopedicsDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OrthopedicsDischarge: create then find");
        Check.that(OrthopedicsDischarge.decode(created.encode()).equals(created), "OrthopedicsDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "OrthopedicsDischarge: form round trip");

        OrthopedicsDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OrthopedicsDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "OrthopedicsDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "OrthopedicsDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "OrthopedicsDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "OrthopedicsDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "OrthopedicsDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "OrthopedicsDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "OrthopedicsDischarge: summary updated");
        Check.that(new OrthopedicsDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OrthopedicsDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OrthopedicsDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OrthopedicsDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OrthopedicsDischarge: CSV has a header and one row");

        OrthopedicsDischargeReport report = OrthopedicsDischargeReport.of(service.all());
        Check.that(report.count() == 1, "OrthopedicsDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "OrthopedicsDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OrthopedicsDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "OrthopedicsDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OrthopedicsDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OrthopedicsDischarge: filters drop a mismatch");

        OrthopedicsDischargeImporter importer = new OrthopedicsDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OrthopedicsDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OrthopedicsDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OrthopedicsDischarge: bad row refused");
        Check.that(service.all().size() == 2, "OrthopedicsDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OrthopedicsDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "OrthopedicsDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OrthopedicsDischarge: no update after delete");
    }
}
