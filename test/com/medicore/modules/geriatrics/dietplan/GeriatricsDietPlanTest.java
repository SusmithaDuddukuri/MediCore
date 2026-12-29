package com.medicore.modules.geriatrics.dietplan;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for diet plans. */
public final class GeriatricsDietPlanTest {
    private GeriatricsDietPlanTest() { }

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
        GeriatricsDietPlanService service = new GeriatricsDietPlanService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GeriatricsDietPlan: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GeriatricsDietPlan: empty form rejected field by field");

        GeriatricsDietPlan created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GeriatricsDietPlan: create then find");
        Check.that(GeriatricsDietPlan.decode(created.encode()).equals(created), "GeriatricsDietPlan: encode and decode");
        Check.that(created.toForm().equals(first()), "GeriatricsDietPlan: form round trip");

        GeriatricsDietPlan changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GeriatricsDietPlan: patientName updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "GeriatricsDietPlan: startDate updated");
        Check.that(changed.dietType().equals("Liquid"),
                "GeriatricsDietPlan: dietType updated");
        Check.that(changed.mealsPerDay().equals("4"),
                "GeriatricsDietPlan: mealsPerDay updated");
        Check.that(changed.dietitian().equals("Dietitian 2"),
                "GeriatricsDietPlan: dietitian updated");
        Check.that(changed.costPerDay().equals("102.50"),
                "GeriatricsDietPlan: costPerDay updated");
        Check.that(changed.days().equals("4"),
                "GeriatricsDietPlan: days updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "GeriatricsDietPlan: instructions updated");
        Check.that(new GeriatricsDietPlanService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GeriatricsDietPlan: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GeriatricsDietPlan: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GeriatricsDietPlan: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GeriatricsDietPlan: CSV has a header and one row");

        GeriatricsDietPlanReport report = GeriatricsDietPlanReport.of(service.all());
        Check.that(report.count() == 1, "GeriatricsDietPlan: report counts rows");
        Check.that(report.dietTypeCounts().get("Liquid") == 1L,
                "GeriatricsDietPlan: count by dietType");
        Check.that(report.mealsPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeriatricsDietPlan: total of mealsPerDay");
        Check.that(report.costPerDayTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GeriatricsDietPlan: total of costPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeriatricsDietPlan: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "GeriatricsDietPlan: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("dietType", "Liquid");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GeriatricsDietPlan: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GeriatricsDietPlan: filters drop a mismatch");

        GeriatricsDietPlanImporter importer = new GeriatricsDietPlanImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GeriatricsDietPlan: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GeriatricsDietPlan: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GeriatricsDietPlan: bad row refused");
        Check.that(service.all().size() == 2, "GeriatricsDietPlan: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GeriatricsDietPlan: delete");
        Check.that(service.find(created.id()).isEmpty(), "GeriatricsDietPlan: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GeriatricsDietPlan: no update after delete");
    }
}
