package com.medicore.modules.urology.training;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff trainings. */
public final class UrologyTrainingTest {
    private UrologyTrainingTest() { }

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
        UrologyTrainingService service = new UrologyTrainingService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "UrologyTraining: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "UrologyTraining: empty form rejected field by field");

        UrologyTraining created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "UrologyTraining: create then find");
        Check.that(UrologyTraining.decode(created.encode()).equals(created), "UrologyTraining: encode and decode");
        Check.that(created.toForm().equals(first()), "UrologyTraining: form round trip");

        UrologyTraining changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.topic().equals("Topic 2"),
                "UrologyTraining: topic updated");
        Check.that(changed.trainer().equals("Trainer 2"),
                "UrologyTraining: trainer updated");
        Check.that(changed.heldOn().equals("2026-03-15"),
                "UrologyTraining: heldOn updated");
        Check.that(changed.seats().equals("4"),
                "UrologyTraining: seats updated");
        Check.that(changed.mode().equals("Workshop"),
                "UrologyTraining: mode updated");
        Check.that(changed.budget().equals("102.50"),
                "UrologyTraining: budget updated");
        Check.that(changed.contactEmail().equals("user2@example.com"),
                "UrologyTraining: contactEmail updated");
        Check.that(changed.agenda().equals("Agenda 2"),
                "UrologyTraining: agenda updated");
        Check.that(new UrologyTrainingService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "UrologyTraining: survives a reload");

        Check.that(service.search("", "topic", "asc", 1).total() == 1, "UrologyTraining: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "UrologyTraining: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "UrologyTraining: CSV has a header and one row");

        UrologyTrainingReport report = UrologyTrainingReport.of(service.all());
        Check.that(report.count() == 1, "UrologyTraining: report counts rows");
        Check.that(report.seatsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "UrologyTraining: total of seats");
        Check.that(report.modeCounts().get("Workshop") == 1L,
                "UrologyTraining: count by mode");
        Check.that(report.budgetTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "UrologyTraining: total of budget");
        Check.that(report.toHtml("/x").contains("Total entries"), "UrologyTraining: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Workshop");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "UrologyTraining: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "UrologyTraining: filters drop a mismatch");

        UrologyTrainingImporter importer = new UrologyTrainingImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "UrologyTraining: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "UrologyTraining: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "UrologyTraining: bad row refused");
        Check.that(service.all().size() == 2, "UrologyTraining: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "UrologyTraining: delete");
        Check.that(service.find(created.id()).isEmpty(), "UrologyTraining: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "UrologyTraining: no update after delete");
    }
}
