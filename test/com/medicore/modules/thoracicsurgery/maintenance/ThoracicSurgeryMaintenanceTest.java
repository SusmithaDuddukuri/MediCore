package com.medicore.modules.thoracicsurgery.maintenance;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for maintenance requests. */
public final class ThoracicSurgeryMaintenanceTest {
    private ThoracicSurgeryMaintenanceTest() { }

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
        ThoracicSurgeryMaintenanceService service = new ThoracicSurgeryMaintenanceService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ThoracicSurgeryMaintenance: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ThoracicSurgeryMaintenance: empty form rejected field by field");

        ThoracicSurgeryMaintenance created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ThoracicSurgeryMaintenance: create then find");
        Check.that(ThoracicSurgeryMaintenance.decode(created.encode()).equals(created), "ThoracicSurgeryMaintenance: encode and decode");
        Check.that(created.toForm().equals(first()), "ThoracicSurgeryMaintenance: form round trip");

        ThoracicSurgeryMaintenance changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "ThoracicSurgeryMaintenance: itemName updated");
        Check.that(changed.reportedOn().equals("2026-03-15"),
                "ThoracicSurgeryMaintenance: reportedOn updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "ThoracicSurgeryMaintenance: reportedBy updated");
        Check.that(changed.severity().equals("High"),
                "ThoracicSurgeryMaintenance: severity updated");
        Check.that(changed.technician().equals("Technician 2"),
                "ThoracicSurgeryMaintenance: technician updated");
        Check.that(changed.estimate().equals("102.50"),
                "ThoracicSurgeryMaintenance: estimate updated");
        Check.that(changed.downtimeHours().equals("4"),
                "ThoracicSurgeryMaintenance: downtimeHours updated");
        Check.that(changed.problem().equals("Problem 2"),
                "ThoracicSurgeryMaintenance: problem updated");
        Check.that(new ThoracicSurgeryMaintenanceService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ThoracicSurgeryMaintenance: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "ThoracicSurgeryMaintenance: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ThoracicSurgeryMaintenance: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ThoracicSurgeryMaintenance: CSV has a header and one row");

        ThoracicSurgeryMaintenanceReport report = ThoracicSurgeryMaintenanceReport.of(service.all());
        Check.that(report.count() == 1, "ThoracicSurgeryMaintenance: report counts rows");
        Check.that(report.severityCounts().get("High") == 1L,
                "ThoracicSurgeryMaintenance: count by severity");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "ThoracicSurgeryMaintenance: total of estimate");
        Check.that(report.downtimeHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ThoracicSurgeryMaintenance: total of downtimeHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "ThoracicSurgeryMaintenance: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "High");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ThoracicSurgeryMaintenance: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ThoracicSurgeryMaintenance: filters drop a mismatch");

        ThoracicSurgeryMaintenanceImporter importer = new ThoracicSurgeryMaintenanceImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ThoracicSurgeryMaintenance: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ThoracicSurgeryMaintenance: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ThoracicSurgeryMaintenance: bad row refused");
        Check.that(service.all().size() == 2, "ThoracicSurgeryMaintenance: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ThoracicSurgeryMaintenance: delete");
        Check.that(service.find(created.id()).isEmpty(), "ThoracicSurgeryMaintenance: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ThoracicSurgeryMaintenance: no update after delete");
    }
}
