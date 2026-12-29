package com.medicore.modules.gastroenterology.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class GastroenterologyPrescriptionTest {
    private GastroenterologyPrescriptionTest() { }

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
        GastroenterologyPrescriptionService service = new GastroenterologyPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GastroenterologyPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GastroenterologyPrescription: empty form rejected field by field");

        GastroenterologyPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GastroenterologyPrescription: create then find");
        Check.that(GastroenterologyPrescription.decode(created.encode()).equals(created), "GastroenterologyPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "GastroenterologyPrescription: form round trip");

        GastroenterologyPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GastroenterologyPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "GastroenterologyPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "GastroenterologyPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "GastroenterologyPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "GastroenterologyPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "GastroenterologyPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "GastroenterologyPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "GastroenterologyPrescription: instructions updated");
        Check.that(new GastroenterologyPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GastroenterologyPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GastroenterologyPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GastroenterologyPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GastroenterologyPrescription: CSV has a header and one row");

        GastroenterologyPrescriptionReport report = GastroenterologyPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "GastroenterologyPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GastroenterologyPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GastroenterologyPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "GastroenterologyPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GastroenterologyPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GastroenterologyPrescription: filters drop a mismatch");

        GastroenterologyPrescriptionImporter importer = new GastroenterologyPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GastroenterologyPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GastroenterologyPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GastroenterologyPrescription: bad row refused");
        Check.that(service.all().size() == 2, "GastroenterologyPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GastroenterologyPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "GastroenterologyPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GastroenterologyPrescription: no update after delete");
    }
}
