package com.medicore.modules.orthopedics.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class OrthopedicsReferralTest {
    private OrthopedicsReferralTest() { }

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
        OrthopedicsReferralService service = new OrthopedicsReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OrthopedicsReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OrthopedicsReferral: empty form rejected field by field");

        OrthopedicsReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OrthopedicsReferral: create then find");
        Check.that(OrthopedicsReferral.decode(created.encode()).equals(created), "OrthopedicsReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "OrthopedicsReferral: form round trip");

        OrthopedicsReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OrthopedicsReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "OrthopedicsReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "OrthopedicsReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "OrthopedicsReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "OrthopedicsReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "OrthopedicsReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "OrthopedicsReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "OrthopedicsReferral: summary updated");
        Check.that(new OrthopedicsReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OrthopedicsReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OrthopedicsReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OrthopedicsReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OrthopedicsReferral: CSV has a header and one row");

        OrthopedicsReferralReport report = OrthopedicsReferralReport.of(service.all());
        Check.that(report.count() == 1, "OrthopedicsReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "OrthopedicsReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "OrthopedicsReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OrthopedicsReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OrthopedicsReferral: filters drop a mismatch");

        OrthopedicsReferralImporter importer = new OrthopedicsReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OrthopedicsReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OrthopedicsReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OrthopedicsReferral: bad row refused");
        Check.that(service.all().size() == 2, "OrthopedicsReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OrthopedicsReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "OrthopedicsReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OrthopedicsReferral: no update after delete");
    }
}
