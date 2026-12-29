package com.medicore.modules.otolaryngology.purchaseorder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for purchase orders. */
public final class OtolaryngologyPurchaseOrderTest {
    private OtolaryngologyPurchaseOrderTest() { }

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
        OtolaryngologyPurchaseOrderService service = new OtolaryngologyPurchaseOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OtolaryngologyPurchaseOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OtolaryngologyPurchaseOrder: empty form rejected field by field");

        OtolaryngologyPurchaseOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OtolaryngologyPurchaseOrder: create then find");
        Check.that(OtolaryngologyPurchaseOrder.decode(created.encode()).equals(created), "OtolaryngologyPurchaseOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "OtolaryngologyPurchaseOrder: form round trip");

        OtolaryngologyPurchaseOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "OtolaryngologyPurchaseOrder: itemName updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "OtolaryngologyPurchaseOrder: supplier updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "OtolaryngologyPurchaseOrder: orderedOn updated");
        Check.that(changed.quantity().equals("4"),
                "OtolaryngologyPurchaseOrder: quantity updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "OtolaryngologyPurchaseOrder: unitPrice updated");
        Check.that(changed.approval().equals("Rejected"),
                "OtolaryngologyPurchaseOrder: approval updated");
        Check.that(changed.requestedBy().equals("Requested by 2"),
                "OtolaryngologyPurchaseOrder: requestedBy updated");
        Check.that(changed.justification().equals("Justification 2"),
                "OtolaryngologyPurchaseOrder: justification updated");
        Check.that(new OtolaryngologyPurchaseOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OtolaryngologyPurchaseOrder: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "OtolaryngologyPurchaseOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OtolaryngologyPurchaseOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OtolaryngologyPurchaseOrder: CSV has a header and one row");

        OtolaryngologyPurchaseOrderReport report = OtolaryngologyPurchaseOrderReport.of(service.all());
        Check.that(report.count() == 1, "OtolaryngologyPurchaseOrder: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OtolaryngologyPurchaseOrder: total of quantity");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OtolaryngologyPurchaseOrder: total of unitPrice");
        Check.that(report.approvalCounts().get("Rejected") == 1L,
                "OtolaryngologyPurchaseOrder: count by approval");
        Check.that(report.toHtml("/x").contains("Total entries"), "OtolaryngologyPurchaseOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("approval", "Rejected");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OtolaryngologyPurchaseOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OtolaryngologyPurchaseOrder: filters drop a mismatch");

        OtolaryngologyPurchaseOrderImporter importer = new OtolaryngologyPurchaseOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OtolaryngologyPurchaseOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OtolaryngologyPurchaseOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OtolaryngologyPurchaseOrder: bad row refused");
        Check.that(service.all().size() == 2, "OtolaryngologyPurchaseOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OtolaryngologyPurchaseOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "OtolaryngologyPurchaseOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OtolaryngologyPurchaseOrder: no update after delete");
    }
}
