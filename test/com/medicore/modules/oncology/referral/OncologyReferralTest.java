package com.medicore.modules.oncology.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class OncologyReferralTest {
    private OncologyReferralTest() { }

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
        OncologyReferralService service = new OncologyReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OncologyReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OncologyReferral: empty form rejected field by field");

        OncologyReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OncologyReferral: create then find");
        Check.that(OncologyReferral.decode(created.encode()).equals(created), "OncologyReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "OncologyReferral: form round trip");

        OncologyReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OncologyReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "OncologyReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "OncologyReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "OncologyReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "OncologyReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "OncologyReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "OncologyReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "OncologyReferral: summary updated");
        Check.that(new OncologyReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OncologyReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OncologyReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OncologyReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OncologyReferral: CSV has a header and one row");

        OncologyReferralReport report = OncologyReferralReport.of(service.all());
        Check.that(report.count() == 1, "OncologyReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "OncologyReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "OncologyReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OncologyReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OncologyReferral: filters drop a mismatch");

        OncologyReferralImporter importer = new OncologyReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OncologyReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OncologyReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OncologyReferral: bad row refused");
        Check.that(service.all().size() == 2, "OncologyReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OncologyReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "OncologyReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OncologyReferral: no update after delete");
    }
}
