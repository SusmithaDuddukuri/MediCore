package com.medicore.modules.orthopedics.training;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff trainings. */
public final class OrthopedicsTrainingTest {
    private OrthopedicsTrainingTest() { }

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
        OrthopedicsTrainingService service = new OrthopedicsTrainingService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OrthopedicsTraining: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OrthopedicsTraining: empty form rejected field by field");

        OrthopedicsTraining created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OrthopedicsTraining: create then find");
        Check.that(OrthopedicsTraining.decode(created.encode()).equals(created), "OrthopedicsTraining: encode and decode");
        Check.that(created.toForm().equals(first()), "OrthopedicsTraining: form round trip");

        OrthopedicsTraining changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.topic().equals("Topic 2"),
                "OrthopedicsTraining: topic updated");
        Check.that(changed.trainer().equals("Trainer 2"),
                "OrthopedicsTraining: trainer updated");
        Check.that(changed.heldOn().equals("2026-03-15"),
                "OrthopedicsTraining: heldOn updated");
        Check.that(changed.seats().equals("4"),
                "OrthopedicsTraining: seats updated");
        Check.that(changed.mode().equals("Workshop"),
                "OrthopedicsTraining: mode updated");
        Check.that(changed.budget().equals("102.50"),
                "OrthopedicsTraining: budget updated");
        Check.that(changed.contactEmail().equals("user2@example.com"),
                "OrthopedicsTraining: contactEmail updated");
        Check.that(changed.agenda().equals("Agenda 2"),
                "OrthopedicsTraining: agenda updated");
        Check.that(new OrthopedicsTrainingService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OrthopedicsTraining: survives a reload");

        Check.that(service.search("", "topic", "asc", 1).total() == 1, "OrthopedicsTraining: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OrthopedicsTraining: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OrthopedicsTraining: CSV has a header and one row");

        OrthopedicsTrainingReport report = OrthopedicsTrainingReport.of(service.all());
        Check.that(report.count() == 1, "OrthopedicsTraining: report counts rows");
        Check.that(report.seatsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsTraining: total of seats");
        Check.that(report.modeCounts().get("Workshop") == 1L,
                "OrthopedicsTraining: count by mode");
        Check.that(report.budgetTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OrthopedicsTraining: total of budget");
        Check.that(report.toHtml("/x").contains("Total entries"), "OrthopedicsTraining: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Workshop");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OrthopedicsTraining: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OrthopedicsTraining: filters drop a mismatch");

        OrthopedicsTrainingImporter importer = new OrthopedicsTrainingImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OrthopedicsTraining: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OrthopedicsTraining: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OrthopedicsTraining: bad row refused");
        Check.that(service.all().size() == 2, "OrthopedicsTraining: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OrthopedicsTraining: delete");
        Check.that(service.find(created.id()).isEmpty(), "OrthopedicsTraining: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OrthopedicsTraining: no update after delete");
    }
}
