package com.medicore.modules.palliativecare.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class PalliativeCareStockTest {
    private PalliativeCareStockTest() { }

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
        PalliativeCareStockService service = new PalliativeCareStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PalliativeCareStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PalliativeCareStock: empty form rejected field by field");

        PalliativeCareStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PalliativeCareStock: create then find");
        Check.that(PalliativeCareStock.decode(created.encode()).equals(created), "PalliativeCareStock: encode and decode");
        Check.that(created.toForm().equals(first()), "PalliativeCareStock: form round trip");

        PalliativeCareStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "PalliativeCareStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "PalliativeCareStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "PalliativeCareStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "PalliativeCareStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "PalliativeCareStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "PalliativeCareStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "PalliativeCareStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PalliativeCareStock: notes updated");
        Check.that(new PalliativeCareStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PalliativeCareStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "PalliativeCareStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PalliativeCareStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PalliativeCareStock: CSV has a header and one row");

        PalliativeCareStockReport report = PalliativeCareStockReport.of(service.all());
        Check.that(report.count() == 1, "PalliativeCareStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCareStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCareStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PalliativeCareStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "PalliativeCareStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PalliativeCareStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PalliativeCareStock: filters drop a mismatch");

        PalliativeCareStockImporter importer = new PalliativeCareStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PalliativeCareStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PalliativeCareStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PalliativeCareStock: bad row refused");
        Check.that(service.all().size() == 2, "PalliativeCareStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PalliativeCareStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "PalliativeCareStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PalliativeCareStock: no update after delete");
    }
}
