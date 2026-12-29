package com.medicore.modules.generalsurgery.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class GeneralSurgeryDischargeTest {
    private GeneralSurgeryDischargeTest() { }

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
        GeneralSurgeryDischargeService service = new GeneralSurgeryDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GeneralSurgeryDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GeneralSurgeryDischarge: empty form rejected field by field");

        GeneralSurgeryDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GeneralSurgeryDischarge: create then find");
        Check.that(GeneralSurgeryDischarge.decode(created.encode()).equals(created), "GeneralSurgeryDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "GeneralSurgeryDischarge: form round trip");

        GeneralSurgeryDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GeneralSurgeryDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "GeneralSurgeryDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "GeneralSurgeryDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "GeneralSurgeryDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "GeneralSurgeryDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "GeneralSurgeryDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "GeneralSurgeryDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "GeneralSurgeryDischarge: summary updated");
        Check.that(new GeneralSurgeryDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GeneralSurgeryDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GeneralSurgeryDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GeneralSurgeryDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GeneralSurgeryDischarge: CSV has a header and one row");

        GeneralSurgeryDischargeReport report = GeneralSurgeryDischargeReport.of(service.all());
        Check.that(report.count() == 1, "GeneralSurgeryDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "GeneralSurgeryDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeneralSurgeryDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GeneralSurgeryDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "GeneralSurgeryDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GeneralSurgeryDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GeneralSurgeryDischarge: filters drop a mismatch");

        GeneralSurgeryDischargeImporter importer = new GeneralSurgeryDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GeneralSurgeryDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GeneralSurgeryDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GeneralSurgeryDischarge: bad row refused");
        Check.that(service.all().size() == 2, "GeneralSurgeryDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GeneralSurgeryDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "GeneralSurgeryDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GeneralSurgeryDischarge: no update after delete");
    }
}
