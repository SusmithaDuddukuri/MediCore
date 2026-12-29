package com.medicore.modules.vascularsurgery.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class VascularSurgeryFollowUpTest {
    private VascularSurgeryFollowUpTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("dueOn", "2026-02-15");
        form.put("doctor", "Doctor 1");
        form.put("mode", "Phone");
        form.put("phone", "9000000001");
        form.put("email", "user1@example.com");
        form.put("attempts", "3");
        form.put("notes", "Notes 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("dueOn", "2026-03-15");
        form.put("doctor", "Doctor 2");
        form.put("mode", "Video");
        form.put("phone", "9000000002");
        form.put("email", "user2@example.com");
        form.put("attempts", "4");
        form.put("notes", "Notes 2");
        return form;
    }

    public static void run(Path dataDir) {
        VascularSurgeryFollowUpService service = new VascularSurgeryFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "VascularSurgeryFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "VascularSurgeryFollowUp: empty form rejected field by field");

        VascularSurgeryFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "VascularSurgeryFollowUp: create then find");
        Check.that(VascularSurgeryFollowUp.decode(created.encode()).equals(created), "VascularSurgeryFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "VascularSurgeryFollowUp: form round trip");

        VascularSurgeryFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "VascularSurgeryFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "VascularSurgeryFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "VascularSurgeryFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "VascularSurgeryFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "VascularSurgeryFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "VascularSurgeryFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "VascularSurgeryFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "VascularSurgeryFollowUp: notes updated");
        Check.that(new VascularSurgeryFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "VascularSurgeryFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "VascularSurgeryFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "VascularSurgeryFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "VascularSurgeryFollowUp: CSV has a header and one row");

        VascularSurgeryFollowUpReport report = VascularSurgeryFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "VascularSurgeryFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "VascularSurgeryFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "VascularSurgeryFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "VascularSurgeryFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "VascularSurgeryFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "VascularSurgeryFollowUp: filters drop a mismatch");

        VascularSurgeryFollowUpImporter importer = new VascularSurgeryFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "VascularSurgeryFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "VascularSurgeryFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "VascularSurgeryFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "VascularSurgeryFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "VascularSurgeryFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "VascularSurgeryFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "VascularSurgeryFollowUp: no update after delete");
    }
}
