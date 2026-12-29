package com.medicore.modules.plasticsurgery.feedback;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for patient feedback. */
public final class PlasticSurgeryFeedbackTest {
    private PlasticSurgeryFeedbackTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("receivedOn", "2026-02-15");
        form.put("rating", "4");
        form.put("channel", "Phone");
        form.put("phone", "9000000001");
        form.put("email", "user1@example.com");
        form.put("assignedTo", "Assigned to 1");
        form.put("comments", "Comments 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("receivedOn", "2026-03-15");
        form.put("rating", "4");
        form.put("channel", "Online");
        form.put("phone", "9000000002");
        form.put("email", "user2@example.com");
        form.put("assignedTo", "Assigned to 2");
        form.put("comments", "Comments 2");
        return form;
    }

    public static void run(Path dataDir) {
        PlasticSurgeryFeedbackService service = new PlasticSurgeryFeedbackService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PlasticSurgeryFeedback: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PlasticSurgeryFeedback: empty form rejected field by field");

        PlasticSurgeryFeedback created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PlasticSurgeryFeedback: create then find");
        Check.that(PlasticSurgeryFeedback.decode(created.encode()).equals(created), "PlasticSurgeryFeedback: encode and decode");
        Check.that(created.toForm().equals(first()), "PlasticSurgeryFeedback: form round trip");

        PlasticSurgeryFeedback changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PlasticSurgeryFeedback: patientName updated");
        Check.that(changed.receivedOn().equals("2026-03-15"),
                "PlasticSurgeryFeedback: receivedOn updated");
        Check.that(changed.rating().equals("4"),
                "PlasticSurgeryFeedback: rating updated");
        Check.that(changed.channel().equals("Online"),
                "PlasticSurgeryFeedback: channel updated");
        Check.that(changed.phone().equals("9000000002"),
                "PlasticSurgeryFeedback: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "PlasticSurgeryFeedback: email updated");
        Check.that(changed.assignedTo().equals("Assigned to 2"),
                "PlasticSurgeryFeedback: assignedTo updated");
        Check.that(changed.comments().equals("Comments 2"),
                "PlasticSurgeryFeedback: comments updated");
        Check.that(new PlasticSurgeryFeedbackService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PlasticSurgeryFeedback: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PlasticSurgeryFeedback: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PlasticSurgeryFeedback: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PlasticSurgeryFeedback: CSV has a header and one row");

        PlasticSurgeryFeedbackReport report = PlasticSurgeryFeedbackReport.of(service.all());
        Check.that(report.count() == 1, "PlasticSurgeryFeedback: report counts rows");
        Check.that(report.ratingTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PlasticSurgeryFeedback: total of rating");
        Check.that(report.channelCounts().get("Online") == 1L,
                "PlasticSurgeryFeedback: count by channel");
        Check.that(report.toHtml("/x").contains("Total entries"), "PlasticSurgeryFeedback: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("channel", "Online");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PlasticSurgeryFeedback: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PlasticSurgeryFeedback: filters drop a mismatch");

        PlasticSurgeryFeedbackImporter importer = new PlasticSurgeryFeedbackImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PlasticSurgeryFeedback: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PlasticSurgeryFeedback: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PlasticSurgeryFeedback: bad row refused");
        Check.that(service.all().size() == 2, "PlasticSurgeryFeedback: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PlasticSurgeryFeedback: delete");
        Check.that(service.find(created.id()).isEmpty(), "PlasticSurgeryFeedback: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PlasticSurgeryFeedback: no update after delete");
    }
}
