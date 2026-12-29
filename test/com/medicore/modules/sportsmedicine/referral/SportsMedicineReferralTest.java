package com.medicore.modules.sportsmedicine.referral;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for referrals. */
public final class SportsMedicineReferralTest {
    private SportsMedicineReferralTest() { }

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
        SportsMedicineReferralService service = new SportsMedicineReferralService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "SportsMedicineReferral: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "SportsMedicineReferral: empty form rejected field by field");

        SportsMedicineReferral created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "SportsMedicineReferral: create then find");
        Check.that(SportsMedicineReferral.decode(created.encode()).equals(created), "SportsMedicineReferral: encode and decode");
        Check.that(created.toForm().equals(first()), "SportsMedicineReferral: form round trip");

        SportsMedicineReferral changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "SportsMedicineReferral: patientName updated");
        Check.that(changed.referredTo().equals("Referred to 2"),
                "SportsMedicineReferral: referredTo updated");
        Check.that(changed.referredOn().equals("2026-03-15"),
                "SportsMedicineReferral: referredOn updated");
        Check.that(changed.urgency().equals("Immediate"),
                "SportsMedicineReferral: urgency updated");
        Check.that(changed.referrer().equals("Referrer 2"),
                "SportsMedicineReferral: referrer updated");
        Check.that(changed.replyEmail().equals("user2@example.com"),
                "SportsMedicineReferral: replyEmail updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "SportsMedicineReferral: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "SportsMedicineReferral: summary updated");
        Check.that(new SportsMedicineReferralService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "SportsMedicineReferral: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "SportsMedicineReferral: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "SportsMedicineReferral: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "SportsMedicineReferral: CSV has a header and one row");

        SportsMedicineReferralReport report = SportsMedicineReferralReport.of(service.all());
        Check.that(report.count() == 1, "SportsMedicineReferral: report counts rows");
        Check.that(report.urgencyCounts().get("Immediate") == 1L,
                "SportsMedicineReferral: count by urgency");
        Check.that(report.toHtml("/x").contains("Total entries"), "SportsMedicineReferral: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("urgency", "Immediate");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "SportsMedicineReferral: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "SportsMedicineReferral: filters drop a mismatch");

        SportsMedicineReferralImporter importer = new SportsMedicineReferralImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "SportsMedicineReferral: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "SportsMedicineReferral: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "SportsMedicineReferral: bad row refused");
        Check.that(service.all().size() == 2, "SportsMedicineReferral: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "SportsMedicineReferral: delete");
        Check.that(service.find(created.id()).isEmpty(), "SportsMedicineReferral: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "SportsMedicineReferral: no update after delete");
    }
}
