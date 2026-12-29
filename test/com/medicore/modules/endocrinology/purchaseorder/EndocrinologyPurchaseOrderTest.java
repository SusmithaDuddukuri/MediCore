package com.medicore.modules.endocrinology.purchaseorder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for purchase orders. */
public final class EndocrinologyPurchaseOrderTest {
    private EndocrinologyPurchaseOrderTest() { }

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
        EndocrinologyPurchaseOrderService service = new EndocrinologyPurchaseOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EndocrinologyPurchaseOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EndocrinologyPurchaseOrder: empty form rejected field by field");

        EndocrinologyPurchaseOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EndocrinologyPurchaseOrder: create then find");
        Check.that(EndocrinologyPurchaseOrder.decode(created.encode()).equals(created), "EndocrinologyPurchaseOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "EndocrinologyPurchaseOrder: form round trip");

        EndocrinologyPurchaseOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "EndocrinologyPurchaseOrder: itemName updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "EndocrinologyPurchaseOrder: supplier updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "EndocrinologyPurchaseOrder: orderedOn updated");
        Check.that(changed.quantity().equals("4"),
                "EndocrinologyPurchaseOrder: quantity updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "EndocrinologyPurchaseOrder: unitPrice updated");
        Check.that(changed.approval().equals("Rejected"),
                "EndocrinologyPurchaseOrder: approval updated");
        Check.that(changed.requestedBy().equals("Requested by 2"),
                "EndocrinologyPurchaseOrder: requestedBy updated");
        Check.that(changed.justification().equals("Justification 2"),
                "EndocrinologyPurchaseOrder: justification updated");
        Check.that(new EndocrinologyPurchaseOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EndocrinologyPurchaseOrder: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "EndocrinologyPurchaseOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EndocrinologyPurchaseOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EndocrinologyPurchaseOrder: CSV has a header and one row");

        EndocrinologyPurchaseOrderReport report = EndocrinologyPurchaseOrderReport.of(service.all());
        Check.that(report.count() == 1, "EndocrinologyPurchaseOrder: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EndocrinologyPurchaseOrder: total of quantity");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "EndocrinologyPurchaseOrder: total of unitPrice");
        Check.that(report.approvalCounts().get("Rejected") == 1L,
                "EndocrinologyPurchaseOrder: count by approval");
        Check.that(report.toHtml("/x").contains("Total entries"), "EndocrinologyPurchaseOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("approval", "Rejected");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EndocrinologyPurchaseOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EndocrinologyPurchaseOrder: filters drop a mismatch");

        EndocrinologyPurchaseOrderImporter importer = new EndocrinologyPurchaseOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EndocrinologyPurchaseOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EndocrinologyPurchaseOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EndocrinologyPurchaseOrder: bad row refused");
        Check.that(service.all().size() == 2, "EndocrinologyPurchaseOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EndocrinologyPurchaseOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "EndocrinologyPurchaseOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EndocrinologyPurchaseOrder: no update after delete");
    }
}
