package com.medicore.modules.urology.feedback;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for patient feedback. */
public final class UrologyFeedbackTest {
    private UrologyFeedbackTest() { }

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
        UrologyFeedbackService service = new UrologyFeedbackService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "UrologyFeedback: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "UrologyFeedback: empty form rejected field by field");

        UrologyFeedback created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "UrologyFeedback: create then find");
        Check.that(UrologyFeedback.decode(created.encode()).equals(created), "UrologyFeedback: encode and decode");
        Check.that(created.toForm().equals(first()), "UrologyFeedback: form round trip");

        UrologyFeedback changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "UrologyFeedback: patientName updated");
        Check.that(changed.receivedOn().equals("2026-03-15"),
                "UrologyFeedback: receivedOn updated");
        Check.that(changed.rating().equals("4"),
                "UrologyFeedback: rating updated");
        Check.that(changed.channel().equals("Online"),
                "UrologyFeedback: channel updated");
        Check.that(changed.phone().equals("9000000002"),
                "UrologyFeedback: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "UrologyFeedback: email updated");
        Check.that(changed.assignedTo().equals("Assigned to 2"),
                "UrologyFeedback: assignedTo updated");
        Check.that(changed.comments().equals("Comments 2"),
                "UrologyFeedback: comments updated");
        Check.that(new UrologyFeedbackService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "UrologyFeedback: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "UrologyFeedback: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "UrologyFeedback: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "UrologyFeedback: CSV has a header and one row");

        UrologyFeedbackReport report = UrologyFeedbackReport.of(service.all());
        Check.that(report.count() == 1, "UrologyFeedback: report counts rows");
        Check.that(report.ratingTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "UrologyFeedback: total of rating");
        Check.that(report.channelCounts().get("Online") == 1L,
                "UrologyFeedback: count by channel");
        Check.that(report.toHtml("/x").contains("Total entries"), "UrologyFeedback: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("channel", "Online");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "UrologyFeedback: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "UrologyFeedback: filters drop a mismatch");

        UrologyFeedbackImporter importer = new UrologyFeedbackImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "UrologyFeedback: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "UrologyFeedback: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "UrologyFeedback: bad row refused");
        Check.that(service.all().size() == 2, "UrologyFeedback: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "UrologyFeedback: delete");
        Check.that(service.find(created.id()).isEmpty(), "UrologyFeedback: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "UrologyFeedback: no update after delete");
    }
}
