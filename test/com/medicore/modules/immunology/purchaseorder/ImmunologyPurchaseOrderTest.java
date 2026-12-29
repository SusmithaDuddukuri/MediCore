package com.medicore.modules.immunology.purchaseorder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for purchase orders. */
public final class ImmunologyPurchaseOrderTest {
    private ImmunologyPurchaseOrderTest() { }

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
        ImmunologyPurchaseOrderService service = new ImmunologyPurchaseOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ImmunologyPurchaseOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ImmunologyPurchaseOrder: empty form rejected field by field");

        ImmunologyPurchaseOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ImmunologyPurchaseOrder: create then find");
        Check.that(ImmunologyPurchaseOrder.decode(created.encode()).equals(created), "ImmunologyPurchaseOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "ImmunologyPurchaseOrder: form round trip");

        ImmunologyPurchaseOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "ImmunologyPurchaseOrder: itemName updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "ImmunologyPurchaseOrder: supplier updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "ImmunologyPurchaseOrder: orderedOn updated");
        Check.that(changed.quantity().equals("4"),
                "ImmunologyPurchaseOrder: quantity updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "ImmunologyPurchaseOrder: unitPrice updated");
        Check.that(changed.approval().equals("Rejected"),
                "ImmunologyPurchaseOrder: approval updated");
        Check.that(changed.requestedBy().equals("Requested by 2"),
                "ImmunologyPurchaseOrder: requestedBy updated");
        Check.that(changed.justification().equals("Justification 2"),
                "ImmunologyPurchaseOrder: justification updated");
        Check.that(new ImmunologyPurchaseOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ImmunologyPurchaseOrder: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "ImmunologyPurchaseOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ImmunologyPurchaseOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ImmunologyPurchaseOrder: CSV has a header and one row");

        ImmunologyPurchaseOrderReport report = ImmunologyPurchaseOrderReport.of(service.all());
        Check.that(report.count() == 1, "ImmunologyPurchaseOrder: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ImmunologyPurchaseOrder: total of quantity");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "ImmunologyPurchaseOrder: total of unitPrice");
        Check.that(report.approvalCounts().get("Rejected") == 1L,
                "ImmunologyPurchaseOrder: count by approval");
        Check.that(report.toHtml("/x").contains("Total entries"), "ImmunologyPurchaseOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("approval", "Rejected");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ImmunologyPurchaseOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ImmunologyPurchaseOrder: filters drop a mismatch");

        ImmunologyPurchaseOrderImporter importer = new ImmunologyPurchaseOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ImmunologyPurchaseOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ImmunologyPurchaseOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ImmunologyPurchaseOrder: bad row refused");
        Check.that(service.all().size() == 2, "ImmunologyPurchaseOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ImmunologyPurchaseOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "ImmunologyPurchaseOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ImmunologyPurchaseOrder: no update after delete");
    }
}
