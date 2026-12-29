package com.medicore.modules.psychiatry.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class PsychiatryStockTest {
    private PsychiatryStockTest() { }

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
        PsychiatryStockService service = new PsychiatryStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PsychiatryStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PsychiatryStock: empty form rejected field by field");

        PsychiatryStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PsychiatryStock: create then find");
        Check.that(PsychiatryStock.decode(created.encode()).equals(created), "PsychiatryStock: encode and decode");
        Check.that(created.toForm().equals(first()), "PsychiatryStock: form round trip");

        PsychiatryStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "PsychiatryStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "PsychiatryStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "PsychiatryStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "PsychiatryStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "PsychiatryStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "PsychiatryStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "PsychiatryStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PsychiatryStock: notes updated");
        Check.that(new PsychiatryStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PsychiatryStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "PsychiatryStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PsychiatryStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PsychiatryStock: CSV has a header and one row");

        PsychiatryStockReport report = PsychiatryStockReport.of(service.all());
        Check.that(report.count() == 1, "PsychiatryStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PsychiatryStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PsychiatryStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PsychiatryStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "PsychiatryStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PsychiatryStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PsychiatryStock: filters drop a mismatch");

        PsychiatryStockImporter importer = new PsychiatryStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PsychiatryStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PsychiatryStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PsychiatryStock: bad row refused");
        Check.that(service.all().size() == 2, "PsychiatryStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PsychiatryStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "PsychiatryStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PsychiatryStock: no update after delete");
    }
}
