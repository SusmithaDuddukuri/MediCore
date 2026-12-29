package com.medicore.modules.cardiology.purchaseorder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for purchase orders. */
public final class CardiologyPurchaseOrderTest {
    private CardiologyPurchaseOrderTest() { }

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
        CardiologyPurchaseOrderService service = new CardiologyPurchaseOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "CardiologyPurchaseOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "CardiologyPurchaseOrder: empty form rejected field by field");

        CardiologyPurchaseOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "CardiologyPurchaseOrder: create then find");
        Check.that(CardiologyPurchaseOrder.decode(created.encode()).equals(created), "CardiologyPurchaseOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "CardiologyPurchaseOrder: form round trip");

        CardiologyPurchaseOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "CardiologyPurchaseOrder: itemName updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "CardiologyPurchaseOrder: supplier updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "CardiologyPurchaseOrder: orderedOn updated");
        Check.that(changed.quantity().equals("4"),
                "CardiologyPurchaseOrder: quantity updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "CardiologyPurchaseOrder: unitPrice updated");
        Check.that(changed.approval().equals("Rejected"),
                "CardiologyPurchaseOrder: approval updated");
        Check.that(changed.requestedBy().equals("Requested by 2"),
                "CardiologyPurchaseOrder: requestedBy updated");
        Check.that(changed.justification().equals("Justification 2"),
                "CardiologyPurchaseOrder: justification updated");
        Check.that(new CardiologyPurchaseOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "CardiologyPurchaseOrder: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "CardiologyPurchaseOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "CardiologyPurchaseOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "CardiologyPurchaseOrder: CSV has a header and one row");

        CardiologyPurchaseOrderReport report = CardiologyPurchaseOrderReport.of(service.all());
        Check.that(report.count() == 1, "CardiologyPurchaseOrder: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "CardiologyPurchaseOrder: total of quantity");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "CardiologyPurchaseOrder: total of unitPrice");
        Check.that(report.approvalCounts().get("Rejected") == 1L,
                "CardiologyPurchaseOrder: count by approval");
        Check.that(report.toHtml("/x").contains("Total entries"), "CardiologyPurchaseOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("approval", "Rejected");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "CardiologyPurchaseOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "CardiologyPurchaseOrder: filters drop a mismatch");

        CardiologyPurchaseOrderImporter importer = new CardiologyPurchaseOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "CardiologyPurchaseOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "CardiologyPurchaseOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "CardiologyPurchaseOrder: bad row refused");
        Check.that(service.all().size() == 2, "CardiologyPurchaseOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "CardiologyPurchaseOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "CardiologyPurchaseOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "CardiologyPurchaseOrder: no update after delete");
    }
}
