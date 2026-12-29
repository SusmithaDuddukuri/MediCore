package com.medicore.modules.otolaryngology.feedback;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for patient feedback. */
public final class OtolaryngologyFeedbackTest {
    private OtolaryngologyFeedbackTest() { }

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
        OtolaryngologyFeedbackService service = new OtolaryngologyFeedbackService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OtolaryngologyFeedback: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OtolaryngologyFeedback: empty form rejected field by field");

        OtolaryngologyFeedback created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OtolaryngologyFeedback: create then find");
        Check.that(OtolaryngologyFeedback.decode(created.encode()).equals(created), "OtolaryngologyFeedback: encode and decode");
        Check.that(created.toForm().equals(first()), "OtolaryngologyFeedback: form round trip");

        OtolaryngologyFeedback changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OtolaryngologyFeedback: patientName updated");
        Check.that(changed.receivedOn().equals("2026-03-15"),
                "OtolaryngologyFeedback: receivedOn updated");
        Check.that(changed.rating().equals("4"),
                "OtolaryngologyFeedback: rating updated");
        Check.that(changed.channel().equals("Online"),
                "OtolaryngologyFeedback: channel updated");
        Check.that(changed.phone().equals("9000000002"),
                "OtolaryngologyFeedback: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "OtolaryngologyFeedback: email updated");
        Check.that(changed.assignedTo().equals("Assigned to 2"),
                "OtolaryngologyFeedback: assignedTo updated");
        Check.that(changed.comments().equals("Comments 2"),
                "OtolaryngologyFeedback: comments updated");
        Check.that(new OtolaryngologyFeedbackService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OtolaryngologyFeedback: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OtolaryngologyFeedback: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OtolaryngologyFeedback: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OtolaryngologyFeedback: CSV has a header and one row");

        OtolaryngologyFeedbackReport report = OtolaryngologyFeedbackReport.of(service.all());
        Check.that(report.count() == 1, "OtolaryngologyFeedback: report counts rows");
        Check.that(report.ratingTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OtolaryngologyFeedback: total of rating");
        Check.that(report.channelCounts().get("Online") == 1L,
                "OtolaryngologyFeedback: count by channel");
        Check.that(report.toHtml("/x").contains("Total entries"), "OtolaryngologyFeedback: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("channel", "Online");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OtolaryngologyFeedback: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OtolaryngologyFeedback: filters drop a mismatch");

        OtolaryngologyFeedbackImporter importer = new OtolaryngologyFeedbackImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OtolaryngologyFeedback: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OtolaryngologyFeedback: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OtolaryngologyFeedback: bad row refused");
        Check.that(service.all().size() == 2, "OtolaryngologyFeedback: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OtolaryngologyFeedback: delete");
        Check.that(service.find(created.id()).isEmpty(), "OtolaryngologyFeedback: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OtolaryngologyFeedback: no update after delete");
    }
}
