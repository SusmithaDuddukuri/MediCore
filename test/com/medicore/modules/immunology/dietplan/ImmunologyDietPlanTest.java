package com.medicore.modules.immunology.dietplan;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for diet plans. */
public final class ImmunologyDietPlanTest {
    private ImmunologyDietPlanTest() { }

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
        ImmunologyDietPlanService service = new ImmunologyDietPlanService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ImmunologyDietPlan: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ImmunologyDietPlan: empty form rejected field by field");

        ImmunologyDietPlan created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ImmunologyDietPlan: create then find");
        Check.that(ImmunologyDietPlan.decode(created.encode()).equals(created), "ImmunologyDietPlan: encode and decode");
        Check.that(created.toForm().equals(first()), "ImmunologyDietPlan: form round trip");

        ImmunologyDietPlan changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "ImmunologyDietPlan: patientName updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "ImmunologyDietPlan: startDate updated");
        Check.that(changed.dietType().equals("Liquid"),
                "ImmunologyDietPlan: dietType updated");
        Check.that(changed.mealsPerDay().equals("4"),
                "ImmunologyDietPlan: mealsPerDay updated");
        Check.that(changed.dietitian().equals("Dietitian 2"),
                "ImmunologyDietPlan: dietitian updated");
        Check.that(changed.costPerDay().equals("102.50"),
                "ImmunologyDietPlan: costPerDay updated");
        Check.that(changed.days().equals("4"),
                "ImmunologyDietPlan: days updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "ImmunologyDietPlan: instructions updated");
        Check.that(new ImmunologyDietPlanService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ImmunologyDietPlan: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "ImmunologyDietPlan: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ImmunologyDietPlan: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ImmunologyDietPlan: CSV has a header and one row");

        ImmunologyDietPlanReport report = ImmunologyDietPlanReport.of(service.all());
        Check.that(report.count() == 1, "ImmunologyDietPlan: report counts rows");
        Check.that(report.dietTypeCounts().get("Liquid") == 1L,
                "ImmunologyDietPlan: count by dietType");
        Check.that(report.mealsPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ImmunologyDietPlan: total of mealsPerDay");
        Check.that(report.costPerDayTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "ImmunologyDietPlan: total of costPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ImmunologyDietPlan: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "ImmunologyDietPlan: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("dietType", "Liquid");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ImmunologyDietPlan: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ImmunologyDietPlan: filters drop a mismatch");

        ImmunologyDietPlanImporter importer = new ImmunologyDietPlanImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ImmunologyDietPlan: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ImmunologyDietPlan: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ImmunologyDietPlan: bad row refused");
        Check.that(service.all().size() == 2, "ImmunologyDietPlan: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ImmunologyDietPlan: delete");
        Check.that(service.find(created.id()).isEmpty(), "ImmunologyDietPlan: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ImmunologyDietPlan: no update after delete");
    }
}
