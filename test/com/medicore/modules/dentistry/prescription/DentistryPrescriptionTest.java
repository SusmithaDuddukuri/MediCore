package com.medicore.modules.dentistry.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class DentistryPrescriptionTest {
    private DentistryPrescriptionTest() { }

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
        DentistryPrescriptionService service = new DentistryPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "DentistryPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "DentistryPrescription: empty form rejected field by field");

        DentistryPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "DentistryPrescription: create then find");
        Check.that(DentistryPrescription.decode(created.encode()).equals(created), "DentistryPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "DentistryPrescription: form round trip");

        DentistryPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "DentistryPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "DentistryPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "DentistryPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "DentistryPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "DentistryPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "DentistryPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "DentistryPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "DentistryPrescription: instructions updated");
        Check.that(new DentistryPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "DentistryPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "DentistryPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "DentistryPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "DentistryPrescription: CSV has a header and one row");

        DentistryPrescriptionReport report = DentistryPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "DentistryPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "DentistryPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "DentistryPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "DentistryPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "DentistryPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "DentistryPrescription: filters drop a mismatch");

        DentistryPrescriptionImporter importer = new DentistryPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "DentistryPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "DentistryPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "DentistryPrescription: bad row refused");
        Check.that(service.all().size() == 2, "DentistryPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "DentistryPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "DentistryPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "DentistryPrescription: no update after delete");
    }
}
