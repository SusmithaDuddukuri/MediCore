package com.medicore.modules.psychiatry.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class PsychiatryReferralTest {
    private PsychiatryReferralTest() { }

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
        PsychiatryReferralService service = new PsychiatryReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PsychiatryReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PsychiatryReferral: empty form rejected field by field");

        PsychiatryReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PsychiatryReferral: create then find");
        Check.that(PsychiatryReferral.decode(created.encode()).equals(created), "PsychiatryReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "PsychiatryReferral: form round trip");

        PsychiatryReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PsychiatryReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "PsychiatryReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "PsychiatryReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "PsychiatryReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "PsychiatryReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "PsychiatryReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "PsychiatryReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "PsychiatryReferral: summary updated");
        Check.that(new PsychiatryReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PsychiatryReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PsychiatryReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PsychiatryReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PsychiatryReferral: CSV has a header and one row");

        PsychiatryReferralReport report = PsychiatryReferralReport.of(service.all());
        Check.that(report.count() == 1, "PsychiatryReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "PsychiatryReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "PsychiatryReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PsychiatryReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PsychiatryReferral: filters drop a mismatch");

        PsychiatryReferralImporter importer = new PsychiatryReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PsychiatryReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PsychiatryReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PsychiatryReferral: bad row refused");
        Check.that(service.all().size() == 2, "PsychiatryReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PsychiatryReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "PsychiatryReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PsychiatryReferral: no update after delete");
    }
}
