package com.medicore.modules.radiology.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class RadiologyPrescriptionTest {
    private RadiologyPrescriptionTest() { }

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
        RadiologyPrescriptionService service = new RadiologyPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "RadiologyPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "RadiologyPrescription: empty form rejected field by field");

        RadiologyPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "RadiologyPrescription: create then find");
        Check.that(RadiologyPrescription.decode(created.encode()).equals(created), "RadiologyPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "RadiologyPrescription: form round trip");

        RadiologyPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "RadiologyPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "RadiologyPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "RadiologyPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "RadiologyPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "RadiologyPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "RadiologyPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "RadiologyPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "RadiologyPrescription: instructions updated");
        Check.that(new RadiologyPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "RadiologyPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "RadiologyPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "RadiologyPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "RadiologyPrescription: CSV has a header and one row");

        RadiologyPrescriptionReport report = RadiologyPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "RadiologyPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "RadiologyPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "RadiologyPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "RadiologyPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "RadiologyPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "RadiologyPrescription: filters drop a mismatch");

        RadiologyPrescriptionImporter importer = new RadiologyPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "RadiologyPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "RadiologyPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "RadiologyPrescription: bad row refused");
        Check.that(service.all().size() == 2, "RadiologyPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "RadiologyPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "RadiologyPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "RadiologyPrescription: no update after delete");
    }
}
