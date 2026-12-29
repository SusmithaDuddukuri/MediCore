package com.medicore.modules.otolaryngology.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class OtolaryngologyReferralTest {
    private OtolaryngologyReferralTest() { }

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
        OtolaryngologyReferralService service = new OtolaryngologyReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OtolaryngologyReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OtolaryngologyReferral: empty form rejected field by field");

        OtolaryngologyReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OtolaryngologyReferral: create then find");
        Check.that(OtolaryngologyReferral.decode(created.encode()).equals(created), "OtolaryngologyReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "OtolaryngologyReferral: form round trip");

        OtolaryngologyReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OtolaryngologyReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "OtolaryngologyReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "OtolaryngologyReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "OtolaryngologyReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "OtolaryngologyReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "OtolaryngologyReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "OtolaryngologyReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "OtolaryngologyReferral: summary updated");
        Check.that(new OtolaryngologyReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OtolaryngologyReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OtolaryngologyReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OtolaryngologyReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OtolaryngologyReferral: CSV has a header and one row");

        OtolaryngologyReferralReport report = OtolaryngologyReferralReport.of(service.all());
        Check.that(report.count() == 1, "OtolaryngologyReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "OtolaryngologyReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "OtolaryngologyReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OtolaryngologyReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OtolaryngologyReferral: filters drop a mismatch");

        OtolaryngologyReferralImporter importer = new OtolaryngologyReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OtolaryngologyReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OtolaryngologyReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OtolaryngologyReferral: bad row refused");
        Check.that(service.all().size() == 2, "OtolaryngologyReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OtolaryngologyReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "OtolaryngologyReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OtolaryngologyReferral: no update after delete");
    }
}
