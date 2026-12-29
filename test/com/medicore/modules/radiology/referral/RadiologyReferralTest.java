package com.medicore.modules.radiology.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class RadiologyReferralTest {
    private RadiologyReferralTest() { }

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
        RadiologyReferralService service = new RadiologyReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "RadiologyReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "RadiologyReferral: empty form rejected field by field");

        RadiologyReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "RadiologyReferral: create then find");
        Check.that(RadiologyReferral.decode(created.encode()).equals(created), "RadiologyReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "RadiologyReferral: form round trip");

        RadiologyReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "RadiologyReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "RadiologyReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "RadiologyReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "RadiologyReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "RadiologyReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "RadiologyReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "RadiologyReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "RadiologyReferral: summary updated");
        Check.that(new RadiologyReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "RadiologyReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "RadiologyReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "RadiologyReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "RadiologyReferral: CSV has a header and one row");

        RadiologyReferralReport report = RadiologyReferralReport.of(service.all());
        Check.that(report.count() == 1, "RadiologyReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "RadiologyReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "RadiologyReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "RadiologyReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "RadiologyReferral: filters drop a mismatch");

        RadiologyReferralImporter importer = new RadiologyReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "RadiologyReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "RadiologyReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "RadiologyReferral: bad row refused");
        Check.that(service.all().size() == 2, "RadiologyReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "RadiologyReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "RadiologyReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "RadiologyReferral: no update after delete");
    }
}
