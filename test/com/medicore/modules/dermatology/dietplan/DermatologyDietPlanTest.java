package com.medicore.modules.dermatology.dietplan;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for diet plans. */
public final class DermatologyDietPlanTest {
    private DermatologyDietPlanTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("startDate", "2026-02-15");
        form.put("dietType", "Soft");
        form.put("mealsPerDay", "3");
        form.put("dietitian", "Dietitian 1");
        form.put("costPerDay", "101.50");
        form.put("days", "3");
        form.put("instructions", "Instructions 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("startDate", "2026-03-15");
        form.put("dietType", "Liquid");
        form.put("mealsPerDay", "4");
        form.put("dietitian", "Dietitian 2");
        form.put("costPerDay", "102.50");
        form.put("days", "4");
        form.put("instructions", "Instructions 2");
        return form;
    }

    public static void run(Path dataDir) {
        DermatologyDietPlanService service = new DermatologyDietPlanService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "DermatologyDietPlan: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "DermatologyDietPlan: empty form rejected field by field");

        DermatologyDietPlan created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "DermatologyDietPlan: create then find");
        Check.that(DermatologyDietPlan.decode(created.encode()).equals(created), "DermatologyDietPlan: encode and decode");
        Check.that(created.toForm().equals(first()), "DermatologyDietPlan: form round trip");

        DermatologyDietPlan changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "DermatologyDietPlan: patientName updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "DermatologyDietPlan: startDate updated");
        Check.that(changed.dietType().equals("Liquid"),
                "DermatologyDietPlan: dietType updated");
        Check.that(changed.mealsPerDay().equals("4"),
                "DermatologyDietPlan: mealsPerDay updated");
        Check.that(changed.dietitian().equals("Dietitian 2"),
                "DermatologyDietPlan: dietitian updated");
        Check.that(changed.costPerDay().equals("102.50"),
                "DermatologyDietPlan: costPerDay updated");
        Check.that(changed.days().equals("4"),
                "DermatologyDietPlan: days updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "DermatologyDietPlan: instructions updated");
        Check.that(new DermatologyDietPlanService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "DermatologyDietPlan: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "DermatologyDietPlan: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "DermatologyDietPlan: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "DermatologyDietPlan: CSV has a header and one row");

        DermatologyDietPlanReport report = DermatologyDietPlanReport.of(service.all());
        Check.that(report.count() == 1, "DermatologyDietPlan: report counts rows");
        Check.that(report.dietTypeCounts().get("Liquid") == 1L,
                "DermatologyDietPlan: count by dietType");
        Check.that(report.mealsPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "DermatologyDietPlan: total of mealsPerDay");
        Check.that(report.costPerDayTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "DermatologyDietPlan: total of costPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "DermatologyDietPlan: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "DermatologyDietPlan: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("dietType", "Liquid");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "DermatologyDietPlan: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "DermatologyDietPlan: filters drop a mismatch");

        DermatologyDietPlanImporter importer = new DermatologyDietPlanImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "DermatologyDietPlan: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "DermatologyDietPlan: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "DermatologyDietPlan: bad row refused");
        Check.that(service.all().size() == 2, "DermatologyDietPlan: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "DermatologyDietPlan: delete");
        Check.that(service.find(created.id()).isEmpty(), "DermatologyDietPlan: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "DermatologyDietPlan: no update after delete");
    }
}
