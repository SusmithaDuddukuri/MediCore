package com.medicore.modules.gastroenterology.claim;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for insurance claims. */
public final class GastroenterologyClaimTest {
    private GastroenterologyClaimTest() { }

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
        GastroenterologyClaimService service = new GastroenterologyClaimService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GastroenterologyClaim: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GastroenterologyClaim: empty form rejected field by field");

        GastroenterologyClaim created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GastroenterologyClaim: create then find");
        Check.that(GastroenterologyClaim.decode(created.encode()).equals(created), "GastroenterologyClaim: encode and decode");
        Check.that(created.toForm().equals(first()), "GastroenterologyClaim: form round trip");

        GastroenterologyClaim changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GastroenterologyClaim: patientName updated");
        Check.that(changed.insurer().equals("Insurer 2"),
                "GastroenterologyClaim: insurer updated");
        Check.that(changed.policyNumber().equals("Policy number 2"),
                "GastroenterologyClaim: policyNumber updated");
        Check.that(changed.filedOn().equals("2026-03-15"),
                "GastroenterologyClaim: filedOn updated");
        Check.that(changed.claimed().equals("102.50"),
                "GastroenterologyClaim: claimed updated");
        Check.that(changed.approved().equals("102.50"),
                "GastroenterologyClaim: approved updated");
        Check.that(changed.stage().equals("Settled"),
                "GastroenterologyClaim: stage updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "GastroenterologyClaim: remarks updated");
        Check.that(new GastroenterologyClaimService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GastroenterologyClaim: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GastroenterologyClaim: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GastroenterologyClaim: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GastroenterologyClaim: CSV has a header and one row");

        GastroenterologyClaimReport report = GastroenterologyClaimReport.of(service.all());
        Check.that(report.count() == 1, "GastroenterologyClaim: report counts rows");
        Check.that(report.claimedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GastroenterologyClaim: total of claimed");
        Check.that(report.approvedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GastroenterologyClaim: total of approved");
        Check.that(report.stageCounts().get("Settled") == 1L,
                "GastroenterologyClaim: count by stage");
        Check.that(report.toHtml("/x").contains("Total entries"), "GastroenterologyClaim: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("stage", "Settled");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GastroenterologyClaim: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GastroenterologyClaim: filters drop a mismatch");

        GastroenterologyClaimImporter importer = new GastroenterologyClaimImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GastroenterologyClaim: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GastroenterologyClaim: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GastroenterologyClaim: bad row refused");
        Check.that(service.all().size() == 2, "GastroenterologyClaim: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GastroenterologyClaim: delete");
        Check.that(service.find(created.id()).isEmpty(), "GastroenterologyClaim: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GastroenterologyClaim: no update after delete");
    }
}
