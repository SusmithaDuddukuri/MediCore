package com.medicore.modules.intensivecare.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class IntensiveCareStockTest {
    private IntensiveCareStockTest() { }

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
        IntensiveCareStockService service = new IntensiveCareStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "IntensiveCareStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "IntensiveCareStock: empty form rejected field by field");

        IntensiveCareStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "IntensiveCareStock: create then find");
        Check.that(IntensiveCareStock.decode(created.encode()).equals(created), "IntensiveCareStock: encode and decode");
        Check.that(created.toForm().equals(first()), "IntensiveCareStock: form round trip");

        IntensiveCareStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "IntensiveCareStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "IntensiveCareStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "IntensiveCareStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "IntensiveCareStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "IntensiveCareStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "IntensiveCareStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "IntensiveCareStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "IntensiveCareStock: notes updated");
        Check.that(new IntensiveCareStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "IntensiveCareStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "IntensiveCareStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "IntensiveCareStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "IntensiveCareStock: CSV has a header and one row");

        IntensiveCareStockReport report = IntensiveCareStockReport.of(service.all());
        Check.that(report.count() == 1, "IntensiveCareStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "IntensiveCareStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "IntensiveCareStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "IntensiveCareStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "IntensiveCareStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "IntensiveCareStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "IntensiveCareStock: filters drop a mismatch");

        IntensiveCareStockImporter importer = new IntensiveCareStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "IntensiveCareStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "IntensiveCareStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "IntensiveCareStock: bad row refused");
        Check.that(service.all().size() == 2, "IntensiveCareStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "IntensiveCareStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "IntensiveCareStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "IntensiveCareStock: no update after delete");
    }
}
