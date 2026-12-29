package com.medicore.modules.palliativecare.training;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff trainings. */
public final class PalliativeCareTrainingTest {
    private PalliativeCareTrainingTest() { }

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
        PalliativeCareTrainingService service = new PalliativeCareTrainingService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PalliativeCareTraining: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PalliativeCareTraining: empty form rejected field by field");

        PalliativeCareTraining created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PalliativeCareTraining: create then find");
        Check.that(PalliativeCareTraining.decode(created.encode()).equals(created), "PalliativeCareTraining: encode and decode");
        Check.that(created.toForm().equals(first()), "PalliativeCareTraining: form round trip");

        PalliativeCareTraining changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.topic().equals("Topic 2"),
                "PalliativeCareTraining: topic updated");
        Check.that(changed.trainer().equals("Trainer 2"),
                "PalliativeCareTraining: trainer updated");
        Check.that(changed.heldOn().equals("2026-03-15"),
                "PalliativeCareTraining: heldOn updated");
        Check.that(changed.seats().equals("4"),
                "PalliativeCareTraining: seats updated");
        Check.that(changed.mode().equals("Workshop"),
                "PalliativeCareTraining: mode updated");
        Check.that(changed.budget().equals("102.50"),
                "PalliativeCareTraining: budget updated");
        Check.that(changed.contactEmail().equals("user2@example.com"),
                "PalliativeCareTraining: contactEmail updated");
        Check.that(changed.agenda().equals("Agenda 2"),
                "PalliativeCareTraining: agenda updated");
        Check.that(new PalliativeCareTrainingService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PalliativeCareTraining: survives a reload");

        Check.that(service.search("", "topic", "asc", 1).total() == 1, "PalliativeCareTraining: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PalliativeCareTraining: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PalliativeCareTraining: CSV has a header and one row");

        PalliativeCareTrainingReport report = PalliativeCareTrainingReport.of(service.all());
        Check.that(report.count() == 1, "PalliativeCareTraining: report counts rows");
        Check.that(report.seatsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCareTraining: total of seats");
        Check.that(report.modeCounts().get("Workshop") == 1L,
                "PalliativeCareTraining: count by mode");
        Check.that(report.budgetTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PalliativeCareTraining: total of budget");
        Check.that(report.toHtml("/x").contains("Total entries"), "PalliativeCareTraining: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Workshop");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PalliativeCareTraining: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PalliativeCareTraining: filters drop a mismatch");

        PalliativeCareTrainingImporter importer = new PalliativeCareTrainingImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PalliativeCareTraining: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PalliativeCareTraining: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PalliativeCareTraining: bad row refused");
        Check.that(service.all().size() == 2, "PalliativeCareTraining: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PalliativeCareTraining: delete");
        Check.that(service.find(created.id()).isEmpty(), "PalliativeCareTraining: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PalliativeCareTraining: no update after delete");
    }
}
