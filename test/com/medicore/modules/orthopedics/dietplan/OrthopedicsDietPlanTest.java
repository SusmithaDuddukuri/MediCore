package com.medicore.modules.orthopedics.dietplan;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for diet plans. */
public final class OrthopedicsDietPlanTest {
    private OrthopedicsDietPlanTest() { }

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
        OrthopedicsDietPlanService service = new OrthopedicsDietPlanService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OrthopedicsDietPlan: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OrthopedicsDietPlan: empty form rejected field by field");

        OrthopedicsDietPlan created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OrthopedicsDietPlan: create then find");
        Check.that(OrthopedicsDietPlan.decode(created.encode()).equals(created), "OrthopedicsDietPlan: encode and decode");
        Check.that(created.toForm().equals(first()), "OrthopedicsDietPlan: form round trip");

        OrthopedicsDietPlan changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OrthopedicsDietPlan: patientName updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "OrthopedicsDietPlan: startDate updated");
        Check.that(changed.dietType().equals("Liquid"),
                "OrthopedicsDietPlan: dietType updated");
        Check.that(changed.mealsPerDay().equals("4"),
                "OrthopedicsDietPlan: mealsPerDay updated");
        Check.that(changed.dietitian().equals("Dietitian 2"),
                "OrthopedicsDietPlan: dietitian updated");
        Check.that(changed.costPerDay().equals("102.50"),
                "OrthopedicsDietPlan: costPerDay updated");
        Check.that(changed.days().equals("4"),
                "OrthopedicsDietPlan: days updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "OrthopedicsDietPlan: instructions updated");
        Check.that(new OrthopedicsDietPlanService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OrthopedicsDietPlan: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OrthopedicsDietPlan: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OrthopedicsDietPlan: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OrthopedicsDietPlan: CSV has a header and one row");

        OrthopedicsDietPlanReport report = OrthopedicsDietPlanReport.of(service.all());
        Check.that(report.count() == 1, "OrthopedicsDietPlan: report counts rows");
        Check.that(report.dietTypeCounts().get("Liquid") == 1L,
                "OrthopedicsDietPlan: count by dietType");
        Check.that(report.mealsPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsDietPlan: total of mealsPerDay");
        Check.that(report.costPerDayTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OrthopedicsDietPlan: total of costPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsDietPlan: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "OrthopedicsDietPlan: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("dietType", "Liquid");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OrthopedicsDietPlan: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OrthopedicsDietPlan: filters drop a mismatch");

        OrthopedicsDietPlanImporter importer = new OrthopedicsDietPlanImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OrthopedicsDietPlan: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OrthopedicsDietPlan: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OrthopedicsDietPlan: bad row refused");
        Check.that(service.all().size() == 2, "OrthopedicsDietPlan: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OrthopedicsDietPlan: delete");
        Check.that(service.find(created.id()).isEmpty(), "OrthopedicsDietPlan: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OrthopedicsDietPlan: no update after delete");
    }
}
