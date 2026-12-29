package com.medicore.modules.otolaryngology.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class OtolaryngologyPrescriptionTest {
    private OtolaryngologyPrescriptionTest() { }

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
        OtolaryngologyPrescriptionService service = new OtolaryngologyPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OtolaryngologyPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OtolaryngologyPrescription: empty form rejected field by field");

        OtolaryngologyPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OtolaryngologyPrescription: create then find");
        Check.that(OtolaryngologyPrescription.decode(created.encode()).equals(created), "OtolaryngologyPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "OtolaryngologyPrescription: form round trip");

        OtolaryngologyPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OtolaryngologyPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "OtolaryngologyPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "OtolaryngologyPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "OtolaryngologyPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "OtolaryngologyPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "OtolaryngologyPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "OtolaryngologyPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "OtolaryngologyPrescription: instructions updated");
        Check.that(new OtolaryngologyPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OtolaryngologyPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OtolaryngologyPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OtolaryngologyPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OtolaryngologyPrescription: CSV has a header and one row");

        OtolaryngologyPrescriptionReport report = OtolaryngologyPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "OtolaryngologyPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OtolaryngologyPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OtolaryngologyPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "OtolaryngologyPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OtolaryngologyPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OtolaryngologyPrescription: filters drop a mismatch");

        OtolaryngologyPrescriptionImporter importer = new OtolaryngologyPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OtolaryngologyPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OtolaryngologyPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OtolaryngologyPrescription: bad row refused");
        Check.that(service.all().size() == 2, "OtolaryngologyPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OtolaryngologyPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "OtolaryngologyPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OtolaryngologyPrescription: no update after delete");
    }
}
