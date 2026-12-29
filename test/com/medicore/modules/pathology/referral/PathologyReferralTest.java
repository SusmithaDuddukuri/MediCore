package com.medicore.modules.pathology.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class PathologyReferralTest {
    private PathologyReferralTest() { }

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
        PathologyReferralService service = new PathologyReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PathologyReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PathologyReferral: empty form rejected field by field");

        PathologyReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PathologyReferral: create then find");
        Check.that(PathologyReferral.decode(created.encode()).equals(created), "PathologyReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "PathologyReferral: form round trip");

        PathologyReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PathologyReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "PathologyReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "PathologyReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "PathologyReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "PathologyReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "PathologyReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "PathologyReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "PathologyReferral: summary updated");
        Check.that(new PathologyReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PathologyReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PathologyReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PathologyReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PathologyReferral: CSV has a header and one row");

        PathologyReferralReport report = PathologyReferralReport.of(service.all());
        Check.that(report.count() == 1, "PathologyReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "PathologyReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "PathologyReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PathologyReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PathologyReferral: filters drop a mismatch");

        PathologyReferralImporter importer = new PathologyReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PathologyReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PathologyReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PathologyReferral: bad row refused");
        Check.that(service.all().size() == 2, "PathologyReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PathologyReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "PathologyReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PathologyReferral: no update after delete");
    }
}
