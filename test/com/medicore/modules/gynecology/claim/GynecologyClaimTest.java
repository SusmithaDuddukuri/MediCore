package com.medicore.modules.gynecology.claim;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for insurance claims. */
public final class GynecologyClaimTest {
    private GynecologyClaimTest() { }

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
        GynecologyClaimService service = new GynecologyClaimService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GynecologyClaim: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GynecologyClaim: empty form rejected field by field");

        GynecologyClaim created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GynecologyClaim: create then find");
        Check.that(GynecologyClaim.decode(created.encode()).equals(created), "GynecologyClaim: encode and decode");
        Check.that(created.toForm().equals(first()), "GynecologyClaim: form round trip");

        GynecologyClaim changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GynecologyClaim: patientName updated");
        Check.that(changed.insurer().equals("Insurer 2"),
                "GynecologyClaim: insurer updated");
        Check.that(changed.policyNumber().equals("Policy number 2"),
                "GynecologyClaim: policyNumber updated");
        Check.that(changed.filedOn().equals("2026-03-15"),
                "GynecologyClaim: filedOn updated");
        Check.that(changed.claimed().equals("102.50"),
                "GynecologyClaim: claimed updated");
        Check.that(changed.approved().equals("102.50"),
                "GynecologyClaim: approved updated");
        Check.that(changed.stage().equals("Settled"),
                "GynecologyClaim: stage updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "GynecologyClaim: remarks updated");
        Check.that(new GynecologyClaimService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GynecologyClaim: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GynecologyClaim: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GynecologyClaim: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GynecologyClaim: CSV has a header and one row");

        GynecologyClaimReport report = GynecologyClaimReport.of(service.all());
        Check.that(report.count() == 1, "GynecologyClaim: report counts rows");
        Check.that(report.claimedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GynecologyClaim: total of claimed");
        Check.that(report.approvedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GynecologyClaim: total of approved");
        Check.that(report.stageCounts().get("Settled") == 1L,
                "GynecologyClaim: count by stage");
        Check.that(report.toHtml("/x").contains("Total entries"), "GynecologyClaim: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("stage", "Settled");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GynecologyClaim: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GynecologyClaim: filters drop a mismatch");

        GynecologyClaimImporter importer = new GynecologyClaimImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GynecologyClaim: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GynecologyClaim: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GynecologyClaim: bad row refused");
        Check.that(service.all().size() == 2, "GynecologyClaim: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GynecologyClaim: delete");
        Check.that(service.find(created.id()).isEmpty(), "GynecologyClaim: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GynecologyClaim: no update after delete");
    }
}
