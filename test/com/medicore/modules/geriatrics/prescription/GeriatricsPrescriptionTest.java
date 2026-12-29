package com.medicore.modules.geriatrics.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class GeriatricsPrescriptionTest {
    private GeriatricsPrescriptionTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("medicine", "Medicine 1");
        form.put("dosage", "Dosage 1");
        form.put("timesPerDay", "3");
        form.put("days", "3");
        form.put("startDate", "2026-02-15");
        form.put("prescriber", "Prescriber 1");
        form.put("instructions", "Instructions 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("medicine", "Medicine 2");
        form.put("dosage", "Dosage 2");
        form.put("timesPerDay", "4");
        form.put("days", "4");
        form.put("startDate", "2026-03-15");
        form.put("prescriber", "Prescriber 2");
        form.put("instructions", "Instructions 2");
        return form;
    }

    public static void run(Path dataDir) {
        GeriatricsPrescriptionService service = new GeriatricsPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GeriatricsPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GeriatricsPrescription: empty form rejected field by field");

        GeriatricsPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GeriatricsPrescription: create then find");
        Check.that(GeriatricsPrescription.decode(created.encode()).equals(created), "GeriatricsPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "GeriatricsPrescription: form round trip");

        GeriatricsPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GeriatricsPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "GeriatricsPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "GeriatricsPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "GeriatricsPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "GeriatricsPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "GeriatricsPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "GeriatricsPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "GeriatricsPrescription: instructions updated");
        Check.that(new GeriatricsPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GeriatricsPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GeriatricsPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GeriatricsPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GeriatricsPrescription: CSV has a header and one row");

        GeriatricsPrescriptionReport report = GeriatricsPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "GeriatricsPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeriatricsPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeriatricsPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "GeriatricsPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GeriatricsPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GeriatricsPrescription: filters drop a mismatch");

        GeriatricsPrescriptionImporter importer = new GeriatricsPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GeriatricsPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GeriatricsPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GeriatricsPrescription: bad row refused");
        Check.that(service.all().size() == 2, "GeriatricsPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GeriatricsPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "GeriatricsPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GeriatricsPrescription: no update after delete");
    }
}
