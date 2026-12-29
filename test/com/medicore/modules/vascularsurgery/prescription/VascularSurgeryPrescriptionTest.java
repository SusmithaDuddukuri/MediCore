package com.medicore.modules.vascularsurgery.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class VascularSurgeryPrescriptionTest {
    private VascularSurgeryPrescriptionTest() { }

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
        VascularSurgeryPrescriptionService service = new VascularSurgeryPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "VascularSurgeryPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "VascularSurgeryPrescription: empty form rejected field by field");

        VascularSurgeryPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "VascularSurgeryPrescription: create then find");
        Check.that(VascularSurgeryPrescription.decode(created.encode()).equals(created), "VascularSurgeryPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "VascularSurgeryPrescription: form round trip");

        VascularSurgeryPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "VascularSurgeryPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "VascularSurgeryPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "VascularSurgeryPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "VascularSurgeryPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "VascularSurgeryPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "VascularSurgeryPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "VascularSurgeryPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "VascularSurgeryPrescription: instructions updated");
        Check.that(new VascularSurgeryPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "VascularSurgeryPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "VascularSurgeryPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "VascularSurgeryPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "VascularSurgeryPrescription: CSV has a header and one row");

        VascularSurgeryPrescriptionReport report = VascularSurgeryPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "VascularSurgeryPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "VascularSurgeryPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "VascularSurgeryPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "VascularSurgeryPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "VascularSurgeryPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "VascularSurgeryPrescription: filters drop a mismatch");

        VascularSurgeryPrescriptionImporter importer = new VascularSurgeryPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "VascularSurgeryPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "VascularSurgeryPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "VascularSurgeryPrescription: bad row refused");
        Check.that(service.all().size() == 2, "VascularSurgeryPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "VascularSurgeryPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "VascularSurgeryPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "VascularSurgeryPrescription: no update after delete");
    }
}
