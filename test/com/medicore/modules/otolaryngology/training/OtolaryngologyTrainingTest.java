package com.medicore.modules.otolaryngology.training;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff trainings. */
public final class OtolaryngologyTrainingTest {
    private OtolaryngologyTrainingTest() { }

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
        OtolaryngologyTrainingService service = new OtolaryngologyTrainingService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OtolaryngologyTraining: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OtolaryngologyTraining: empty form rejected field by field");

        OtolaryngologyTraining created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OtolaryngologyTraining: create then find");
        Check.that(OtolaryngologyTraining.decode(created.encode()).equals(created), "OtolaryngologyTraining: encode and decode");
        Check.that(created.toForm().equals(first()), "OtolaryngologyTraining: form round trip");

        OtolaryngologyTraining changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.topic().equals("Topic 2"),
                "OtolaryngologyTraining: topic updated");
        Check.that(changed.trainer().equals("Trainer 2"),
                "OtolaryngologyTraining: trainer updated");
        Check.that(changed.heldOn().equals("2026-03-15"),
                "OtolaryngologyTraining: heldOn updated");
        Check.that(changed.seats().equals("4"),
                "OtolaryngologyTraining: seats updated");
        Check.that(changed.mode().equals("Workshop"),
                "OtolaryngologyTraining: mode updated");
        Check.that(changed.budget().equals("102.50"),
                "OtolaryngologyTraining: budget updated");
        Check.that(changed.contactEmail().equals("user2@example.com"),
                "OtolaryngologyTraining: contactEmail updated");
        Check.that(changed.agenda().equals("Agenda 2"),
                "OtolaryngologyTraining: agenda updated");
        Check.that(new OtolaryngologyTrainingService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OtolaryngologyTraining: survives a reload");

        Check.that(service.search("", "topic", "asc", 1).total() == 1, "OtolaryngologyTraining: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OtolaryngologyTraining: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OtolaryngologyTraining: CSV has a header and one row");

        OtolaryngologyTrainingReport report = OtolaryngologyTrainingReport.of(service.all());
        Check.that(report.count() == 1, "OtolaryngologyTraining: report counts rows");
        Check.that(report.seatsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OtolaryngologyTraining: total of seats");
        Check.that(report.modeCounts().get("Workshop") == 1L,
                "OtolaryngologyTraining: count by mode");
        Check.that(report.budgetTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OtolaryngologyTraining: total of budget");
        Check.that(report.toHtml("/x").contains("Total entries"), "OtolaryngologyTraining: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Workshop");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OtolaryngologyTraining: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OtolaryngologyTraining: filters drop a mismatch");

        OtolaryngologyTrainingImporter importer = new OtolaryngologyTrainingImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OtolaryngologyTraining: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OtolaryngologyTraining: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OtolaryngologyTraining: bad row refused");
        Check.that(service.all().size() == 2, "OtolaryngologyTraining: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OtolaryngologyTraining: delete");
        Check.that(service.find(created.id()).isEmpty(), "OtolaryngologyTraining: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OtolaryngologyTraining: no update after delete");
    }
}
