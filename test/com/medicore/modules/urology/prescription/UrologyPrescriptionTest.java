package com.medicore.modules.urology.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class UrologyPrescriptionTest {
    private UrologyPrescriptionTest() { }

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
        UrologyPrescriptionService service = new UrologyPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "UrologyPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "UrologyPrescription: empty form rejected field by field");

        UrologyPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "UrologyPrescription: create then find");
        Check.that(UrologyPrescription.decode(created.encode()).equals(created), "UrologyPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "UrologyPrescription: form round trip");

        UrologyPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "UrologyPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "UrologyPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "UrologyPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "UrologyPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "UrologyPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "UrologyPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "UrologyPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "UrologyPrescription: instructions updated");
        Check.that(new UrologyPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "UrologyPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "UrologyPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "UrologyPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "UrologyPrescription: CSV has a header and one row");

        UrologyPrescriptionReport report = UrologyPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "UrologyPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "UrologyPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "UrologyPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "UrologyPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "UrologyPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "UrologyPrescription: filters drop a mismatch");

        UrologyPrescriptionImporter importer = new UrologyPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "UrologyPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "UrologyPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "UrologyPrescription: bad row refused");
        Check.that(service.all().size() == 2, "UrologyPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "UrologyPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "UrologyPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "UrologyPrescription: no update after delete");
    }
}
