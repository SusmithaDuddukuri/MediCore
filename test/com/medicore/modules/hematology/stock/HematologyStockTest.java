package com.medicore.modules.hematology.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class HematologyStockTest {
    private HematologyStockTest() { }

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
        HematologyStockService service = new HematologyStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "HematologyStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "HematologyStock: empty form rejected field by field");

        HematologyStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "HematologyStock: create then find");
        Check.that(HematologyStock.decode(created.encode()).equals(created), "HematologyStock: encode and decode");
        Check.that(created.toForm().equals(first()), "HematologyStock: form round trip");

        HematologyStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "HematologyStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "HematologyStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "HematologyStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "HematologyStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "HematologyStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "HematologyStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "HematologyStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "HematologyStock: notes updated");
        Check.that(new HematologyStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "HematologyStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "HematologyStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "HematologyStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "HematologyStock: CSV has a header and one row");

        HematologyStockReport report = HematologyStockReport.of(service.all());
        Check.that(report.count() == 1, "HematologyStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "HematologyStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "HematologyStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "HematologyStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "HematologyStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "HematologyStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "HematologyStock: filters drop a mismatch");

        HematologyStockImporter importer = new HematologyStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "HematologyStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "HematologyStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "HematologyStock: bad row refused");
        Check.that(service.all().size() == 2, "HematologyStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "HematologyStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "HematologyStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "HematologyStock: no update after delete");
    }
}
