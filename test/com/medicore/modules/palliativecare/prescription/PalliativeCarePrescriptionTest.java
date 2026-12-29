package com.medicore.modules.palliativecare.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class PalliativeCarePrescriptionTest {
    private PalliativeCarePrescriptionTest() { }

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
        PalliativeCarePrescriptionService service = new PalliativeCarePrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PalliativeCarePrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PalliativeCarePrescription: empty form rejected field by field");

        PalliativeCarePrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PalliativeCarePrescription: create then find");
        Check.that(PalliativeCarePrescription.decode(created.encode()).equals(created), "PalliativeCarePrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "PalliativeCarePrescription: form round trip");

        PalliativeCarePrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PalliativeCarePrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "PalliativeCarePrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "PalliativeCarePrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "PalliativeCarePrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "PalliativeCarePrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "PalliativeCarePrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "PalliativeCarePrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "PalliativeCarePrescription: instructions updated");
        Check.that(new PalliativeCarePrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PalliativeCarePrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PalliativeCarePrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PalliativeCarePrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PalliativeCarePrescription: CSV has a header and one row");

        PalliativeCarePrescriptionReport report = PalliativeCarePrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "PalliativeCarePrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCarePrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCarePrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "PalliativeCarePrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PalliativeCarePrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PalliativeCarePrescription: filters drop a mismatch");

        PalliativeCarePrescriptionImporter importer = new PalliativeCarePrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PalliativeCarePrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PalliativeCarePrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PalliativeCarePrescription: bad row refused");
        Check.that(service.all().size() == 2, "PalliativeCarePrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PalliativeCarePrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "PalliativeCarePrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PalliativeCarePrescription: no update after delete");
    }
}
