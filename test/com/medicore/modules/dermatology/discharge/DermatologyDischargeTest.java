package com.medicore.modules.dermatology.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class DermatologyDischargeTest {
    private DermatologyDischargeTest() { }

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
        DermatologyDischargeService service = new DermatologyDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "DermatologyDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "DermatologyDischarge: empty form rejected field by field");

        DermatologyDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "DermatologyDischarge: create then find");
        Check.that(DermatologyDischarge.decode(created.encode()).equals(created), "DermatologyDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "DermatologyDischarge: form round trip");

        DermatologyDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "DermatologyDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "DermatologyDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "DermatologyDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "DermatologyDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "DermatologyDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "DermatologyDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "DermatologyDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "DermatologyDischarge: summary updated");
        Check.that(new DermatologyDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "DermatologyDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "DermatologyDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "DermatologyDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "DermatologyDischarge: CSV has a header and one row");

        DermatologyDischargeReport report = DermatologyDischargeReport.of(service.all());
        Check.that(report.count() == 1, "DermatologyDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "DermatologyDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "DermatologyDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "DermatologyDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "DermatologyDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "DermatologyDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "DermatologyDischarge: filters drop a mismatch");

        DermatologyDischargeImporter importer = new DermatologyDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "DermatologyDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "DermatologyDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "DermatologyDischarge: bad row refused");
        Check.that(service.all().size() == 2, "DermatologyDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "DermatologyDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "DermatologyDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "DermatologyDischarge: no update after delete");
    }
}
