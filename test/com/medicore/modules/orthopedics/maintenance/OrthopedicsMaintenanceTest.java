package com.medicore.modules.orthopedics.maintenance;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for maintenance requests. */
public final class OrthopedicsMaintenanceTest {
    private OrthopedicsMaintenanceTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", "Item name 1");
        form.put("reportedOn", "2026-02-15");
        form.put("reportedBy", "Reported by 1");
        form.put("severity", "Medium");
        form.put("technician", "Technician 1");
        form.put("estimate", "101.50");
        form.put("downtimeHours", "3");
        form.put("problem", "Problem 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", "Item name 2");
        form.put("reportedOn", "2026-03-15");
        form.put("reportedBy", "Reported by 2");
        form.put("severity", "High");
        form.put("technician", "Technician 2");
        form.put("estimate", "102.50");
        form.put("downtimeHours", "4");
        form.put("problem", "Problem 2");
        return form;
    }

    public static void run(Path dataDir) {
        OrthopedicsMaintenanceService service = new OrthopedicsMaintenanceService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OrthopedicsMaintenance: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OrthopedicsMaintenance: empty form rejected field by field");

        OrthopedicsMaintenance created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OrthopedicsMaintenance: create then find");
        Check.that(OrthopedicsMaintenance.decode(created.encode()).equals(created), "OrthopedicsMaintenance: encode and decode");
        Check.that(created.toForm().equals(first()), "OrthopedicsMaintenance: form round trip");

        OrthopedicsMaintenance changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "OrthopedicsMaintenance: itemName updated");
        Check.that(changed.reportedOn().equals("2026-03-15"),
                "OrthopedicsMaintenance: reportedOn updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "OrthopedicsMaintenance: reportedBy updated");
        Check.that(changed.severity().equals("High"),
                "OrthopedicsMaintenance: severity updated");
        Check.that(changed.technician().equals("Technician 2"),
                "OrthopedicsMaintenance: technician updated");
        Check.that(changed.estimate().equals("102.50"),
                "OrthopedicsMaintenance: estimate updated");
        Check.that(changed.downtimeHours().equals("4"),
                "OrthopedicsMaintenance: downtimeHours updated");
        Check.that(changed.problem().equals("Problem 2"),
                "OrthopedicsMaintenance: problem updated");
        Check.that(new OrthopedicsMaintenanceService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OrthopedicsMaintenance: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "OrthopedicsMaintenance: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OrthopedicsMaintenance: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OrthopedicsMaintenance: CSV has a header and one row");

        OrthopedicsMaintenanceReport report = OrthopedicsMaintenanceReport.of(service.all());
        Check.that(report.count() == 1, "OrthopedicsMaintenance: report counts rows");
        Check.that(report.severityCounts().get("High") == 1L,
                "OrthopedicsMaintenance: count by severity");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OrthopedicsMaintenance: total of estimate");
        Check.that(report.downtimeHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsMaintenance: total of downtimeHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "OrthopedicsMaintenance: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "High");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OrthopedicsMaintenance: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OrthopedicsMaintenance: filters drop a mismatch");

        OrthopedicsMaintenanceImporter importer = new OrthopedicsMaintenanceImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OrthopedicsMaintenance: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OrthopedicsMaintenance: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OrthopedicsMaintenance: bad row refused");
        Check.that(service.all().size() == 2, "OrthopedicsMaintenance: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OrthopedicsMaintenance: delete");
        Check.that(service.find(created.id()).isEmpty(), "OrthopedicsMaintenance: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OrthopedicsMaintenance: no update after delete");
    }
}
