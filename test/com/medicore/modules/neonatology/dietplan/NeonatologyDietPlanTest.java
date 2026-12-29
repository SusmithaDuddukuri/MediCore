package com.medicore.modules.neonatology.dietplan;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for diet plans. */
public final class NeonatologyDietPlanTest {
    private NeonatologyDietPlanTest() { }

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
        NeonatologyDietPlanService service = new NeonatologyDietPlanService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeonatologyDietPlan: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeonatologyDietPlan: empty form rejected field by field");

        NeonatologyDietPlan created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeonatologyDietPlan: create then find");
        Check.that(NeonatologyDietPlan.decode(created.encode()).equals(created), "NeonatologyDietPlan: encode and decode");
        Check.that(created.toForm().equals(first()), "NeonatologyDietPlan: form round trip");

        NeonatologyDietPlan changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "NeonatologyDietPlan: patientName updated");
        Check.that(changed.startDate().equals("2026-03-15"),
                "NeonatologyDietPlan: startDate updated");
        Check.that(changed.dietType().equals("Liquid"),
                "NeonatologyDietPlan: dietType updated");
        Check.that(changed.mealsPerDay().equals("4"),
                "NeonatologyDietPlan: mealsPerDay updated");
        Check.that(changed.dietitian().equals("Dietitian 2"),
                "NeonatologyDietPlan: dietitian updated");
        Check.that(changed.costPerDay().equals("102.50"),
                "NeonatologyDietPlan: costPerDay updated");
        Check.that(changed.days().equals("4"),
                "NeonatologyDietPlan: days updated");
        Check.that(changed.instructions().equals("Instructions 2"),
                "NeonatologyDietPlan: instructions updated");
        Check.that(new NeonatologyDietPlanService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeonatologyDietPlan: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "NeonatologyDietPlan: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeonatologyDietPlan: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeonatologyDietPlan: CSV has a header and one row");

        NeonatologyDietPlanReport report = NeonatologyDietPlanReport.of(service.all());
        Check.that(report.count() == 1, "NeonatologyDietPlan: report counts rows");
        Check.that(report.dietTypeCounts().get("Liquid") == 1L,
                "NeonatologyDietPlan: count by dietType");
        Check.that(report.mealsPerDayTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeonatologyDietPlan: total of mealsPerDay");
        Check.that(report.costPerDayTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "NeonatologyDietPlan: total of costPerDay");
        Check.that(report.daysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeonatologyDietPlan: total of days");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeonatologyDietPlan: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("dietType", "Liquid");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeonatologyDietPlan: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeonatologyDietPlan: filters drop a mismatch");

        NeonatologyDietPlanImporter importer = new NeonatologyDietPlanImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeonatologyDietPlan: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeonatologyDietPlan: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeonatologyDietPlan: bad row refused");
        Check.that(service.all().size() == 2, "NeonatologyDietPlan: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeonatologyDietPlan: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeonatologyDietPlan: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeonatologyDietPlan: no update after delete");
    }
}
