package com.medicore.modules.sportsmedicine.followup;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for follow-ups. */
public final class SportsMedicineFollowUpTest {
    private SportsMedicineFollowUpTest() { }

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
        SportsMedicineFollowUpService service = new SportsMedicineFollowUpService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "SportsMedicineFollowUp: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "SportsMedicineFollowUp: empty form rejected field by field");

        SportsMedicineFollowUp created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "SportsMedicineFollowUp: create then find");
        Check.that(SportsMedicineFollowUp.decode(created.encode()).equals(created), "SportsMedicineFollowUp: encode and decode");
        Check.that(created.toForm().equals(first()), "SportsMedicineFollowUp: form round trip");

        SportsMedicineFollowUp changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "SportsMedicineFollowUp: patientName updated");
        Check.that(changed.dueOn().equals("2026-03-15"),
                "SportsMedicineFollowUp: dueOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "SportsMedicineFollowUp: doctor updated");
        Check.that(changed.mode().equals("Video"),
                "SportsMedicineFollowUp: mode updated");
        Check.that(changed.phone().equals("9000000002"),
                "SportsMedicineFollowUp: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "SportsMedicineFollowUp: email updated");
        Check.that(changed.attempts().equals("4"),
                "SportsMedicineFollowUp: attempts updated");
        Check.that(changed.notes().equals("Notes 2"),
                "SportsMedicineFollowUp: notes updated");
        Check.that(new SportsMedicineFollowUpService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "SportsMedicineFollowUp: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "SportsMedicineFollowUp: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "SportsMedicineFollowUp: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "SportsMedicineFollowUp: CSV has a header and one row");

        SportsMedicineFollowUpReport report = SportsMedicineFollowUpReport.of(service.all());
        Check.that(report.count() == 1, "SportsMedicineFollowUp: report counts rows");
        Check.that(report.modeCounts().get("Video") == 1L,
                "SportsMedicineFollowUp: count by mode");
        Check.that(report.attemptsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "SportsMedicineFollowUp: total of attempts");
        Check.that(report.toHtml("/x").contains("Total entries"), "SportsMedicineFollowUp: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("mode", "Video");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "SportsMedicineFollowUp: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "SportsMedicineFollowUp: filters drop a mismatch");

        SportsMedicineFollowUpImporter importer = new SportsMedicineFollowUpImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "SportsMedicineFollowUp: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "SportsMedicineFollowUp: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "SportsMedicineFollowUp: bad row refused");
        Check.that(service.all().size() == 2, "SportsMedicineFollowUp: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "SportsMedicineFollowUp: delete");
        Check.that(service.find(created.id()).isEmpty(), "SportsMedicineFollowUp: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "SportsMedicineFollowUp: no update after delete");
    }
}
