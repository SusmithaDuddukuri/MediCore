package com.medicore.modules.emergency.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class EmergencyStockTest {
    private EmergencyStockTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", "Item name 1");
        form.put("batch", "Batch 1");
        form.put("quantity", "3");
        form.put("reorderLevel", "3");
        form.put("unitPrice", "101.50");
        form.put("expiresOn", "2026-02-15");
        form.put("supplier", "Supplier 1");
        form.put("notes", "Notes 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", "Item name 2");
        form.put("batch", "Batch 2");
        form.put("quantity", "4");
        form.put("reorderLevel", "4");
        form.put("unitPrice", "102.50");
        form.put("expiresOn", "2026-03-15");
        form.put("supplier", "Supplier 2");
        form.put("notes", "Notes 2");
        return form;
    }

    public static void run(Path dataDir) {
        EmergencyStockService service = new EmergencyStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EmergencyStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EmergencyStock: empty form rejected field by field");

        EmergencyStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EmergencyStock: create then find");
        Check.that(EmergencyStock.decode(created.encode()).equals(created), "EmergencyStock: encode and decode");
        Check.that(created.toForm().equals(first()), "EmergencyStock: form round trip");

        EmergencyStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "EmergencyStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "EmergencyStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "EmergencyStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "EmergencyStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "EmergencyStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "EmergencyStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "EmergencyStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "EmergencyStock: notes updated");
        Check.that(new EmergencyStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EmergencyStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "EmergencyStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EmergencyStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EmergencyStock: CSV has a header and one row");

        EmergencyStockReport report = EmergencyStockReport.of(service.all());
        Check.that(report.count() == 1, "EmergencyStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "EmergencyStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "EmergencyStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EmergencyStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EmergencyStock: filters drop a mismatch");

        EmergencyStockImporter importer = new EmergencyStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EmergencyStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EmergencyStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EmergencyStock: bad row refused");
        Check.that(service.all().size() == 2, "EmergencyStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EmergencyStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "EmergencyStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EmergencyStock: no update after delete");
    }
}
