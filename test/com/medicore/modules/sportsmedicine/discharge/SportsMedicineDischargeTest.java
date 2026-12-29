package com.medicore.modules.sportsmedicine.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class SportsMedicineDischargeTest {
    private SportsMedicineDischargeTest() { }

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
        SportsMedicineDischargeService service = new SportsMedicineDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "SportsMedicineDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "SportsMedicineDischarge: empty form rejected field by field");

        SportsMedicineDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "SportsMedicineDischarge: create then find");
        Check.that(SportsMedicineDischarge.decode(created.encode()).equals(created), "SportsMedicineDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "SportsMedicineDischarge: form round trip");

        SportsMedicineDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "SportsMedicineDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "SportsMedicineDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "SportsMedicineDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "SportsMedicineDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "SportsMedicineDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "SportsMedicineDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "SportsMedicineDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "SportsMedicineDischarge: summary updated");
        Check.that(new SportsMedicineDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "SportsMedicineDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "SportsMedicineDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "SportsMedicineDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "SportsMedicineDischarge: CSV has a header and one row");

        SportsMedicineDischargeReport report = SportsMedicineDischargeReport.of(service.all());
        Check.that(report.count() == 1, "SportsMedicineDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "SportsMedicineDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "SportsMedicineDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "SportsMedicineDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "SportsMedicineDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "SportsMedicineDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "SportsMedicineDischarge: filters drop a mismatch");

        SportsMedicineDischargeImporter importer = new SportsMedicineDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "SportsMedicineDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "SportsMedicineDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "SportsMedicineDischarge: bad row refused");
        Check.that(service.all().size() == 2, "SportsMedicineDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "SportsMedicineDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "SportsMedicineDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "SportsMedicineDischarge: no update after delete");
    }
}
