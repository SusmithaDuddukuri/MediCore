package com.medicore.modules.dentistry.stock;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for inventory. */
public final class DentistryStockTest {
    private DentistryStockTest() { }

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
        DentistryStockService service = new DentistryStockService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "DentistryStock: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "DentistryStock: empty form rejected field by field");

        DentistryStock created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "DentistryStock: create then find");
        Check.that(DentistryStock.decode(created.encode()).equals(created), "DentistryStock: encode and decode");
        Check.that(created.toForm().equals(first()), "DentistryStock: form round trip");

        DentistryStock changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "DentistryStock: itemName updated");
        Check.that(changed.batch().equals("Batch 2"),
                "DentistryStock: batch updated");
        Check.that(changed.quantity().equals("4"),
                "DentistryStock: quantity updated");
        Check.that(changed.reorderLevel().equals("4"),
                "DentistryStock: reorderLevel updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "DentistryStock: unitPrice updated");
        Check.that(changed.expiresOn().equals("2026-03-15"),
                "DentistryStock: expiresOn updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "DentistryStock: supplier updated");
        Check.that(changed.notes().equals("Notes 2"),
                "DentistryStock: notes updated");
        Check.that(new DentistryStockService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "DentistryStock: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "DentistryStock: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "DentistryStock: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "DentistryStock: CSV has a header and one row");

        DentistryStockReport report = DentistryStockReport.of(service.all());
        Check.that(report.count() == 1, "DentistryStock: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "DentistryStock: total of quantity");
        Check.that(report.reorderLevelTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "DentistryStock: total of reorderLevel");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "DentistryStock: total of unitPrice");
        Check.that(report.toHtml("/x").contains("Total entries"), "DentistryStock: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "DentistryStock: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "DentistryStock: filters drop a mismatch");

        DentistryStockImporter importer = new DentistryStockImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "DentistryStock: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "DentistryStock: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "DentistryStock: bad row refused");
        Check.that(service.all().size() == 2, "DentistryStock: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "DentistryStock: delete");
        Check.that(service.find(created.id()).isEmpty(), "DentistryStock: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "DentistryStock: no update after delete");
    }
}
