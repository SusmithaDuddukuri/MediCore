package com.medicore.modules.infectiousdisease.prescription;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for prescriptions. */
public final class InfectiousDiseasePrescriptionTest {
    private InfectiousDiseasePrescriptionTest() { }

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
        InfectiousDiseasePrescriptionService service = new InfectiousDiseasePrescriptionService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "InfectiousDiseasePrescription: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "InfectiousDiseasePrescription: empty form rejected field by field");

        InfectiousDiseasePrescription created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "InfectiousDiseasePrescription: create then find");
        Check.that(InfectiousDiseasePrescription.decode(created.encode()).equals(created), "InfectiousDiseasePrescription: encode and decode");
        Check.that(created.toForm().equals(first()), "InfectiousDiseasePrescription: form round trip");

        InfectiousDiseasePrescription changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "InfectiousDiseasePrescription: patientName updated");
        Check.that(changed.medicine().equals("Medicine 2"),
                "InfectiousDiseasePrescription: medicine updated");
        Check.that(changed.dosage().equals("Dosage 2"),
                "InfectiousDiseasePrescription: dosage updated");
        Check.that(changed.timesPerDay().equals("4"),
                "InfectiousDiseasePrescription: timesPerDay updated");
        Check.that(changed.days().equals("4"),
                "InfectiousDiseasePrescription: days updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "InfectiousDiseasePrescription: startDate updated");
        Check.that(changed.prescriber().equals("Prescriber 2"),
                "InfectiousDiseasePrescription: prescriber updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "InfectiousDiseasePrescription: instructions updated");
        Check.that(new InfectiousDiseasePrescriptionService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "InfectiousDiseasePrescription: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "InfectiousDiseasePrescription: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "InfectiousDiseasePrescription: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "InfectiousDiseasePrescription: CSV has a header and one row");

        InfectiousDiseasePrescriptionReport report = InfectiousDiseasePrescriptionReport.of(service.all());
        Check.that(report.count() == 1, "InfectiousDiseasePrescription: report counts rows");
        Check.that(report.timesPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "InfectiousDiseasePrescription: total of timesPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "InfectiousDiseasePrescription: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "InfectiousDiseasePrescription: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "InfectiousDiseasePrescription: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "InfectiousDiseasePrescription: filters drop a mismatch");

        InfectiousDiseasePrescriptionImporter importer = new InfectiousDiseasePrescriptionImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "InfectiousDiseasePrescription: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "InfectiousDiseasePrescription: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "InfectiousDiseasePrescription: bad row refused");
        Check.that(service.all().size() == 2, "InfectiousDiseasePrescription: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "InfectiousDiseasePrescription: delete");
        Check.that(service.find(created.id()).isEmpty(), "InfectiousDiseasePrescription: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "InfectiousDiseasePrescription: no update after delete");
    }
}
