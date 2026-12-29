package com.medicore.modules.palliativecare.dietplan;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for diet plans. */
public final class PalliativeCareDietPlanTest {
    private PalliativeCareDietPlanTest() { }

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
        PalliativeCareDietPlanService service = new PalliativeCareDietPlanService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PalliativeCareDietPlan: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PalliativeCareDietPlan: empty form rejected field by field");

        PalliativeCareDietPlan created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PalliativeCareDietPlan: create then find");
        Check.that(PalliativeCareDietPlan.decode(created.encode()).equals(created), "PalliativeCareDietPlan: encode and decode");
        Check.that(created.toForm().equals(first()), "PalliativeCareDietPlan: form round trip");

        PalliativeCareDietPlan changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PalliativeCareDietPlan: patientName updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "PalliativeCareDietPlan: startDate updated");
        Check.that(changed.dietType().equals("Liquid"),
                "PalliativeCareDietPlan: dietType updated");
        Check.that(changed.mealsPerDay().equals("4"),
                "PalliativeCareDietPlan: mealsPerDay updated");
        Check.that(changed.dietitian().equals("Dietitian 2"),
                "PalliativeCareDietPlan: dietitian updated");
        Check.that(changed.costPerDay().equals("102.50"),
                "PalliativeCareDietPlan: costPerDay updated");
        Check.that(changed.days().equals("4"),
                "PalliativeCareDietPlan: days updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "PalliativeCareDietPlan: instructions updated");
        Check.that(new PalliativeCareDietPlanService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PalliativeCareDietPlan: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PalliativeCareDietPlan: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PalliativeCareDietPlan: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PalliativeCareDietPlan: CSV has a header and one row");

        PalliativeCareDietPlanReport report = PalliativeCareDietPlanReport.of(service.all());
        Check.that(report.count() == 1, "PalliativeCareDietPlan: report counts rows");
        Check.that(report.dietTypeCounts().get("Liquid") == 1L,
                "PalliativeCareDietPlan: count by dietType");
        Check.that(report.mealsPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCareDietPlan: total of mealsPerDay");
        Check.that(report.costPerDayTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PalliativeCareDietPlan: total of costPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCareDietPlan: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "PalliativeCareDietPlan: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("dietType", "Liquid");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PalliativeCareDietPlan: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PalliativeCareDietPlan: filters drop a mismatch");

        PalliativeCareDietPlanImporter importer = new PalliativeCareDietPlanImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PalliativeCareDietPlan: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PalliativeCareDietPlan: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PalliativeCareDietPlan: bad row refused");
        Check.that(service.all().size() == 2, "PalliativeCareDietPlan: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PalliativeCareDietPlan: delete");
        Check.that(service.find(created.id()).isEmpty(), "PalliativeCareDietPlan: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PalliativeCareDietPlan: no update after delete");
    }
}
