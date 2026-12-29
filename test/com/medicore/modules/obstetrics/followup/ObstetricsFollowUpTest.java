package com.medicore.modules.obstetrics.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class ObstetricsFollowUpTest {
    private ObstetricsFollowUpTest() { }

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
        ObstetricsFollowUpService service = new ObstetricsFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ObstetricsFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ObstetricsFollowUp: empty form rejected field by field");

        ObstetricsFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ObstetricsFollowUp: create then find");
        Check.that(ObstetricsFollowUp.decode(created.encode()).equals(created), "ObstetricsFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "ObstetricsFollowUp: form round trip");

        ObstetricsFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "ObstetricsFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "ObstetricsFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "ObstetricsFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "ObstetricsFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "ObstetricsFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "ObstetricsFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "ObstetricsFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "ObstetricsFollowUp: notes updated");
        Check.that(new ObstetricsFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ObstetricsFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "ObstetricsFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ObstetricsFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ObstetricsFollowUp: CSV has a header and one row");

        ObstetricsFollowUpReport report = ObstetricsFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "ObstetricsFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "ObstetricsFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ObstetricsFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "ObstetricsFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ObstetricsFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ObstetricsFollowUp: filters drop a mismatch");

        ObstetricsFollowUpImporter importer = new ObstetricsFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ObstetricsFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ObstetricsFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ObstetricsFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "ObstetricsFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ObstetricsFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "ObstetricsFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ObstetricsFollowUp: no update after delete");
    }
}
