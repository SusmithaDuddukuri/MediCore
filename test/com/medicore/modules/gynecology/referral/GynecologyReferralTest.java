package com.medicore.modules.gynecology.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class GynecologyReferralTest {
    private GynecologyReferralTest() { }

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
        GynecologyReferralService service = new GynecologyReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GynecologyReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GynecologyReferral: empty form rejected field by field");

        GynecologyReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GynecologyReferral: create then find");
        Check.that(GynecologyReferral.decode(created.encode()).equals(created), "GynecologyReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "GynecologyReferral: form round trip");

        GynecologyReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GynecologyReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "GynecologyReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "GynecologyReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "GynecologyReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "GynecologyReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "GynecologyReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "GynecologyReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "GynecologyReferral: summary updated");
        Check.that(new GynecologyReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GynecologyReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GynecologyReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GynecologyReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GynecologyReferral: CSV has a header and one row");

        GynecologyReferralReport report = GynecologyReferralReport.of(service.all());
        Check.that(report.count() == 1, "GynecologyReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "GynecologyReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "GynecologyReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GynecologyReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GynecologyReferral: filters drop a mismatch");

        GynecologyReferralImporter importer = new GynecologyReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GynecologyReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GynecologyReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GynecologyReferral: bad row refused");
        Check.that(service.all().size() == 2, "GynecologyReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GynecologyReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "GynecologyReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GynecologyReferral: no update after delete");
    }
}
