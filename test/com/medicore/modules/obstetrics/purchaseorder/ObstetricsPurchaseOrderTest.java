package com.medicore.modules.obstetrics.purchaseorder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for purchase orders. */
public final class ObstetricsPurchaseOrderTest {
    private ObstetricsPurchaseOrderTest() { }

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
        ObstetricsPurchaseOrderService service = new ObstetricsPurchaseOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ObstetricsPurchaseOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ObstetricsPurchaseOrder: empty form rejected field by field");

        ObstetricsPurchaseOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ObstetricsPurchaseOrder: create then find");
        Check.that(ObstetricsPurchaseOrder.decode(created.encode()).equals(created), "ObstetricsPurchaseOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "ObstetricsPurchaseOrder: form round trip");

        ObstetricsPurchaseOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "ObstetricsPurchaseOrder: itemName updated");
        Check.that(changed.supplier().equals("Supplier 2"),
                "ObstetricsPurchaseOrder: supplier updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "ObstetricsPurchaseOrder: orderedOn updated");
        Check.that(changed.quantity().equals("4"),
                "ObstetricsPurchaseOrder: quantity updated");
        Check.that(changed.unitPrice().equals("102.50"),
                "ObstetricsPurchaseOrder: unitPrice updated");
        Check.that(changed.approval().equals("Rejected"),
                "ObstetricsPurchaseOrder: approval updated");
        Check.that(changed.requestedBy().equals("Requested by 2"),
                "ObstetricsPurchaseOrder: requestedBy updated");
        Check.that(changed.justification().equals("Justification 2"),
                "ObstetricsPurchaseOrder: justification updated");
        Check.that(new ObstetricsPurchaseOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ObstetricsPurchaseOrder: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "ObstetricsPurchaseOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ObstetricsPurchaseOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ObstetricsPurchaseOrder: CSV has a header and one row");

        ObstetricsPurchaseOrderReport report = ObstetricsPurchaseOrderReport.of(service.all());
        Check.that(report.count() == 1, "ObstetricsPurchaseOrder: report counts rows");
        Check.that(report.quantityTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ObstetricsPurchaseOrder: total of quantity");
        Check.that(report.unitPriceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "ObstetricsPurchaseOrder: total of unitPrice");
        Check.that(report.approvalCounts().get("Rejected") == 1L,
                "ObstetricsPurchaseOrder: count by approval");
        Check.that(report.toHtml("/x").contains("Total entries"), "ObstetricsPurchaseOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("approval", "Rejected");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ObstetricsPurchaseOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ObstetricsPurchaseOrder: filters drop a mismatch");

        ObstetricsPurchaseOrderImporter importer = new ObstetricsPurchaseOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ObstetricsPurchaseOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ObstetricsPurchaseOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ObstetricsPurchaseOrder: bad row refused");
        Check.that(service.all().size() == 2, "ObstetricsPurchaseOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ObstetricsPurchaseOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "ObstetricsPurchaseOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ObstetricsPurchaseOrder: no update after delete");
    }
}
