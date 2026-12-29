package com.medicore.modules.emergency.maintenance;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for maintenance requests. */
public final class EmergencyMaintenanceTest {
    private EmergencyMaintenanceTest() { }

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
        EmergencyMaintenanceService service = new EmergencyMaintenanceService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EmergencyMaintenance: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EmergencyMaintenance: empty form rejected field by field");

        EmergencyMaintenance created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EmergencyMaintenance: create then find");
        Check.that(EmergencyMaintenance.decode(created.encode()).equals(created), "EmergencyMaintenance: encode and decode");
        Check.that(created.toForm().equals(first()), "EmergencyMaintenance: form round trip");

        EmergencyMaintenance changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "EmergencyMaintenance: itemName updated");
        Check.that(changed.reportedOn().equals("2026-03-15"),
                "EmergencyMaintenance: reportedOn updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "EmergencyMaintenance: reportedBy updated");
        Check.that(changed.severity().equals("High"),
                "EmergencyMaintenance: severity updated");
        Check.that(changed.technician().equals("Technician 2"),
                "EmergencyMaintenance: technician updated");
        Check.that(changed.estimate().equals("102.50"),
                "EmergencyMaintenance: estimate updated");
        Check.that(changed.downtimeHours().equals("4"),
                "EmergencyMaintenance: downtimeHours updated");
        Check.that(changed.problem().equals("Problem 2"),
                "EmergencyMaintenance: problem updated");
        Check.that(new EmergencyMaintenanceService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EmergencyMaintenance: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "EmergencyMaintenance: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EmergencyMaintenance: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EmergencyMaintenance: CSV has a header and one row");

        EmergencyMaintenanceReport report = EmergencyMaintenanceReport.of(service.all());
        Check.that(report.count() == 1, "EmergencyMaintenance: report counts rows");
        Check.that(report.severityCounts().get("High") == 1L,
                "EmergencyMaintenance: count by severity");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "EmergencyMaintenance: total of estimate");
        Check.that(report.downtimeHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyMaintenance: total of downtimeHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "EmergencyMaintenance: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "High");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EmergencyMaintenance: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EmergencyMaintenance: filters drop a mismatch");

        EmergencyMaintenanceImporter importer = new EmergencyMaintenanceImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EmergencyMaintenance: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EmergencyMaintenance: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EmergencyMaintenance: bad row refused");
        Check.that(service.all().size() == 2, "EmergencyMaintenance: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EmergencyMaintenance: delete");
        Check.that(service.find(created.id()).isEmpty(), "EmergencyMaintenance: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EmergencyMaintenance: no update after delete");
    }
}
