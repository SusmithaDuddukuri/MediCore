package com.medicore.modules.psychiatry.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class PsychiatryFollowUpTest {
    private PsychiatryFollowUpTest() { }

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
        PsychiatryFollowUpService service = new PsychiatryFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PsychiatryFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PsychiatryFollowUp: empty form rejected field by field");

        PsychiatryFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PsychiatryFollowUp: create then find");
        Check.that(PsychiatryFollowUp.decode(created.encode()).equals(created), "PsychiatryFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "PsychiatryFollowUp: form round trip");

        PsychiatryFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PsychiatryFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "PsychiatryFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "PsychiatryFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "PsychiatryFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "PsychiatryFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "PsychiatryFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "PsychiatryFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PsychiatryFollowUp: notes updated");
        Check.that(new PsychiatryFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PsychiatryFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PsychiatryFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PsychiatryFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PsychiatryFollowUp: CSV has a header and one row");

        PsychiatryFollowUpReport report = PsychiatryFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "PsychiatryFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "PsychiatryFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PsychiatryFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "PsychiatryFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PsychiatryFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PsychiatryFollowUp: filters drop a mismatch");

        PsychiatryFollowUpImporter importer = new PsychiatryFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PsychiatryFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PsychiatryFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PsychiatryFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "PsychiatryFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PsychiatryFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "PsychiatryFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PsychiatryFollowUp: no update after delete");
    }
}
