package com.medicore.modules.obstetrics.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class ObstetricsReferralTest {
    private ObstetricsReferralTest() { }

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
        ObstetricsReferralService service = new ObstetricsReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ObstetricsReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ObstetricsReferral: empty form rejected field by field");

        ObstetricsReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ObstetricsReferral: create then find");
        Check.that(ObstetricsReferral.decode(created.encode()).equals(created), "ObstetricsReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "ObstetricsReferral: form round trip");

        ObstetricsReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "ObstetricsReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "ObstetricsReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "ObstetricsReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "ObstetricsReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "ObstetricsReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "ObstetricsReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "ObstetricsReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "ObstetricsReferral: summary updated");
        Check.that(new ObstetricsReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ObstetricsReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "ObstetricsReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ObstetricsReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ObstetricsReferral: CSV has a header and one row");

        ObstetricsReferralReport report = ObstetricsReferralReport.of(service.all());
        Check.that(report.count() == 1, "ObstetricsReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "ObstetricsReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "ObstetricsReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ObstetricsReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ObstetricsReferral: filters drop a mismatch");

        ObstetricsReferralImporter importer = new ObstetricsReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ObstetricsReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ObstetricsReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ObstetricsReferral: bad row refused");
        Check.that(service.all().size() == 2, "ObstetricsReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ObstetricsReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "ObstetricsReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ObstetricsReferral: no update after delete");
    }
}
