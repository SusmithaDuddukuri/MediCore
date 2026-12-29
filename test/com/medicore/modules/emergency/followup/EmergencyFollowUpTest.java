package com.medicore.modules.emergency.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class EmergencyFollowUpTest {
    private EmergencyFollowUpTest() { }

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
        EmergencyFollowUpService service = new EmergencyFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EmergencyFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EmergencyFollowUp: empty form rejected field by field");

        EmergencyFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EmergencyFollowUp: create then find");
        Check.that(EmergencyFollowUp.decode(created.encode()).equals(created), "EmergencyFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "EmergencyFollowUp: form round trip");

        EmergencyFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "EmergencyFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "EmergencyFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "EmergencyFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "EmergencyFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "EmergencyFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "EmergencyFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "EmergencyFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "EmergencyFollowUp: notes updated");
        Check.that(new EmergencyFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EmergencyFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "EmergencyFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EmergencyFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EmergencyFollowUp: CSV has a header and one row");

        EmergencyFollowUpReport report = EmergencyFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "EmergencyFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "EmergencyFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "EmergencyFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EmergencyFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EmergencyFollowUp: filters drop a mismatch");

        EmergencyFollowUpImporter importer = new EmergencyFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EmergencyFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EmergencyFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EmergencyFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "EmergencyFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EmergencyFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "EmergencyFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EmergencyFollowUp: no update after delete");
    }
}
