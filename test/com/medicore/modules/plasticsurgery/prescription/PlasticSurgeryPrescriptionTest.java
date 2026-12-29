package com.medicore.modules.plasticsurgery.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class PlasticSurgeryPrescriptionTest {
    private PlasticSurgeryPrescriptionTest() { }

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
        PlasticSurgeryPrescriptionService service = new PlasticSurgeryPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PlasticSurgeryPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PlasticSurgeryPrescription: empty form rejected field by field");

        PlasticSurgeryPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PlasticSurgeryPrescription: create then find");
        Check.that(PlasticSurgeryPrescription.decode(created.encode()).equals(created), "PlasticSurgeryPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "PlasticSurgeryPrescription: form round trip");

        PlasticSurgeryPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PlasticSurgeryPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "PlasticSurgeryPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "PlasticSurgeryPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "PlasticSurgeryPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "PlasticSurgeryPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "PlasticSurgeryPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "PlasticSurgeryPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "PlasticSurgeryPrescription: instructions updated");
        Check.that(new PlasticSurgeryPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PlasticSurgeryPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PlasticSurgeryPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PlasticSurgeryPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PlasticSurgeryPrescription: CSV has a header and one row");

        PlasticSurgeryPrescriptionReport report = PlasticSurgeryPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "PlasticSurgeryPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PlasticSurgeryPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PlasticSurgeryPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "PlasticSurgeryPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PlasticSurgeryPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PlasticSurgeryPrescription: filters drop a mismatch");

        PlasticSurgeryPrescriptionImporter importer = new PlasticSurgeryPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PlasticSurgeryPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PlasticSurgeryPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PlasticSurgeryPrescription: bad row refused");
        Check.that(service.all().size() == 2, "PlasticSurgeryPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PlasticSurgeryPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "PlasticSurgeryPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PlasticSurgeryPrescription: no update after delete");
    }
}
