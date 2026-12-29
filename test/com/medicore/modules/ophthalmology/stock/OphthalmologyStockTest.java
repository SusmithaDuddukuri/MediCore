package com.medicore.modules.ophthalmology.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class OphthalmologyStockTest {
    private OphthalmologyStockTest() { }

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
        OphthalmologyStockService service = new OphthalmologyStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OphthalmologyStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OphthalmologyStock: empty form rejected field by field");

        OphthalmologyStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OphthalmologyStock: create then find");
        Check.that(OphthalmologyStock.decode(created.encode()).equals(created), "OphthalmologyStock: encode and decode");
        Check.that(created.toForm().equals(first()), "OphthalmologyStock: form round trip");

        OphthalmologyStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "OphthalmologyStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "OphthalmologyStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "OphthalmologyStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "OphthalmologyStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "OphthalmologyStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "OphthalmologyStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "OphthalmologyStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "OphthalmologyStock: notes updated");
        Check.that(new OphthalmologyStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OphthalmologyStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "OphthalmologyStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OphthalmologyStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OphthalmologyStock: CSV has a header and one row");

        OphthalmologyStockReport report = OphthalmologyStockReport.of(service.all());
        Check.that(report.count() == 1, "OphthalmologyStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OphthalmologyStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OphthalmologyStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OphthalmologyStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "OphthalmologyStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OphthalmologyStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OphthalmologyStock: filters drop a mismatch");

        OphthalmologyStockImporter importer = new OphthalmologyStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OphthalmologyStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OphthalmologyStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OphthalmologyStock: bad row refused");
        Check.that(service.all().size() == 2, "OphthalmologyStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OphthalmologyStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "OphthalmologyStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OphthalmologyStock: no update after delete");
    }
}
