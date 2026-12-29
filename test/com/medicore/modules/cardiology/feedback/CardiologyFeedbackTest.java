package com.medicore.modules.cardiology.feedback;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for patient feedback. */
public final class CardiologyFeedbackTest {
    private CardiologyFeedbackTest() { }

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
        CardiologyFeedbackService service = new CardiologyFeedbackService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "CardiologyFeedback: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "CardiologyFeedback: empty form rejected field by field");

        CardiologyFeedback created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "CardiologyFeedback: create then find");
        Check.that(CardiologyFeedback.decode(created.encode()).equals(created), "CardiologyFeedback: encode and decode");
        Check.that(created.toForm().equals(first()), "CardiologyFeedback: form round trip");

        CardiologyFeedback changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "CardiologyFeedback: patientName updated");
        Check.that(changed.receivedOn().equals("2026-03-15"),
                "CardiologyFeedback: receivedOn updated");
        Check.that(changed.rating().equals("4"),
                "CardiologyFeedback: rating updated");
        Check.that(changed.channel().equals("Online"),
                "CardiologyFeedback: channel updated");
        Check.that(changed.phone().equals("9000000002"),
                "CardiologyFeedback: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "CardiologyFeedback: email updated");
        Check.that(changed.assignedTo().equals("Assigned to 2"),
                "CardiologyFeedback: assignedTo updated");
        Check.that(changed.comments().equals("Comments 2"),
                "CardiologyFeedback: comments updated");
        Check.that(new CardiologyFeedbackService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "CardiologyFeedback: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "CardiologyFeedback: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "CardiologyFeedback: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "CardiologyFeedback: CSV has a header and one row");

        CardiologyFeedbackReport report = CardiologyFeedbackReport.of(service.all());
        Check.that(report.count() == 1, "CardiologyFeedback: report counts rows");
        Check.that(report.ratingTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "CardiologyFeedback: total of rating");
        Check.that(report.channelCounts().get("Online") == 1L,
                "CardiologyFeedback: count by channel");
        Check.that(report.toHtml("/x").contains("Total entries"), "CardiologyFeedback: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("channel", "Online");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "CardiologyFeedback: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "CardiologyFeedback: filters drop a mismatch");

        CardiologyFeedbackImporter importer = new CardiologyFeedbackImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "CardiologyFeedback: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "CardiologyFeedback: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "CardiologyFeedback: bad row refused");
        Check.that(service.all().size() == 2, "CardiologyFeedback: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "CardiologyFeedback: delete");
        Check.that(service.find(created.id()).isEmpty(), "CardiologyFeedback: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "CardiologyFeedback: no update after delete");
    }
}
