package com.medicore.modules.physiotherapy.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class PhysiotherapyPrescriptionTest {
    private PhysiotherapyPrescriptionTest() { }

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
        PhysiotherapyPrescriptionService service = new PhysiotherapyPrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PhysiotherapyPrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PhysiotherapyPrescription: empty form rejected field by field");

        PhysiotherapyPrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PhysiotherapyPrescription: create then find");
        Check.that(PhysiotherapyPrescription.decode(created.encode()).equals(created), "PhysiotherapyPrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "PhysiotherapyPrescription: form round trip");

        PhysiotherapyPrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PhysiotherapyPrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "PhysiotherapyPrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "PhysiotherapyPrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "PhysiotherapyPrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "PhysiotherapyPrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "PhysiotherapyPrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "PhysiotherapyPrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "PhysiotherapyPrescription: instructions updated");
        Check.that(new PhysiotherapyPrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PhysiotherapyPrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PhysiotherapyPrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PhysiotherapyPrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PhysiotherapyPrescription: CSV has a header and one row");

        PhysiotherapyPrescriptionReport report = PhysiotherapyPrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "PhysiotherapyPrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PhysiotherapyPrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PhysiotherapyPrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "PhysiotherapyPrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PhysiotherapyPrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PhysiotherapyPrescription: filters drop a mismatch");

        PhysiotherapyPrescriptionImporter importer = new PhysiotherapyPrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PhysiotherapyPrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PhysiotherapyPrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PhysiotherapyPrescription: bad row refused");
        Check.that(service.all().size() == 2, "PhysiotherapyPrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PhysiotherapyPrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "PhysiotherapyPrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PhysiotherapyPrescription: no update after delete");
    }
}
