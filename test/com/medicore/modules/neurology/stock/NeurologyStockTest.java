package com.medicore.modules.neurology.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class NeurologyStockTest {
    private NeurologyStockTest() { }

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
        NeurologyStockService service = new NeurologyStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeurologyStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeurologyStock: empty form rejected field by field");

        NeurologyStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeurologyStock: create then find");
        Check.that(NeurologyStock.decode(created.encode()).equals(created), "NeurologyStock: encode and decode");
        Check.that(created.toForm().equals(first()), "NeurologyStock: form round trip");

        NeurologyStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "NeurologyStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "NeurologyStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "NeurologyStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "NeurologyStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "NeurologyStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "NeurologyStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "NeurologyStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "NeurologyStock: notes updated");
        Check.that(new NeurologyStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeurologyStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "NeurologyStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeurologyStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeurologyStock: CSV has a header and one row");

        NeurologyStockReport report = NeurologyStockReport.of(service.all());
        Check.that(report.count() == 1, "NeurologyStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurologyStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurologyStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "NeurologyStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeurologyStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeurologyStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeurologyStock: filters drop a mismatch");

        NeurologyStockImporter importer = new NeurologyStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeurologyStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeurologyStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeurologyStock: bad row refused");
        Check.that(service.all().size() == 2, "NeurologyStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeurologyStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeurologyStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeurologyStock: no update after delete");
    }
}
