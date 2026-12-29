package com.medicore.modules.urology.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class UrologyReferralTest {
    private UrologyReferralTest() { }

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
        UrologyReferralService service = new UrologyReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "UrologyReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "UrologyReferral: empty form rejected field by field");

        UrologyReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "UrologyReferral: create then find");
        Check.that(UrologyReferral.decode(created.encode()).equals(created), "UrologyReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "UrologyReferral: form round trip");

        UrologyReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "UrologyReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "UrologyReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "UrologyReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "UrologyReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "UrologyReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "UrologyReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "UrologyReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "UrologyReferral: summary updated");
        Check.that(new UrologyReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "UrologyReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "UrologyReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "UrologyReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "UrologyReferral: CSV has a header and one row");

        UrologyReferralReport report = UrologyReferralReport.of(service.all());
        Check.that(report.count() == 1, "UrologyReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "UrologyReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "UrologyReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "UrologyReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "UrologyReferral: filters drop a mismatch");

        UrologyReferralImporter importer = new UrologyReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "UrologyReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "UrologyReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "UrologyReferral: bad row refused");
        Check.that(service.all().size() == 2, "UrologyReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "UrologyReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "UrologyReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "UrologyReferral: no update after delete");
    }
}
