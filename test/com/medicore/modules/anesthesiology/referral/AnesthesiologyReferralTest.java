package com.medicore.modules.anesthesiology.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class AnesthesiologyReferralTest {
    private AnesthesiologyReferralTest() { }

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
        AnesthesiologyReferralService service = new AnesthesiologyReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "AnesthesiologyReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "AnesthesiologyReferral: empty form rejected field by field");

        AnesthesiologyReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "AnesthesiologyReferral: create then find");
        Check.that(AnesthesiologyReferral.decode(created.encode()).equals(created), "AnesthesiologyReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "AnesthesiologyReferral: form round trip");

        AnesthesiologyReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "AnesthesiologyReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "AnesthesiologyReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "AnesthesiologyReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "AnesthesiologyReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "AnesthesiologyReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "AnesthesiologyReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "AnesthesiologyReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "AnesthesiologyReferral: summary updated");
        Check.that(new AnesthesiologyReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "AnesthesiologyReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "AnesthesiologyReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "AnesthesiologyReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "AnesthesiologyReferral: CSV has a header and one row");

        AnesthesiologyReferralReport report = AnesthesiologyReferralReport.of(service.all());
        Check.that(report.count() == 1, "AnesthesiologyReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "AnesthesiologyReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "AnesthesiologyReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "AnesthesiologyReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "AnesthesiologyReferral: filters drop a mismatch");

        AnesthesiologyReferralImporter importer = new AnesthesiologyReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "AnesthesiologyReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "AnesthesiologyReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "AnesthesiologyReferral: bad row refused");
        Check.that(service.all().size() == 2, "AnesthesiologyReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "AnesthesiologyReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "AnesthesiologyReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "AnesthesiologyReferral: no update after delete");
    }
}
