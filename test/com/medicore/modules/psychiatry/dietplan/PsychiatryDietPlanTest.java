package com.medicore.modules.psychiatry.dietplan;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for diet plans. */
public final class PsychiatryDietPlanTest {
    private PsychiatryDietPlanTest() { }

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
        PsychiatryDietPlanService service = new PsychiatryDietPlanService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PsychiatryDietPlan: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PsychiatryDietPlan: empty form rejected field by field");

        PsychiatryDietPlan created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PsychiatryDietPlan: create then find");
        Check.that(PsychiatryDietPlan.decode(created.encode()).equals(created), "PsychiatryDietPlan: encode and decode");
        Check.that(created.toForm().equals(first()), "PsychiatryDietPlan: form round trip");

        PsychiatryDietPlan changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PsychiatryDietPlan: patientName updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "PsychiatryDietPlan: startDate updated");
        Check.that(changed.dietType().equals("Liquid"),
                "PsychiatryDietPlan: dietType updated");
        Check.that(changed.mealsPerDay().equals("4"),
                "PsychiatryDietPlan: mealsPerDay updated");
        Check.that(changed.dietitian().equals("Dietitian 2"),
                "PsychiatryDietPlan: dietitian updated");
        Check.that(changed.costPerDay().equals("102.50"),
                "PsychiatryDietPlan: costPerDay updated");
        Check.that(changed.days().equals("4"),
                "PsychiatryDietPlan: days updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "PsychiatryDietPlan: instructions updated");
        Check.that(new PsychiatryDietPlanService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PsychiatryDietPlan: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PsychiatryDietPlan: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PsychiatryDietPlan: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PsychiatryDietPlan: CSV has a header and one row");

        PsychiatryDietPlanReport report = PsychiatryDietPlanReport.of(service.all());
        Check.that(report.count() == 1, "PsychiatryDietPlan: report counts rows");
        Check.that(report.dietTypeCounts().get("Liquid") == 1L,
                "PsychiatryDietPlan: count by dietType");
        Check.that(report.mealsPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PsychiatryDietPlan: total of mealsPerDay");
        Check.that(report.costPerDayTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PsychiatryDietPlan: total of costPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PsychiatryDietPlan: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "PsychiatryDietPlan: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("dietType", "Liquid");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PsychiatryDietPlan: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PsychiatryDietPlan: filters drop a mismatch");

        PsychiatryDietPlanImporter importer = new PsychiatryDietPlanImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PsychiatryDietPlan: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PsychiatryDietPlan: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PsychiatryDietPlan: bad row refused");
        Check.that(service.all().size() == 2, "PsychiatryDietPlan: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PsychiatryDietPlan: delete");
        Check.that(service.find(created.id()).isEmpty(), "PsychiatryDietPlan: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PsychiatryDietPlan: no update after delete");
    }
}
