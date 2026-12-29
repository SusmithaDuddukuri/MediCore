package com.medicore.modules.cardiology.training;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff trainings. */
public final class CardiologyTrainingTest {
    private CardiologyTrainingTest() { }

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
        CardiologyTrainingService service = new CardiologyTrainingService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "CardiologyTraining: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "CardiologyTraining: empty form rejected field by field");

        CardiologyTraining created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "CardiologyTraining: create then find");
        Check.that(CardiologyTraining.decode(created.encode()).equals(created), "CardiologyTraining: encode and decode");
        Check.that(created.toForm().equals(first()), "CardiologyTraining: form round trip");

        CardiologyTraining changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.topic().equals("Topic 2"),
                "CardiologyTraining: topic updated");
        Check.that(changed.trainer().equals("Trainer 2"),
                "CardiologyTraining: trainer updated");
        Check.that(changed.heldOn().equals("2026-03-15"),
                "CardiologyTraining: heldOn updated");
        Check.that(changed.seats().equals("4"),
                "CardiologyTraining: seats updated");
        Check.that(changed.mode().equals("Workshop"),
                "CardiologyTraining: mode updated");
        Check.that(changed.budget().equals("102.50"),
                "CardiologyTraining: budget updated");
        Check.that(changed.contactEmail().equals("user2@example.com"),
                "CardiologyTraining: contactEmail updated");
        Check.that(changed.agenda().equals("Agenda 2"),
                "CardiologyTraining: agenda updated");
        Check.that(new CardiologyTrainingService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "CardiologyTraining: survives a reload");

        Check.that(service.search("", "topic", "asc", 1).total() == 1, "CardiologyTraining: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "CardiologyTraining: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "CardiologyTraining: CSV has a header and one row");

        CardiologyTrainingReport report = CardiologyTrainingReport.of(service.all());
        Check.that(report.count() == 1, "CardiologyTraining: report counts rows");
        Check.that(report.seatsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "CardiologyTraining: total of seats");
        Check.that(report.modeCounts().get("Workshop") == 1L,
                "CardiologyTraining: count by mode");
        Check.that(report.budgetTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "CardiologyTraining: total of budget");
        Check.that(report.toHtml("/x").contains("Total entries"), "CardiologyTraining: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Workshop");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "CardiologyTraining: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "CardiologyTraining: filters drop a mismatch");

        CardiologyTrainingImporter importer = new CardiologyTrainingImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "CardiologyTraining: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "CardiologyTraining: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "CardiologyTraining: bad row refused");
        Check.that(service.all().size() == 2, "CardiologyTraining: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "CardiologyTraining: delete");
        Check.that(service.find(created.id()).isEmpty(), "CardiologyTraining: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "CardiologyTraining: no update after delete");
    }
}
