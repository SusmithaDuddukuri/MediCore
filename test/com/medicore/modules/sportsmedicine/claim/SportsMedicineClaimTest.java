package com.medicore.modules.sportsmedicine.claim;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for insurance claims. */
public final class SportsMedicineClaimTest {
    private SportsMedicineClaimTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("insurer", "Insurer 1");
        form.put("policyNumber", "Policy number 1");
        form.put("filedOn", "2026-02-15");
        form.put("claimed", "101.50");
        form.put("approved", "101.50");
        form.put("stage", "Review");
        form.put("remarks", "Remarks 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("insurer", "Insurer 2");
        form.put("policyNumber", "Policy number 2");
        form.put("filedOn", "2026-03-15");
        form.put("claimed", "102.50");
        form.put("approved", "102.50");
        form.put("stage", "Settled");
        form.put("remarks", "Remarks 2");
        return form;
    }

    public static void run(Path dataDir) {
        SportsMedicineClaimService service = new SportsMedicineClaimService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "SportsMedicineClaim: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "SportsMedicineClaim: empty form rejected field by field");

        SportsMedicineClaim created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "SportsMedicineClaim: create then find");
        Check.that(SportsMedicineClaim.decode(created.encode()).equals(created), "SportsMedicineClaim: encode and decode");
        Check.that(created.toForm().equals(first()), "SportsMedicineClaim: form round trip");

        SportsMedicineClaim changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "SportsMedicineClaim: patientName updated");
        Check.that(changed.insurer().equals("Insurer 2"),
                "SportsMedicineClaim: insurer updated");
        Check.that(changed.policyNumber().equals("Policy number 2"),
                "SportsMedicineClaim: policyNumber updated");
        Check.that(changed.filedOn().equals("2026-03-15"),
                "SportsMedicineClaim: filedOn updated");
        Check.that(changed.claimed().equals("102.50"),
                "SportsMedicineClaim: claimed updated");
        Check.that(changed.approved().equals("102.50"),
                "SportsMedicineClaim: approved updated");
        Check.that(changed.stage().equals("Settled"),
                "SportsMedicineClaim: stage updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "SportsMedicineClaim: remarks updated");
        Check.that(new SportsMedicineClaimService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "SportsMedicineClaim: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "SportsMedicineClaim: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "SportsMedicineClaim: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "SportsMedicineClaim: CSV has a header and one row");

        SportsMedicineClaimReport report = SportsMedicineClaimReport.of(service.all());
        Check.that(report.count() == 1, "SportsMedicineClaim: report counts rows");
        Check.that(report.claimedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "SportsMedicineClaim: total of claimed");
        Check.that(report.approvedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "SportsMedicineClaim: total of approved");
        Check.that(report.stageCounts().get("Settled") == 1L,
                "SportsMedicineClaim: count by stage");
        Check.that(report.toHtml("/x").contains("Total entries"), "SportsMedicineClaim: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("stage", "Settled");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "SportsMedicineClaim: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "SportsMedicineClaim: filters drop a mismatch");

        SportsMedicineClaimImporter importer = new SportsMedicineClaimImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "SportsMedicineClaim: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "SportsMedicineClaim: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "SportsMedicineClaim: bad row refused");
        Check.that(service.all().size() == 2, "SportsMedicineClaim: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "SportsMedicineClaim: delete");
        Check.that(service.find(created.id()).isEmpty(), "SportsMedicineClaim: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "SportsMedicineClaim: no update after delete");
    }
}
