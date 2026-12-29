package com.medicore.modules.otolaryngology.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class OtolaryngologyFollowUpTest {
    private OtolaryngologyFollowUpTest() { }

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
        OtolaryngologyFollowUpService service = new OtolaryngologyFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OtolaryngologyFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OtolaryngologyFollowUp: empty form rejected field by field");

        OtolaryngologyFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OtolaryngologyFollowUp: create then find");
        Check.that(OtolaryngologyFollowUp.decode(created.encode()).equals(created), "OtolaryngologyFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "OtolaryngologyFollowUp: form round trip");

        OtolaryngologyFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OtolaryngologyFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "OtolaryngologyFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "OtolaryngologyFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "OtolaryngologyFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "OtolaryngologyFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "OtolaryngologyFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "OtolaryngologyFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "OtolaryngologyFollowUp: notes updated");
        Check.that(new OtolaryngologyFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OtolaryngologyFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OtolaryngologyFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OtolaryngologyFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OtolaryngologyFollowUp: CSV has a header and one row");

        OtolaryngologyFollowUpReport report = OtolaryngologyFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "OtolaryngologyFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "OtolaryngologyFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OtolaryngologyFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "OtolaryngologyFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OtolaryngologyFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OtolaryngologyFollowUp: filters drop a mismatch");

        OtolaryngologyFollowUpImporter importer = new OtolaryngologyFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OtolaryngologyFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OtolaryngologyFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OtolaryngologyFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "OtolaryngologyFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OtolaryngologyFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "OtolaryngologyFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OtolaryngologyFollowUp: no update after delete");
    }
}
