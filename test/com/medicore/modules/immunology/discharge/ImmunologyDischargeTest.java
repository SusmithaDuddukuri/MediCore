package com.medicore.modules.immunology.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class ImmunologyDischargeTest {
    private ImmunologyDischargeTest() { }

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
        ImmunologyDischargeService service = new ImmunologyDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ImmunologyDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ImmunologyDischarge: empty form rejected field by field");

        ImmunologyDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ImmunologyDischarge: create then find");
        Check.that(ImmunologyDischarge.decode(created.encode()).equals(created), "ImmunologyDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "ImmunologyDischarge: form round trip");

        ImmunologyDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "ImmunologyDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "ImmunologyDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "ImmunologyDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "ImmunologyDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "ImmunologyDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "ImmunologyDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "ImmunologyDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "ImmunologyDischarge: summary updated");
        Check.that(new ImmunologyDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ImmunologyDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "ImmunologyDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ImmunologyDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ImmunologyDischarge: CSV has a header and one row");

        ImmunologyDischargeReport report = ImmunologyDischargeReport.of(service.all());
        Check.that(report.count() == 1, "ImmunologyDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "ImmunologyDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ImmunologyDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "ImmunologyDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "ImmunologyDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ImmunologyDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ImmunologyDischarge: filters drop a mismatch");

        ImmunologyDischargeImporter importer = new ImmunologyDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ImmunologyDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ImmunologyDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ImmunologyDischarge: bad row refused");
        Check.that(service.all().size() == 2, "ImmunologyDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ImmunologyDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "ImmunologyDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ImmunologyDischarge: no update after delete");
    }
}
