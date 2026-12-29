package com.medicore.modules.intensivecare.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class IntensiveCareFollowUpTest {
    private IntensiveCareFollowUpTest() { }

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
        IntensiveCareFollowUpService service = new IntensiveCareFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "IntensiveCareFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "IntensiveCareFollowUp: empty form rejected field by field");

        IntensiveCareFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "IntensiveCareFollowUp: create then find");
        Check.that(IntensiveCareFollowUp.decode(created.encode()).equals(created), "IntensiveCareFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "IntensiveCareFollowUp: form round trip");

        IntensiveCareFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "IntensiveCareFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "IntensiveCareFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "IntensiveCareFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "IntensiveCareFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "IntensiveCareFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "IntensiveCareFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "IntensiveCareFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "IntensiveCareFollowUp: notes updated");
        Check.that(new IntensiveCareFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "IntensiveCareFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "IntensiveCareFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "IntensiveCareFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "IntensiveCareFollowUp: CSV has a header and one row");

        IntensiveCareFollowUpReport report = IntensiveCareFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "IntensiveCareFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "IntensiveCareFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "IntensiveCareFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "IntensiveCareFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "IntensiveCareFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "IntensiveCareFollowUp: filters drop a mismatch");

        IntensiveCareFollowUpImporter importer = new IntensiveCareFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "IntensiveCareFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "IntensiveCareFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "IntensiveCareFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "IntensiveCareFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "IntensiveCareFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "IntensiveCareFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "IntensiveCareFollowUp: no update after delete");
    }
}
