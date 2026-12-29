package com.medicore.modules.urology.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class UrologyStockTest {
    private UrologyStockTest() { }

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
        UrologyStockService service = new UrologyStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "UrologyStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "UrologyStock: empty form rejected field by field");

        UrologyStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "UrologyStock: create then find");
        Check.that(UrologyStock.decode(created.encode()).equals(created), "UrologyStock: encode and decode");
        Check.that(created.toForm().equals(first()), "UrologyStock: form round trip");

        UrologyStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "UrologyStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "UrologyStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "UrologyStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "UrologyStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "UrologyStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "UrologyStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "UrologyStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "UrologyStock: notes updated");
        Check.that(new UrologyStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "UrologyStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "UrologyStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "UrologyStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "UrologyStock: CSV has a header and one row");

        UrologyStockReport report = UrologyStockReport.of(service.all());
        Check.that(report.count() == 1, "UrologyStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "UrologyStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "UrologyStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "UrologyStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "UrologyStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "UrologyStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "UrologyStock: filters drop a mismatch");

        UrologyStockImporter importer = new UrologyStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "UrologyStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "UrologyStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "UrologyStock: bad row refused");
        Check.that(service.all().size() == 2, "UrologyStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "UrologyStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "UrologyStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "UrologyStock: no update after delete");
    }
}
