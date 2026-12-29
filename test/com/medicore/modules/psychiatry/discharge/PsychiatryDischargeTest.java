package com.medicore.modules.psychiatry.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class PsychiatryDischargeTest {
    private PsychiatryDischargeTest() { }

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
        PsychiatryDischargeService service = new PsychiatryDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PsychiatryDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PsychiatryDischarge: empty form rejected field by field");

        PsychiatryDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PsychiatryDischarge: create then find");
        Check.that(PsychiatryDischarge.decode(created.encode()).equals(created), "PsychiatryDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "PsychiatryDischarge: form round trip");

        PsychiatryDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PsychiatryDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "PsychiatryDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "PsychiatryDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "PsychiatryDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "PsychiatryDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "PsychiatryDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "PsychiatryDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "PsychiatryDischarge: summary updated");
        Check.that(new PsychiatryDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PsychiatryDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PsychiatryDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PsychiatryDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PsychiatryDischarge: CSV has a header and one row");

        PsychiatryDischargeReport report = PsychiatryDischargeReport.of(service.all());
        Check.that(report.count() == 1, "PsychiatryDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "PsychiatryDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PsychiatryDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PsychiatryDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "PsychiatryDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PsychiatryDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PsychiatryDischarge: filters drop a mismatch");

        PsychiatryDischargeImporter importer = new PsychiatryDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PsychiatryDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PsychiatryDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PsychiatryDischarge: bad row refused");
        Check.that(service.all().size() == 2, "PsychiatryDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PsychiatryDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "PsychiatryDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PsychiatryDischarge: no update after delete");
    }
}
