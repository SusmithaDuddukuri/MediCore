package com.medicore.modules.pediatrics.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class PediatricsReferralTest {
    private PediatricsReferralTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("referredTo", "Referred to 1");
        form.put("referredOn", "2026-02-15");
        form.put("urgency", "Soon");
        form.put("referrer", "Referrer 1");
        form.put("replyEmail", "user1@example.com");
        form.put("contactPhone", "9000000001");
        form.put("summary", "Summary 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("referredTo", "Referred to 2");
        form.put("referredOn", "2026-03-15");
        form.put("urgency", "Immediate");
        form.put("referrer", "Referrer 2");
        form.put("replyEmail", "user2@example.com");
        form.put("contactPhone", "9000000002");
        form.put("summary", "Summary 2");
        return form;
    }

    public static void run(Path dataDir) {
        PediatricsReferralService service = new PediatricsReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PediatricsReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PediatricsReferral: empty form rejected field by field");

        PediatricsReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PediatricsReferral: create then find");
        Check.that(PediatricsReferral.decode(created.encode()).equals(created), "PediatricsReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "PediatricsReferral: form round trip");

        PediatricsReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PediatricsReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "PediatricsReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "PediatricsReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "PediatricsReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "PediatricsReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "PediatricsReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "PediatricsReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "PediatricsReferral: summary updated");
        Check.that(new PediatricsReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PediatricsReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PediatricsReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PediatricsReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PediatricsReferral: CSV has a header and one row");

        PediatricsReferralReport report = PediatricsReferralReport.of(service.all());
        Check.that(report.count() == 1, "PediatricsReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "PediatricsReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "PediatricsReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PediatricsReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PediatricsReferral: filters drop a mismatch");

        PediatricsReferralImporter importer = new PediatricsReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PediatricsReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PediatricsReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PediatricsReferral: bad row refused");
        Check.that(service.all().size() == 2, "PediatricsReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PediatricsReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "PediatricsReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PediatricsReferral: no update after delete");
    }
}
