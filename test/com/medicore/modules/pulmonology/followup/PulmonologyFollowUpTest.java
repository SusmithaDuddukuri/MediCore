package com.medicore.modules.pulmonology.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class PulmonologyFollowUpTest {
    private PulmonologyFollowUpTest() { }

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
        PulmonologyFollowUpService service = new PulmonologyFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PulmonologyFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PulmonologyFollowUp: empty form rejected field by field");

        PulmonologyFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PulmonologyFollowUp: create then find");
        Check.that(PulmonologyFollowUp.decode(created.encode()).equals(created), "PulmonologyFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "PulmonologyFollowUp: form round trip");

        PulmonologyFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PulmonologyFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "PulmonologyFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "PulmonologyFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "PulmonologyFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "PulmonologyFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "PulmonologyFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "PulmonologyFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PulmonologyFollowUp: notes updated");
        Check.that(new PulmonologyFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PulmonologyFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PulmonologyFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PulmonologyFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PulmonologyFollowUp: CSV has a header and one row");

        PulmonologyFollowUpReport report = PulmonologyFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "PulmonologyFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "PulmonologyFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PulmonologyFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "PulmonologyFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PulmonologyFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PulmonologyFollowUp: filters drop a mismatch");

        PulmonologyFollowUpImporter importer = new PulmonologyFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PulmonologyFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PulmonologyFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PulmonologyFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "PulmonologyFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PulmonologyFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "PulmonologyFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PulmonologyFollowUp: no update after delete");
    }
}
