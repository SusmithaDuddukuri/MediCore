package com.medicore.modules.plasticsurgery.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class PlasticSurgeryStockTest {
    private PlasticSurgeryStockTest() { }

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
        PlasticSurgeryStockService service = new PlasticSurgeryStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PlasticSurgeryStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PlasticSurgeryStock: empty form rejected field by field");

        PlasticSurgeryStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PlasticSurgeryStock: create then find");
        Check.that(PlasticSurgeryStock.decode(created.encode()).equals(created), "PlasticSurgeryStock: encode and decode");
        Check.that(created.toForm().equals(first()), "PlasticSurgeryStock: form round trip");

        PlasticSurgeryStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "PlasticSurgeryStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "PlasticSurgeryStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "PlasticSurgeryStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "PlasticSurgeryStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "PlasticSurgeryStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "PlasticSurgeryStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "PlasticSurgeryStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PlasticSurgeryStock: notes updated");
        Check.that(new PlasticSurgeryStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PlasticSurgeryStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "PlasticSurgeryStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PlasticSurgeryStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PlasticSurgeryStock: CSV has a header and one row");

        PlasticSurgeryStockReport report = PlasticSurgeryStockReport.of(service.all());
        Check.that(report.count() == 1, "PlasticSurgeryStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PlasticSurgeryStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PlasticSurgeryStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PlasticSurgeryStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "PlasticSurgeryStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PlasticSurgeryStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PlasticSurgeryStock: filters drop a mismatch");

        PlasticSurgeryStockImporter importer = new PlasticSurgeryStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PlasticSurgeryStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PlasticSurgeryStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PlasticSurgeryStock: bad row refused");
        Check.that(service.all().size() == 2, "PlasticSurgeryStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PlasticSurgeryStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "PlasticSurgeryStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PlasticSurgeryStock: no update after delete");
    }
}
