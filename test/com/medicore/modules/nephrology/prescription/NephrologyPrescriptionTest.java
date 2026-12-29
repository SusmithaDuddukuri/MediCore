package com.medicore.modules.nephrology.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class NephrologyPrescriptionTest {
    private NephrologyPrescriptionTest() { }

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
        NephrologyPrescriptionService service = new NephrologyPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NephrologyPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NephrologyPrescription: empty form rejected field by field");

        NephrologyPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NephrologyPrescription: create then find");
        Check.that(NephrologyPrescription.decode(created.encode()).equals(created), "NephrologyPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "NephrologyPrescription: form round trip");

        NephrologyPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "NephrologyPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "NephrologyPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "NephrologyPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "NephrologyPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "NephrologyPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "NephrologyPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "NephrologyPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "NephrologyPrescription: instructions updated");
        Check.that(new NephrologyPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NephrologyPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "NephrologyPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NephrologyPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NephrologyPrescription: CSV has a header and one row");

        NephrologyPrescriptionReport report = NephrologyPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "NephrologyPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NephrologyPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NephrologyPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "NephrologyPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NephrologyPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NephrologyPrescription: filters drop a mismatch");

        NephrologyPrescriptionImporter importer = new NephrologyPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NephrologyPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NephrologyPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NephrologyPrescription: bad row refused");
        Check.that(service.all().size() == 2, "NephrologyPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NephrologyPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "NephrologyPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NephrologyPrescription: no update after delete");
    }
}
