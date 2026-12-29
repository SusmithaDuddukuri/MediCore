package com.medicore.modules.immunology.feedback;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for patient feedback. */
public final class ImmunologyFeedbackTest {
    private ImmunologyFeedbackTest() { }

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
        ImmunologyFeedbackService service = new ImmunologyFeedbackService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ImmunologyFeedback: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ImmunologyFeedback: empty form rejected field by field");

        ImmunologyFeedback created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ImmunologyFeedback: create then find");
        Check.that(ImmunologyFeedback.decode(created.encode()).equals(created), "ImmunologyFeedback: encode and decode");
        Check.that(created.toForm().equals(first()), "ImmunologyFeedback: form round trip");

        ImmunologyFeedback changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "ImmunologyFeedback: patientName updated");
        Check.that(changed.receivedOn().equals("2026-03-15"),
                "ImmunologyFeedback: receivedOn updated");
        Check.that(changed.rating().equals("4"),
                "ImmunologyFeedback: rating updated");
        Check.that(changed.channel().equals("Online"),
                "ImmunologyFeedback: channel updated");
        Check.that(changed.phone().equals("9000000002"),
                "ImmunologyFeedback: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "ImmunologyFeedback: email updated");
        Check.that(changed.assignedTo().equals("Assigned to 2"),
                "ImmunologyFeedback: assignedTo updated");
        Check.that(changed.comments().equals("Comments 2"),
                "ImmunologyFeedback: comments updated");
        Check.that(new ImmunologyFeedbackService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ImmunologyFeedback: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "ImmunologyFeedback: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ImmunologyFeedback: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ImmunologyFeedback: CSV has a header and one row");

        ImmunologyFeedbackReport report = ImmunologyFeedbackReport.of(service.all());
        Check.that(report.count() == 1, "ImmunologyFeedback: report counts rows");
        Check.that(report.ratingTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ImmunologyFeedback: total of rating");
        Check.that(report.channelCounts().get("Online") == 1L,
                "ImmunologyFeedback: count by channel");
        Check.that(report.toHtml("/x").contains("Total entries"), "ImmunologyFeedback: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("channel", "Online");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ImmunologyFeedback: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ImmunologyFeedback: filters drop a mismatch");

        ImmunologyFeedbackImporter importer = new ImmunologyFeedbackImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ImmunologyFeedback: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ImmunologyFeedback: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ImmunologyFeedback: bad row refused");
        Check.that(service.all().size() == 2, "ImmunologyFeedback: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ImmunologyFeedback: delete");
        Check.that(service.find(created.id()).isEmpty(), "ImmunologyFeedback: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ImmunologyFeedback: no update after delete");
    }
}
