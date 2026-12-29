package com.medicore.modules.gastroenterology.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class GastroenterologyFollowUpTest {
    private GastroenterologyFollowUpTest() { }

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
        GastroenterologyFollowUpService service = new GastroenterologyFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GastroenterologyFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GastroenterologyFollowUp: empty form rejected field by field");

        GastroenterologyFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GastroenterologyFollowUp: create then find");
        Check.that(GastroenterologyFollowUp.decode(created.encode()).equals(created), "GastroenterologyFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "GastroenterologyFollowUp: form round trip");

        GastroenterologyFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GastroenterologyFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "GastroenterologyFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "GastroenterologyFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "GastroenterologyFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "GastroenterologyFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "GastroenterologyFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "GastroenterologyFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "GastroenterologyFollowUp: notes updated");
        Check.that(new GastroenterologyFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GastroenterologyFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GastroenterologyFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GastroenterologyFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GastroenterologyFollowUp: CSV has a header and one row");

        GastroenterologyFollowUpReport report = GastroenterologyFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "GastroenterologyFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "GastroenterologyFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GastroenterologyFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "GastroenterologyFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GastroenterologyFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GastroenterologyFollowUp: filters drop a mismatch");

        GastroenterologyFollowUpImporter importer = new GastroenterologyFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GastroenterologyFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GastroenterologyFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GastroenterologyFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "GastroenterologyFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GastroenterologyFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "GastroenterologyFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GastroenterologyFollowUp: no update after delete");
    }
}
