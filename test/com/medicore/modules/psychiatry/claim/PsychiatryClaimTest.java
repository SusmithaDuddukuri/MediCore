package com.medicore.modules.psychiatry.claim;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for insurance claims. */
public final class PsychiatryClaimTest {
    private PsychiatryClaimTest() { }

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
        PsychiatryClaimService service = new PsychiatryClaimService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PsychiatryClaim: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PsychiatryClaim: empty form rejected field by field");

        PsychiatryClaim created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PsychiatryClaim: create then find");
        Check.that(PsychiatryClaim.decode(created.encode()).equals(created), "PsychiatryClaim: encode and decode");
        Check.that(created.toForm().equals(first()), "PsychiatryClaim: form round trip");

        PsychiatryClaim changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PsychiatryClaim: patientName updated");
        Check.that(changed.insurer().equals("Insurer 2"),
                "PsychiatryClaim: insurer updated");
        Check.that(changed.policyNumber().equals("Policy number 2"),
                "PsychiatryClaim: policyNumber updated");
        Check.that(changed.filedOn().equals("2026-03-15"),
                "PsychiatryClaim: filedOn updated");
        Check.that(changed.claimed().equals("102.50"),
                "PsychiatryClaim: claimed updated");
        Check.that(changed.approved().equals("102.50"),
                "PsychiatryClaim: approved updated");
        Check.that(changed.stage().equals("Settled"),
                "PsychiatryClaim: stage updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "PsychiatryClaim: remarks updated");
        Check.that(new PsychiatryClaimService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PsychiatryClaim: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PsychiatryClaim: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PsychiatryClaim: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PsychiatryClaim: CSV has a header and one row");

        PsychiatryClaimReport report = PsychiatryClaimReport.of(service.all());
        Check.that(report.count() == 1, "PsychiatryClaim: report counts rows");
        Check.that(report.claimedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PsychiatryClaim: total of claimed");
        Check.that(report.approvedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PsychiatryClaim: total of approved");
        Check.that(report.stageCounts().get("Settled") == 1L,
                "PsychiatryClaim: count by stage");
        Check.that(report.toHtml("/x").contains("Total entries"), "PsychiatryClaim: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("stage", "Settled");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PsychiatryClaim: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PsychiatryClaim: filters drop a mismatch");

        PsychiatryClaimImporter importer = new PsychiatryClaimImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PsychiatryClaim: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PsychiatryClaim: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PsychiatryClaim: bad row refused");
        Check.that(service.all().size() == 2, "PsychiatryClaim: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PsychiatryClaim: delete");
        Check.that(service.find(created.id()).isEmpty(), "PsychiatryClaim: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PsychiatryClaim: no update after delete");
    }
}
