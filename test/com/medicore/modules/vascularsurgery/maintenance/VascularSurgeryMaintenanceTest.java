package com.medicore.modules.vascularsurgery.maintenance;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for maintenance requests. */
public final class VascularSurgeryMaintenanceTest {
    private VascularSurgeryMaintenanceTest() { }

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
        VascularSurgeryMaintenanceService service = new VascularSurgeryMaintenanceService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "VascularSurgeryMaintenance: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "VascularSurgeryMaintenance: empty form rejected field by field");

        VascularSurgeryMaintenance created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "VascularSurgeryMaintenance: create then find");
        Check.that(VascularSurgeryMaintenance.decode(created.encode()).equals(created), "VascularSurgeryMaintenance: encode and decode");
        Check.that(created.toForm().equals(first()), "VascularSurgeryMaintenance: form round trip");

        VascularSurgeryMaintenance changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "VascularSurgeryMaintenance: itemName updated");
        Check.that(changed.reportedOn().equals("2026-03-15"),
                "VascularSurgeryMaintenance: reportedOn updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "VascularSurgeryMaintenance: reportedBy updated");
        Check.that(changed.severity().equals("High"),
                "VascularSurgeryMaintenance: severity updated");
        Check.that(changed.technician().equals("Technician 2"),
                "VascularSurgeryMaintenance: technician updated");
        Check.that(changed.estimate().equals("102.50"),
                "VascularSurgeryMaintenance: estimate updated");
        Check.that(changed.downtimeHours().equals("4"),
                "VascularSurgeryMaintenance: downtimeHours updated");
        Check.that(changed.problem().equals("Problem 2"),
                "VascularSurgeryMaintenance: problem updated");
        Check.that(new VascularSurgeryMaintenanceService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "VascularSurgeryMaintenance: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "VascularSurgeryMaintenance: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "VascularSurgeryMaintenance: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "VascularSurgeryMaintenance: CSV has a header and one row");

        VascularSurgeryMaintenanceReport report = VascularSurgeryMaintenanceReport.of(service.all());
        Check.that(report.count() == 1, "VascularSurgeryMaintenance: report counts rows");
        Check.that(report.severityCounts().get("High") == 1L,
                "VascularSurgeryMaintenance: count by severity");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "VascularSurgeryMaintenance: total of estimate");
        Check.that(report.downtimeHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "VascularSurgeryMaintenance: total of downtimeHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "VascularSurgeryMaintenance: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "High");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "VascularSurgeryMaintenance: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "VascularSurgeryMaintenance: filters drop a mismatch");

        VascularSurgeryMaintenanceImporter importer = new VascularSurgeryMaintenanceImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "VascularSurgeryMaintenance: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "VascularSurgeryMaintenance: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "VascularSurgeryMaintenance: bad row refused");
        Check.that(service.all().size() == 2, "VascularSurgeryMaintenance: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "VascularSurgeryMaintenance: delete");
        Check.that(service.find(created.id()).isEmpty(), "VascularSurgeryMaintenance: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "VascularSurgeryMaintenance: no update after delete");
    }
}
