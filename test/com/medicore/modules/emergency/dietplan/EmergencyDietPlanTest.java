package com.medicore.modules.emergency.dietplan;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for diet plans. */
public final class EmergencyDietPlanTest {
    private EmergencyDietPlanTest() { }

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
        EmergencyDietPlanService service = new EmergencyDietPlanService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EmergencyDietPlan: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EmergencyDietPlan: empty form rejected field by field");

        EmergencyDietPlan created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EmergencyDietPlan: create then find");
        Check.that(EmergencyDietPlan.decode(created.encode()).equals(created), "EmergencyDietPlan: encode and decode");
        Check.that(created.toForm().equals(first()), "EmergencyDietPlan: form round trip");

        EmergencyDietPlan changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "EmergencyDietPlan: patientName updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "EmergencyDietPlan: startDate updated");
        Check.that(changed.dietType().equals("Liquid"),
                "EmergencyDietPlan: dietType updated");
        Check.that(changed.mealsPerDay().equals("4"),
                "EmergencyDietPlan: mealsPerDay updated");
        Check.that(changed.dietitian().equals("Dietitian 2"),
                "EmergencyDietPlan: dietitian updated");
        Check.that(changed.costPerDay().equals("102.50"),
                "EmergencyDietPlan: costPerDay updated");
        Check.that(changed.days().equals("4"),
                "EmergencyDietPlan: days updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "EmergencyDietPlan: instructions updated");
        Check.that(new EmergencyDietPlanService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EmergencyDietPlan: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "EmergencyDietPlan: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EmergencyDietPlan: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EmergencyDietPlan: CSV has a header and one row");

        EmergencyDietPlanReport report = EmergencyDietPlanReport.of(service.all());
        Check.that(report.count() == 1, "EmergencyDietPlan: report counts rows");
        Check.that(report.dietTypeCounts().get("Liquid") == 1L,
                "EmergencyDietPlan: count by dietType");
        Check.that(report.mealsPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyDietPlan: total of mealsPerDay");
        Check.that(report.costPerDayTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "EmergencyDietPlan: total of costPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyDietPlan: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "EmergencyDietPlan: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("dietType", "Liquid");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EmergencyDietPlan: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EmergencyDietPlan: filters drop a mismatch");

        EmergencyDietPlanImporter importer = new EmergencyDietPlanImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EmergencyDietPlan: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EmergencyDietPlan: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EmergencyDietPlan: bad row refused");
        Check.that(service.all().size() == 2, "EmergencyDietPlan: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EmergencyDietPlan: delete");
        Check.that(service.find(created.id()).isEmpty(), "EmergencyDietPlan: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EmergencyDietPlan: no update after delete");
    }
}
