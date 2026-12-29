package com.medicore.modules.endocrinology.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class EndocrinologyPrescriptionTest {
    private EndocrinologyPrescriptionTest() { }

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
        EndocrinologyPrescriptionService service = new EndocrinologyPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EndocrinologyPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EndocrinologyPrescription: empty form rejected field by field");

        EndocrinologyPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EndocrinologyPrescription: create then find");
        Check.that(EndocrinologyPrescription.decode(created.encode()).equals(created), "EndocrinologyPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "EndocrinologyPrescription: form round trip");

        EndocrinologyPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "EndocrinologyPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "EndocrinologyPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "EndocrinologyPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "EndocrinologyPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "EndocrinologyPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "EndocrinologyPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "EndocrinologyPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "EndocrinologyPrescription: instructions updated");
        Check.that(new EndocrinologyPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EndocrinologyPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "EndocrinologyPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EndocrinologyPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EndocrinologyPrescription: CSV has a header and one row");

        EndocrinologyPrescriptionReport report = EndocrinologyPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "EndocrinologyPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EndocrinologyPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EndocrinologyPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "EndocrinologyPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EndocrinologyPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EndocrinologyPrescription: filters drop a mismatch");

        EndocrinologyPrescriptionImporter importer = new EndocrinologyPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EndocrinologyPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EndocrinologyPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EndocrinologyPrescription: bad row refused");
        Check.that(service.all().size() == 2, "EndocrinologyPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EndocrinologyPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "EndocrinologyPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EndocrinologyPrescription: no update after delete");
    }
}
