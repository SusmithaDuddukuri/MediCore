package com.medicore.modules.hematology.training;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff trainings. */
public final class HematologyTrainingTest {
    private HematologyTrainingTest() { }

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
        HematologyTrainingService service = new HematologyTrainingService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "HematologyTraining: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "HematologyTraining: empty form rejected field by field");

        HematologyTraining created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "HematologyTraining: create then find");
        Check.that(HematologyTraining.decode(created.encode()).equals(created), "HematologyTraining: encode and decode");
        Check.that(created.toForm().equals(first()), "HematologyTraining: form round trip");

        HematologyTraining changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.topic().equals("Topic 2"),
                "HematologyTraining: topic updated");
        Check.that(changed.trainer().equals("Trainer 2"),
                "HematologyTraining: trainer updated");
        Check.that(changed.heldOn().equals("2026-03-15"),
                "HematologyTraining: heldOn updated");
        Check.that(changed.seats().equals("4"),
                "HematologyTraining: seats updated");
        Check.that(changed.mode().equals("Workshop"),
                "HematologyTraining: mode updated");
        Check.that(changed.budget().equals("102.50"),
                "HematologyTraining: budget updated");
        Check.that(changed.contactEmail().equals("user2@example.com"),
                "HematologyTraining: contactEmail updated");
        Check.that(changed.agenda().equals("Agenda 2"),
                "HematologyTraining: agenda updated");
        Check.that(new HematologyTrainingService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "HematologyTraining: survives a reload");

        Check.that(service.search("", "topic", "asc", 1).total() == 1, "HematologyTraining: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "HematologyTraining: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "HematologyTraining: CSV has a header and one row");

        HematologyTrainingReport report = HematologyTrainingReport.of(service.all());
        Check.that(report.count() == 1, "HematologyTraining: report counts rows");
        Check.that(report.seatsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "HematologyTraining: total of seats");
        Check.that(report.modeCounts().get("Workshop") == 1L,
                "HematologyTraining: count by mode");
        Check.that(report.budgetTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "HematologyTraining: total of budget");
        Check.that(report.toHtml("/x").contains("Total entries"), "HematologyTraining: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Workshop");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "HematologyTraining: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "HematologyTraining: filters drop a mismatch");

        HematologyTrainingImporter importer = new HematologyTrainingImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "HematologyTraining: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "HematologyTraining: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "HematologyTraining: bad row refused");
        Check.that(service.all().size() == 2, "HematologyTraining: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "HematologyTraining: delete");
        Check.that(service.find(created.id()).isEmpty(), "HematologyTraining: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "HematologyTraining: no update after delete");
    }
}
