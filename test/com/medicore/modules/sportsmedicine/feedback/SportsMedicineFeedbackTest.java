package com.medicore.modules.sportsmedicine.feedback;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for patient feedback. */
public final class SportsMedicineFeedbackTest {
    private SportsMedicineFeedbackTest() { }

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
        SportsMedicineFeedbackService service = new SportsMedicineFeedbackService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "SportsMedicineFeedback: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "SportsMedicineFeedback: empty form rejected field by field");

        SportsMedicineFeedback created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "SportsMedicineFeedback: create then find");
        Check.that(SportsMedicineFeedback.decode(created.encode()).equals(created), "SportsMedicineFeedback: encode and decode");
        Check.that(created.toForm().equals(first()), "SportsMedicineFeedback: form round trip");

        SportsMedicineFeedback changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "SportsMedicineFeedback: patientName updated");
        Check.that(changed.receivedOn().equals("2026-03-15"),
                "SportsMedicineFeedback: receivedOn updated");
        Check.that(changed.rating().equals("4"),
                "SportsMedicineFeedback: rating updated");
        Check.that(changed.channel().equals("Online"),
                "SportsMedicineFeedback: channel updated");
        Check.that(changed.phone().equals("9000000002"),
                "SportsMedicineFeedback: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "SportsMedicineFeedback: email updated");
        Check.that(changed.assignedTo().equals("Assigned to 2"),
                "SportsMedicineFeedback: assignedTo updated");
        Check.that(changed.comments().equals("Comments 2"),
                "SportsMedicineFeedback: comments updated");
        Check.that(new SportsMedicineFeedbackService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "SportsMedicineFeedback: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "SportsMedicineFeedback: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "SportsMedicineFeedback: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "SportsMedicineFeedback: CSV has a header and one row");

        SportsMedicineFeedbackReport report = SportsMedicineFeedbackReport.of(service.all());
        Check.that(report.count() == 1, "SportsMedicineFeedback: report counts rows");
        Check.that(report.ratingTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "SportsMedicineFeedback: total of rating");
        Check.that(report.channelCounts().get("Online") == 1L,
                "SportsMedicineFeedback: count by channel");
        Check.that(report.toHtml("/x").contains("Total entries"), "SportsMedicineFeedback: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("channel", "Online");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "SportsMedicineFeedback: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "SportsMedicineFeedback: filters drop a mismatch");

        SportsMedicineFeedbackImporter importer = new SportsMedicineFeedbackImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "SportsMedicineFeedback: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "SportsMedicineFeedback: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "SportsMedicineFeedback: bad row refused");
        Check.that(service.all().size() == 2, "SportsMedicineFeedback: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "SportsMedicineFeedback: delete");
        Check.that(service.find(created.id()).isEmpty(), "SportsMedicineFeedback: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "SportsMedicineFeedback: no update after delete");
    }
}
