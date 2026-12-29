package com.medicore.modules.neonatology.training;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff trainings. */
public final class NeonatologyTrainingTest {
    private NeonatologyTrainingTest() { }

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
        NeonatologyTrainingService service = new NeonatologyTrainingService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeonatologyTraining: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeonatologyTraining: empty form rejected field by field");

        NeonatologyTraining created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeonatologyTraining: create then find");
        Check.that(NeonatologyTraining.decode(created.encode()).equals(created), "NeonatologyTraining: encode and decode");
        Check.that(created.toForm().equals(first()), "NeonatologyTraining: form round trip");

        NeonatologyTraining changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.topic().equals("Topic 2"),
                "NeonatologyTraining: topic updated");
        Check.that(changed.trainer().equals("Trainer 2"),
                "NeonatologyTraining: trainer updated");
        Check.that(changed.heldOn().equals("2026-03-15"),
                "NeonatologyTraining: heldOn updated");
        Check.that(changed.seats().equals("4"),
                "NeonatologyTraining: seats updated");
        Check.that(changed.mode().equals("Workshop"),
                "NeonatologyTraining: mode updated");
        Check.that(changed.budget().equals("102.50"),
                "NeonatologyTraining: budget updated");
        Check.that(changed.contactEmail().equals("user2@example.com"),
                "NeonatologyTraining: contactEmail updated");
        Check.that(changed.agenda().equals("Agenda 2"),
                "NeonatologyTraining: agenda updated");
        Check.that(new NeonatologyTrainingService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeonatologyTraining: survives a reload");

        Check.that(service.search("", "topic", "asc", 1).total() == 1, "NeonatologyTraining: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeonatologyTraining: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeonatologyTraining: CSV has a header and one row");

        NeonatologyTrainingReport report = NeonatologyTrainingReport.of(service.all());
        Check.that(report.count() == 1, "NeonatologyTraining: report counts rows");
        Check.that(report.seatsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeonatologyTraining: total of seats");
        Check.that(report.modeCounts().get("Workshop") == 1L,
                "NeonatologyTraining: count by mode");
        Check.that(report.budgetTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "NeonatologyTraining: total of budget");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeonatologyTraining: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Workshop");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeonatologyTraining: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeonatologyTraining: filters drop a mismatch");

        NeonatologyTrainingImporter importer = new NeonatologyTrainingImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeonatologyTraining: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeonatologyTraining: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeonatologyTraining: bad row refused");
        Check.that(service.all().size() == 2, "NeonatologyTraining: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeonatologyTraining: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeonatologyTraining: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeonatologyTraining: no update after delete");
    }
}
