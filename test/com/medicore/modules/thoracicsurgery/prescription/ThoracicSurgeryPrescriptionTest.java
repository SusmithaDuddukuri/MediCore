package com.medicore.modules.thoracicsurgery.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class ThoracicSurgeryPrescriptionTest {
    private ThoracicSurgeryPrescriptionTest() { }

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
        ThoracicSurgeryPrescriptionService service = new ThoracicSurgeryPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ThoracicSurgeryPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ThoracicSurgeryPrescription: empty form rejected field by field");

        ThoracicSurgeryPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ThoracicSurgeryPrescription: create then find");
        Check.that(ThoracicSurgeryPrescription.decode(created.encode()).equals(created), "ThoracicSurgeryPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "ThoracicSurgeryPrescription: form round trip");

        ThoracicSurgeryPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "ThoracicSurgeryPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "ThoracicSurgeryPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "ThoracicSurgeryPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "ThoracicSurgeryPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "ThoracicSurgeryPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "ThoracicSurgeryPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "ThoracicSurgeryPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "ThoracicSurgeryPrescription: instructions updated");
        Check.that(new ThoracicSurgeryPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ThoracicSurgeryPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "ThoracicSurgeryPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ThoracicSurgeryPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ThoracicSurgeryPrescription: CSV has a header and one row");

        ThoracicSurgeryPrescriptionReport report = ThoracicSurgeryPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "ThoracicSurgeryPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ThoracicSurgeryPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ThoracicSurgeryPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "ThoracicSurgeryPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ThoracicSurgeryPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ThoracicSurgeryPrescription: filters drop a mismatch");

        ThoracicSurgeryPrescriptionImporter importer = new ThoracicSurgeryPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ThoracicSurgeryPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ThoracicSurgeryPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ThoracicSurgeryPrescription: bad row refused");
        Check.that(service.all().size() == 2, "ThoracicSurgeryPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ThoracicSurgeryPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "ThoracicSurgeryPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ThoracicSurgeryPrescription: no update after delete");
    }
}
