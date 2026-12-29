package com.medicore.modules.sportsmedicine.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class SportsMedicinePrescriptionTest {
    private SportsMedicinePrescriptionTest() { }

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
        SportsMedicinePrescriptionService service = new SportsMedicinePrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "SportsMedicinePrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "SportsMedicinePrescription: empty form rejected field by field");

        SportsMedicinePrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "SportsMedicinePrescription: create then find");
        Check.that(SportsMedicinePrescription.decode(created.encode()).equals(created), "SportsMedicinePrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "SportsMedicinePrescription: form round trip");

        SportsMedicinePrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "SportsMedicinePrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "SportsMedicinePrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "SportsMedicinePrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "SportsMedicinePrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "SportsMedicinePrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "SportsMedicinePrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "SportsMedicinePrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "SportsMedicinePrescription: instructions updated");
        Check.that(new SportsMedicinePrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "SportsMedicinePrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "SportsMedicinePrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "SportsMedicinePrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "SportsMedicinePrescription: CSV has a header and one row");

        SportsMedicinePrescriptionReport report = SportsMedicinePrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "SportsMedicinePrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "SportsMedicinePrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "SportsMedicinePrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "SportsMedicinePrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "SportsMedicinePrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "SportsMedicinePrescription: filters drop a mismatch");

        SportsMedicinePrescriptionImporter importer = new SportsMedicinePrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "SportsMedicinePrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "SportsMedicinePrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "SportsMedicinePrescription: bad row refused");
        Check.that(service.all().size() == 2, "SportsMedicinePrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "SportsMedicinePrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "SportsMedicinePrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "SportsMedicinePrescription: no update after delete");
    }
}
