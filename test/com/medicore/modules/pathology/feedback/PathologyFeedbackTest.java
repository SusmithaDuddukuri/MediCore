package com.medicore.modules.pathology.feedback;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for patient feedback. */
public final class PathologyFeedbackTest {
    private PathologyFeedbackTest() { }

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
        PathologyFeedbackService service = new PathologyFeedbackService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PathologyFeedback: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PathologyFeedback: empty form rejected field by field");

        PathologyFeedback created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PathologyFeedback: create then find");
        Check.that(PathologyFeedback.decode(created.encode()).equals(created), "PathologyFeedback: encode and decode");
        Check.that(created.toForm().equals(first()), "PathologyFeedback: form round trip");

        PathologyFeedback changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PathologyFeedback: patientName updated");
        Check.that(changed.receivedOn().equals("2026-03-15"),
                "PathologyFeedback: receivedOn updated");
        Check.that(changed.rating().equals("4"),
                "PathologyFeedback: rating updated");
        Check.that(changed.channel().equals("Online"),
                "PathologyFeedback: channel updated");
        Check.that(changed.phone().equals("9000000002"),
                "PathologyFeedback: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "PathologyFeedback: email updated");
        Check.that(changed.assignedTo().equals("Assigned to 2"),
                "PathologyFeedback: assignedTo updated");
        Check.that(changed.comments().equals("Comments 2"),
                "PathologyFeedback: comments updated");
        Check.that(new PathologyFeedbackService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PathologyFeedback: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PathologyFeedback: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PathologyFeedback: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PathologyFeedback: CSV has a header and one row");

        PathologyFeedbackReport report = PathologyFeedbackReport.of(service.all());
        Check.that(report.count() == 1, "PathologyFeedback: report counts rows");
        Check.that(report.ratingTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PathologyFeedback: total of rating");
        Check.that(report.channelCounts().get("Online") == 1L,
                "PathologyFeedback: count by channel");
        Check.that(report.toHtml("/x").contains("Total entries"), "PathologyFeedback: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("channel", "Online");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PathologyFeedback: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PathologyFeedback: filters drop a mismatch");

        PathologyFeedbackImporter importer = new PathologyFeedbackImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PathologyFeedback: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PathologyFeedback: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PathologyFeedback: bad row refused");
        Check.that(service.all().size() == 2, "PathologyFeedback: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PathologyFeedback: delete");
        Check.that(service.find(created.id()).isEmpty(), "PathologyFeedback: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PathologyFeedback: no update after delete");
    }
}
