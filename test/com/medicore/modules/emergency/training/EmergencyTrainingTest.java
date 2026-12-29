package com.medicore.modules.emergency.training;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff trainings. */
public final class EmergencyTrainingTest {
    private EmergencyTrainingTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("topic", "Topic 1");
        form.put("trainer", "Trainer 1");
        form.put("heldOn", "2026-02-15");
        form.put("seats", "3");
        form.put("mode", "Online");
        form.put("budget", "101.50");
        form.put("contactEmail", "user1@example.com");
        form.put("agenda", "Agenda 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("topic", "Topic 2");
        form.put("trainer", "Trainer 2");
        form.put("heldOn", "2026-03-15");
        form.put("seats", "4");
        form.put("mode", "Workshop");
        form.put("budget", "102.50");
        form.put("contactEmail", "user2@example.com");
        form.put("agenda", "Agenda 2");
        return form;
    }

    public static void run(Path dataDir) {
        EmergencyTrainingService service = new EmergencyTrainingService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EmergencyTraining: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EmergencyTraining: empty form rejected field by field");

        EmergencyTraining created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EmergencyTraining: create then find");
        Check.that(EmergencyTraining.decode(created.encode()).equals(created), "EmergencyTraining: encode and decode");
        Check.that(created.toForm().equals(first()), "EmergencyTraining: form round trip");

        EmergencyTraining changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.topic().equals("Topic 2"),
                "EmergencyTraining: topic updated");
        Check.that(changed.trainer().equals("Trainer 2"),
                "EmergencyTraining: trainer updated");
        Check.that(changed.heldOn().equals("2026-03-15"),
                "EmergencyTraining: heldOn updated");
        Check.that(changed.seats().equals("4"),
                "EmergencyTraining: seats updated");
        Check.that(changed.mode().equals("Workshop"),
                "EmergencyTraining: mode updated");
        Check.that(changed.budget().equals("102.50"),
                "EmergencyTraining: budget updated");
        Check.that(changed.contactEmail().equals("user2@example.com"),
                "EmergencyTraining: contactEmail updated");
        Check.that(changed.agenda().equals("Agenda 2"),
                "EmergencyTraining: agenda updated");
        Check.that(new EmergencyTrainingService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EmergencyTraining: survives a reload");

        Check.that(service.search("", "topic", "asc", 1).total() == 1, "EmergencyTraining: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EmergencyTraining: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EmergencyTraining: CSV has a header and one row");

        EmergencyTrainingReport report = EmergencyTrainingReport.of(service.all());
        Check.that(report.count() == 1, "EmergencyTraining: report counts rows");
        Check.that(report.seatsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyTraining: total of seats");
        Check.that(report.modeCounts().get("Workshop") == 1L,
                "EmergencyTraining: count by mode");
        Check.that(report.budgetTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "EmergencyTraining: total of budget");
        Check.that(report.toHtml("/x").contains("Total entries"), "EmergencyTraining: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Workshop");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EmergencyTraining: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EmergencyTraining: filters drop a mismatch");

        EmergencyTrainingImporter importer = new EmergencyTrainingImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EmergencyTraining: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EmergencyTraining: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EmergencyTraining: bad row refused");
        Check.that(service.all().size() == 2, "EmergencyTraining: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EmergencyTraining: delete");
        Check.that(service.find(created.id()).isEmpty(), "EmergencyTraining: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EmergencyTraining: no update after delete");
    }
}
