package com.medicore.modules.geriatrics.purchaseorder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for purchase orders. */
public final class GeriatricsPurchaseOrderTest {
    private GeriatricsPurchaseOrderTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", "Item name 1");
        form.put("supplier", "Supplier 1");
        form.put("orderedOn", "2026-02-15");
        form.put("quantity", "3");
        form.put("unitPrice", "101.50");
        form.put("approval", "Approved");
        form.put("requestedBy", "Requested by 1");
        form.put("justification", "Justification 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", "Item name 2");
        form.put("supplier", "Supplier 2");
        form.put("orderedOn", "2026-03-15");
        form.put("quantity", "4");
        form.put("unitPrice", "102.50");
        form.put("approval", "Rejected");
        form.put("requestedBy", "Requested by 2");
        form.put("justification", "Justification 2");
        return form;
    }

    public static void run(Path dataDir) {
        GeriatricsPurchaseOrderService service = new GeriatricsPurchaseOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GeriatricsPurchaseOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GeriatricsPurchaseOrder: empty form rejected field by field");

        GeriatricsPurchaseOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GeriatricsPurchaseOrder: create then find");
        Check.that(GeriatricsPurchaseOrder.decode(created.encode()).equals(created), "GeriatricsPurchaseOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "GeriatricsPurchaseOrder: form round trip");

        GeriatricsPurchaseOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "GeriatricsPurchaseOrder: itemName updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "GeriatricsPurchaseOrder: supplier updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "GeriatricsPurchaseOrder: orderedOn updated");
        Check.that(changed.quantity().equals("4"),
                "GeriatricsPurchaseOrder: quantity updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "GeriatricsPurchaseOrder: unitPrice updated");
        Check.that(changed.approval().equals("Rejected"),
                "GeriatricsPurchaseOrder: approval updated");
        Check.that(changed.requestedBy().equals("Requested by 2"),
                "GeriatricsPurchaseOrder: requestedBy updated");
        Check.that(changed.justification().equals("Justification 2"),
                "GeriatricsPurchaseOrder: justification updated");
        Check.that(new GeriatricsPurchaseOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GeriatricsPurchaseOrder: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "GeriatricsPurchaseOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GeriatricsPurchaseOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GeriatricsPurchaseOrder: CSV has a header and one row");

        GeriatricsPurchaseOrderReport report = GeriatricsPurchaseOrderReport.of(service.all());
        Check.that(report.count() == 1, "GeriatricsPurchaseOrder: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeriatricsPurchaseOrder: total of quantity");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GeriatricsPurchaseOrder: total of unitPrice");
        Check.that(report.approvalCounts().get("Rejected") == 1L,
                "GeriatricsPurchaseOrder: count by approval");
        Check.that(report.toHtml("/x").contains("Total entries"), "GeriatricsPurchaseOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("approval", "Rejected");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GeriatricsPurchaseOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GeriatricsPurchaseOrder: filters drop a mismatch");

        GeriatricsPurchaseOrderImporter importer = new GeriatricsPurchaseOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GeriatricsPurchaseOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GeriatricsPurchaseOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GeriatricsPurchaseOrder: bad row refused");
        Check.that(service.all().size() == 2, "GeriatricsPurchaseOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GeriatricsPurchaseOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "GeriatricsPurchaseOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GeriatricsPurchaseOrder: no update after delete");
    }
}
