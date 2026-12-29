package com.medicore.modules.pulmonology.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class PulmonologyPrescriptionTest {
    private PulmonologyPrescriptionTest() { }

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
        PulmonologyPrescriptionService service = new PulmonologyPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PulmonologyPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PulmonologyPrescription: empty form rejected field by field");

        PulmonologyPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PulmonologyPrescription: create then find");
        Check.that(PulmonologyPrescription.decode(created.encode()).equals(created), "PulmonologyPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "PulmonologyPrescription: form round trip");

        PulmonologyPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PulmonologyPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "PulmonologyPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "PulmonologyPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "PulmonologyPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "PulmonologyPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "PulmonologyPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "PulmonologyPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "PulmonologyPrescription: instructions updated");
        Check.that(new PulmonologyPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PulmonologyPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PulmonologyPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PulmonologyPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PulmonologyPrescription: CSV has a header and one row");

        PulmonologyPrescriptionReport report = PulmonologyPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "PulmonologyPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PulmonologyPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PulmonologyPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "PulmonologyPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PulmonologyPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PulmonologyPrescription: filters drop a mismatch");

        PulmonologyPrescriptionImporter importer = new PulmonologyPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PulmonologyPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PulmonologyPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PulmonologyPrescription: bad row refused");
        Check.that(service.all().size() == 2, "PulmonologyPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PulmonologyPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "PulmonologyPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PulmonologyPrescription: no update after delete");
    }
}
