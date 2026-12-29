package com.medicore.modules.gastroenterology.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class GastroenterologyReferralTest {
    private GastroenterologyReferralTest() { }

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
        GastroenterologyReferralService service = new GastroenterologyReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GastroenterologyReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GastroenterologyReferral: empty form rejected field by field");

        GastroenterologyReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GastroenterologyReferral: create then find");
        Check.that(GastroenterologyReferral.decode(created.encode()).equals(created), "GastroenterologyReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "GastroenterologyReferral: form round trip");

        GastroenterologyReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GastroenterologyReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "GastroenterologyReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "GastroenterologyReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "GastroenterologyReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "GastroenterologyReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "GastroenterologyReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "GastroenterologyReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "GastroenterologyReferral: summary updated");
        Check.that(new GastroenterologyReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GastroenterologyReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GastroenterologyReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GastroenterologyReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GastroenterologyReferral: CSV has a header and one row");

        GastroenterologyReferralReport report = GastroenterologyReferralReport.of(service.all());
        Check.that(report.count() == 1, "GastroenterologyReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "GastroenterologyReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "GastroenterologyReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GastroenterologyReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GastroenterologyReferral: filters drop a mismatch");

        GastroenterologyReferralImporter importer = new GastroenterologyReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GastroenterologyReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GastroenterologyReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GastroenterologyReferral: bad row refused");
        Check.that(service.all().size() == 2, "GastroenterologyReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GastroenterologyReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "GastroenterologyReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GastroenterologyReferral: no update after delete");
    }
}
