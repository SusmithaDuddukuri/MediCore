package com.medicore.modules.neurology.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class NeurologyFollowUpTest {
    private NeurologyFollowUpTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("dueOn", "2026-02-15");
        form.put("doctor", "Doctor 1");
        form.put("mode", "Phone");
        form.put("phone", "9000000001");
        form.put("email", "user1@example.com");
        form.put("attempts", "3");
        form.put("notes", "Notes 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("dueOn", "2026-03-15");
        form.put("doctor", "Doctor 2");
        form.put("mode", "Video");
        form.put("phone", "9000000002");
        form.put("email", "user2@example.com");
        form.put("attempts", "4");
        form.put("notes", "Notes 2");
        return form;
    }

    public static void run(Path dataDir) {
        NeurologyFollowUpService service = new NeurologyFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeurologyFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeurologyFollowUp: empty form rejected field by field");

        NeurologyFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeurologyFollowUp: create then find");
        Check.that(NeurologyFollowUp.decode(created.encode()).equals(created), "NeurologyFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "NeurologyFollowUp: form round trip");

        NeurologyFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "NeurologyFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "NeurologyFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "NeurologyFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "NeurologyFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "NeurologyFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "NeurologyFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "NeurologyFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "NeurologyFollowUp: notes updated");
        Check.that(new NeurologyFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeurologyFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "NeurologyFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeurologyFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeurologyFollowUp: CSV has a header and one row");

        NeurologyFollowUpReport report = NeurologyFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "NeurologyFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "NeurologyFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurologyFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeurologyFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeurologyFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeurologyFollowUp: filters drop a mismatch");

        NeurologyFollowUpImporter importer = new NeurologyFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeurologyFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeurologyFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeurologyFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "NeurologyFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeurologyFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeurologyFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeurologyFollowUp: no update after delete");
    }
}
