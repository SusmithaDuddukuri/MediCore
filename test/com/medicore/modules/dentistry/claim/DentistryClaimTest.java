package com.medicore.modules.dentistry.claim;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for insurance claims. */
public final class DentistryClaimTest {
    private DentistryClaimTest() { }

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
        DentistryClaimService service = new DentistryClaimService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "DentistryClaim: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "DentistryClaim: empty form rejected field by field");

        DentistryClaim created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "DentistryClaim: create then find");
        Check.that(DentistryClaim.decode(created.encode()).equals(created), "DentistryClaim: encode and decode");
        Check.that(created.toForm().equals(first()), "DentistryClaim: form round trip");

        DentistryClaim changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "DentistryClaim: patientName updated");
        Check.that(changed.insurer().equals("Insurer 2"),
                "DentistryClaim: insurer updated");
        Check.that(changed.policyNumber().equals("Policy number 2"),
                "DentistryClaim: policyNumber updated");
        Check.that(changed.filedOn().equals("2026-03-15"),
                "DentistryClaim: filedOn updated");
        Check.that(changed.claimed().equals("102.50"),
                "DentistryClaim: claimed updated");
        Check.that(changed.approved().equals("102.50"),
                "DentistryClaim: approved updated");
        Check.that(changed.stage().equals("Settled"),
                "DentistryClaim: stage updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "DentistryClaim: remarks updated");
        Check.that(new DentistryClaimService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "DentistryClaim: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "DentistryClaim: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "DentistryClaim: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "DentistryClaim: CSV has a header and one row");

        DentistryClaimReport report = DentistryClaimReport.of(service.all());
        Check.that(report.count() == 1, "DentistryClaim: report counts rows");
        Check.that(report.claimedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "DentistryClaim: total of claimed");
        Check.that(report.approvedTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "DentistryClaim: total of approved");
        Check.that(report.stageCounts().get("Settled") == 1L,
                "DentistryClaim: count by stage");
        Check.that(report.toHtml("/x").contains("Total entries"), "DentistryClaim: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("stage", "Settled");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "DentistryClaim: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "DentistryClaim: filters drop a mismatch");

        DentistryClaimImporter importer = new DentistryClaimImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "DentistryClaim: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "DentistryClaim: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "DentistryClaim: bad row refused");
        Check.that(service.all().size() == 2, "DentistryClaim: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "DentistryClaim: delete");
        Check.that(service.find(created.id()).isEmpty(), "DentistryClaim: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "DentistryClaim: no update after delete");
    }
}
