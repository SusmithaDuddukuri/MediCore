package com.medicore.modules.intensivecare.purchaseorder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for purchase orders. */
public final class IntensiveCarePurchaseOrderTest {
    private IntensiveCarePurchaseOrderTest() { }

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
        IntensiveCarePurchaseOrderService service = new IntensiveCarePurchaseOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "IntensiveCarePurchaseOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "IntensiveCarePurchaseOrder: empty form rejected field by field");

        IntensiveCarePurchaseOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "IntensiveCarePurchaseOrder: create then find");
        Check.that(IntensiveCarePurchaseOrder.decode(created.encode()).equals(created), "IntensiveCarePurchaseOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "IntensiveCarePurchaseOrder: form round trip");

        IntensiveCarePurchaseOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "IntensiveCarePurchaseOrder: itemName updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "IntensiveCarePurchaseOrder: supplier updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "IntensiveCarePurchaseOrder: orderedOn updated");
        Check.that(changed.quantity().equals("4"),
                "IntensiveCarePurchaseOrder: quantity updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "IntensiveCarePurchaseOrder: unitPrice updated");
        Check.that(changed.approval().equals("Rejected"),
                "IntensiveCarePurchaseOrder: approval updated");
        Check.that(changed.requestedBy().equals("Requested by 2"),
                "IntensiveCarePurchaseOrder: requestedBy updated");
        Check.that(changed.justification().equals("Justification 2"),
                "IntensiveCarePurchaseOrder: justification updated");
        Check.that(new IntensiveCarePurchaseOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "IntensiveCarePurchaseOrder: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "IntensiveCarePurchaseOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "IntensiveCarePurchaseOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "IntensiveCarePurchaseOrder: CSV has a header and one row");

        IntensiveCarePurchaseOrderReport report = IntensiveCarePurchaseOrderReport.of(service.all());
        Check.that(report.count() == 1, "IntensiveCarePurchaseOrder: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "IntensiveCarePurchaseOrder: total of quantity");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "IntensiveCarePurchaseOrder: total of unitPrice");
        Check.that(report.approvalCounts().get("Rejected") == 1L,
                "IntensiveCarePurchaseOrder: count by approval");
        Check.that(report.toHtml("/x").contains("Total entries"), "IntensiveCarePurchaseOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("approval", "Rejected");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "IntensiveCarePurchaseOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "IntensiveCarePurchaseOrder: filters drop a mismatch");

        IntensiveCarePurchaseOrderImporter importer = new IntensiveCarePurchaseOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "IntensiveCarePurchaseOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "IntensiveCarePurchaseOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "IntensiveCarePurchaseOrder: bad row refused");
        Check.that(service.all().size() == 2, "IntensiveCarePurchaseOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "IntensiveCarePurchaseOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "IntensiveCarePurchaseOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "IntensiveCarePurchaseOrder: no update after delete");
    }
}
