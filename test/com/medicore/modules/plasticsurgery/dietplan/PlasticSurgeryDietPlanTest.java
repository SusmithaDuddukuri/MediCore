package com.medicore.modules.plasticsurgery.dietplan;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for diet plans. */
public final class PlasticSurgeryDietPlanTest {
    private PlasticSurgeryDietPlanTest() { }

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
        PlasticSurgeryDietPlanService service = new PlasticSurgeryDietPlanService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PlasticSurgeryDietPlan: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PlasticSurgeryDietPlan: empty form rejected field by field");

        PlasticSurgeryDietPlan created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PlasticSurgeryDietPlan: create then find");
        Check.that(PlasticSurgeryDietPlan.decode(created.encode()).equals(created), "PlasticSurgeryDietPlan: encode and decode");
        Check.that(created.toForm().equals(first()), "PlasticSurgeryDietPlan: form round trip");

        PlasticSurgeryDietPlan changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PlasticSurgeryDietPlan: patientName updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "PlasticSurgeryDietPlan: startDate updated");
        Check.that(changed.dietType().equals("Liquid"),
                "PlasticSurgeryDietPlan: dietType updated");
        Check.that(changed.mealsPerDay().equals("4"),
                "PlasticSurgeryDietPlan: mealsPerDay updated");
        Check.that(changed.dietitian().equals("Dietitian 2"),
                "PlasticSurgeryDietPlan: dietitian updated");
        Check.that(changed.costPerDay().equals("102.50"),
                "PlasticSurgeryDietPlan: costPerDay updated");
        Check.that(changed.days().equals("4"),
                "PlasticSurgeryDietPlan: days updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "PlasticSurgeryDietPlan: instructions updated");
        Check.that(new PlasticSurgeryDietPlanService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PlasticSurgeryDietPlan: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PlasticSurgeryDietPlan: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PlasticSurgeryDietPlan: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PlasticSurgeryDietPlan: CSV has a header and one row");

        PlasticSurgeryDietPlanReport report = PlasticSurgeryDietPlanReport.of(service.all());
        Check.that(report.count() == 1, "PlasticSurgeryDietPlan: report counts rows");
        Check.that(report.dietTypeCounts().get("Liquid") == 1L,
                "PlasticSurgeryDietPlan: count by dietType");
        Check.that(report.mealsPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PlasticSurgeryDietPlan: total of mealsPerDay");
        Check.that(report.costPerDayTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PlasticSurgeryDietPlan: total of costPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PlasticSurgeryDietPlan: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "PlasticSurgeryDietPlan: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("dietType", "Liquid");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PlasticSurgeryDietPlan: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PlasticSurgeryDietPlan: filters drop a mismatch");

        PlasticSurgeryDietPlanImporter importer = new PlasticSurgeryDietPlanImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PlasticSurgeryDietPlan: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PlasticSurgeryDietPlan: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PlasticSurgeryDietPlan: bad row refused");
        Check.that(service.all().size() == 2, "PlasticSurgeryDietPlan: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PlasticSurgeryDietPlan: delete");
        Check.that(service.find(created.id()).isEmpty(), "PlasticSurgeryDietPlan: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PlasticSurgeryDietPlan: no update after delete");
    }
}
