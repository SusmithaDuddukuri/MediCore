package com.medicore.modules.infectiousdisease.purchaseorder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for purchase orders. */
public final class InfectiousDiseasePurchaseOrderTest {
    private InfectiousDiseasePurchaseOrderTest() { }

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
        InfectiousDiseasePurchaseOrderService service = new InfectiousDiseasePurchaseOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "InfectiousDiseasePurchaseOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "InfectiousDiseasePurchaseOrder: empty form rejected field by field");

        InfectiousDiseasePurchaseOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "InfectiousDiseasePurchaseOrder: create then find");
        Check.that(InfectiousDiseasePurchaseOrder.decode(created.encode()).equals(created), "InfectiousDiseasePurchaseOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "InfectiousDiseasePurchaseOrder: form round trip");

        InfectiousDiseasePurchaseOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "InfectiousDiseasePurchaseOrder: itemName updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "InfectiousDiseasePurchaseOrder: supplier updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "InfectiousDiseasePurchaseOrder: orderedOn updated");
        Check.that(changed.quantity().equals("4"),
                "InfectiousDiseasePurchaseOrder: quantity updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "InfectiousDiseasePurchaseOrder: unitPrice updated");
        Check.that(changed.approval().equals("Rejected"),
                "InfectiousDiseasePurchaseOrder: approval updated");
        Check.that(changed.requestedBy().equals("Requested by 2"),
                "InfectiousDiseasePurchaseOrder: requestedBy updated");
        Check.that(changed.justification().equals("Justification 2"),
                "InfectiousDiseasePurchaseOrder: justification updated");
        Check.that(new InfectiousDiseasePurchaseOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "InfectiousDiseasePurchaseOrder: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "InfectiousDiseasePurchaseOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "InfectiousDiseasePurchaseOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "InfectiousDiseasePurchaseOrder: CSV has a header and one row");

        InfectiousDiseasePurchaseOrderReport report = InfectiousDiseasePurchaseOrderReport.of(service.all());
        Check.that(report.count() == 1, "InfectiousDiseasePurchaseOrder: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "InfectiousDiseasePurchaseOrder: total of quantity");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "InfectiousDiseasePurchaseOrder: total of unitPrice");
        Check.that(report.approvalCounts().get("Rejected") == 1L,
                "InfectiousDiseasePurchaseOrder: count by approval");
        Check.that(report.toHtml("/x").contains("Total entries"), "InfectiousDiseasePurchaseOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("approval", "Rejected");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "InfectiousDiseasePurchaseOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "InfectiousDiseasePurchaseOrder: filters drop a mismatch");

        InfectiousDiseasePurchaseOrderImporter importer = new InfectiousDiseasePurchaseOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "InfectiousDiseasePurchaseOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "InfectiousDiseasePurchaseOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "InfectiousDiseasePurchaseOrder: bad row refused");
        Check.that(service.all().size() == 2, "InfectiousDiseasePurchaseOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "InfectiousDiseasePurchaseOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "InfectiousDiseasePurchaseOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "InfectiousDiseasePurchaseOrder: no update after delete");
    }
}
