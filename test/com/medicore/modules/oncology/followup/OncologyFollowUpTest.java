package com.medicore.modules.oncology.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class OncologyFollowUpTest {
    private OncologyFollowUpTest() { }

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
        OncologyFollowUpService service = new OncologyFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OncologyFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OncologyFollowUp: empty form rejected field by field");

        OncologyFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OncologyFollowUp: create then find");
        Check.that(OncologyFollowUp.decode(created.encode()).equals(created), "OncologyFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "OncologyFollowUp: form round trip");

        OncologyFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OncologyFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "OncologyFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "OncologyFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "OncologyFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "OncologyFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "OncologyFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "OncologyFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "OncologyFollowUp: notes updated");
        Check.that(new OncologyFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OncologyFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OncologyFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OncologyFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OncologyFollowUp: CSV has a header and one row");

        OncologyFollowUpReport report = OncologyFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "OncologyFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "OncologyFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OncologyFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "OncologyFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OncologyFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OncologyFollowUp: filters drop a mismatch");

        OncologyFollowUpImporter importer = new OncologyFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OncologyFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OncologyFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OncologyFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "OncologyFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OncologyFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "OncologyFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OncologyFollowUp: no update after delete");
    }
}
