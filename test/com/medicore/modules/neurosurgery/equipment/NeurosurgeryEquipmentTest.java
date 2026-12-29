package com.medicore.modules.neurosurgery.equipment;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for equipment. */
public final class NeurosurgeryEquipmentTest {
    private NeurosurgeryEquipmentTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", "Item name 1");
        form.put("serialNumber", "Serial number 1");
        form.put("purchasedOn", "2026-02-15");
        form.put("cost", "101.50");
        form.put("condition", "Fair");
        form.put("location", "Location 1");
        form.put("warrantyMonths", "3");
        form.put("notes", "Notes 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", "Item name 2");
        form.put("serialNumber", "Serial number 2");
        form.put("purchasedOn", "2026-03-15");
        form.put("cost", "102.50");
        form.put("condition", "Needs repair");
        form.put("location", "Location 2");
        form.put("warrantyMonths", "4");
        form.put("notes", "Notes 2");
        return form;
    }

    public static void run(Path dataDir) {
        NeurosurgeryEquipmentService service = new NeurosurgeryEquipmentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeurosurgeryEquipment: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeurosurgeryEquipment: empty form rejected field by field");

        NeurosurgeryEquipment created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeurosurgeryEquipment: create then find");
        Check.that(NeurosurgeryEquipment.decode(created.encode()).equals(created), "NeurosurgeryEquipment: encode and decode");
        Check.that(created.toForm().equals(first()), "NeurosurgeryEquipment: form round trip");

        NeurosurgeryEquipment changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "NeurosurgeryEquipment: itemName updated");
        Check.that(changed.serialNumber().equals("Serial number 2"),
                "NeurosurgeryEquipment: serialNumber updated");
        Check.that(changed.purchasedOn().equals("2026-03-15"),
                "NeurosurgeryEquipment: purchasedOn updated");
        Check.that(changed.cost().equals("102.50"),
                "NeurosurgeryEquipment: cost updated");
        Check.that(changed.condition().equals("Needs repair"),
                "NeurosurgeryEquipment: condition updated");
        Check.that(changed.location().equals("Location 2"),
                "NeurosurgeryEquipment: location updated");
        Check.that(changed.warrantyMonths().equals("4"),
                "NeurosurgeryEquipment: warrantyMonths updated");
        Check.that(changed.notes().equals("Notes 2"),
                "NeurosurgeryEquipment: notes updated");
        Check.that(new NeurosurgeryEquipmentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeurosurgeryEquipment: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "NeurosurgeryEquipment: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeurosurgeryEquipment: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeurosurgeryEquipment: CSV has a header and one row");

        NeurosurgeryEquipmentReport report = NeurosurgeryEquipmentReport.of(service.all());
        Check.that(report.count() == 1, "NeurosurgeryEquipment: report counts rows");
        Check.that(report.costTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "NeurosurgeryEquipment: total of cost");
        Check.that(report.conditionCounts().get("Needs repair") == 1L,
                "NeurosurgeryEquipment: count by condition");
        Check.that(report.warrantyMonthsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurosurgeryEquipment: total of warrantyMonths");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeurosurgeryEquipment: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("condition", "Needs repair");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeurosurgeryEquipment: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeurosurgeryEquipment: filters drop a mismatch");

        NeurosurgeryEquipmentImporter importer = new NeurosurgeryEquipmentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeurosurgeryEquipment: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeurosurgeryEquipment: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeurosurgeryEquipment: bad row refused");
        Check.that(service.all().size() == 2, "NeurosurgeryEquipment: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeurosurgeryEquipment: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeurosurgeryEquipment: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeurosurgeryEquipment: no update after delete");
    }
}
