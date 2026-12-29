package com.medicore.modules.oncology.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class OncologyStockTest {
    private OncologyStockTest() { }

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
        OncologyStockService service = new OncologyStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OncologyStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OncologyStock: empty form rejected field by field");

        OncologyStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OncologyStock: create then find");
        Check.that(OncologyStock.decode(created.encode()).equals(created), "OncologyStock: encode and decode");
        Check.that(created.toForm().equals(first()), "OncologyStock: form round trip");

        OncologyStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "OncologyStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "OncologyStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "OncologyStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "OncologyStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "OncologyStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "OncologyStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "OncologyStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "OncologyStock: notes updated");
        Check.that(new OncologyStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OncologyStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "OncologyStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OncologyStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OncologyStock: CSV has a header and one row");

        OncologyStockReport report = OncologyStockReport.of(service.all());
        Check.that(report.count() == 1, "OncologyStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OncologyStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OncologyStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OncologyStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "OncologyStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OncologyStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OncologyStock: filters drop a mismatch");

        OncologyStockImporter importer = new OncologyStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OncologyStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OncologyStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OncologyStock: bad row refused");
        Check.that(service.all().size() == 2, "OncologyStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OncologyStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "OncologyStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OncologyStock: no update after delete");
    }
}
