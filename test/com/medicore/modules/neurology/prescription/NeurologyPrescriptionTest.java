package com.medicore.modules.neurology.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class NeurologyPrescriptionTest {
    private NeurologyPrescriptionTest() { }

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
        NeurologyPrescriptionService service = new NeurologyPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeurologyPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeurologyPrescription: empty form rejected field by field");

        NeurologyPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeurologyPrescription: create then find");
        Check.that(NeurologyPrescription.decode(created.encode()).equals(created), "NeurologyPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "NeurologyPrescription: form round trip");

        NeurologyPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "NeurologyPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "NeurologyPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "NeurologyPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "NeurologyPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "NeurologyPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "NeurologyPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "NeurologyPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "NeurologyPrescription: instructions updated");
        Check.that(new NeurologyPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeurologyPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "NeurologyPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeurologyPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeurologyPrescription: CSV has a header and one row");

        NeurologyPrescriptionReport report = NeurologyPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "NeurologyPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurologyPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurologyPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeurologyPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeurologyPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeurologyPrescription: filters drop a mismatch");

        NeurologyPrescriptionImporter importer = new NeurologyPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeurologyPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeurologyPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeurologyPrescription: bad row refused");
        Check.that(service.all().size() == 2, "NeurologyPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeurologyPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeurologyPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeurologyPrescription: no update after delete");
    }
}
