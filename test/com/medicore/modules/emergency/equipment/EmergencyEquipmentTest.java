package com.medicore.modules.emergency.equipment;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for equipment. */
public final class EmergencyEquipmentTest {
    private EmergencyEquipmentTest() { }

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
        EmergencyEquipmentService service = new EmergencyEquipmentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EmergencyEquipment: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EmergencyEquipment: empty form rejected field by field");

        EmergencyEquipment created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EmergencyEquipment: create then find");
        Check.that(EmergencyEquipment.decode(created.encode()).equals(created), "EmergencyEquipment: encode and decode");
        Check.that(created.toForm().equals(first()), "EmergencyEquipment: form round trip");

        EmergencyEquipment changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "EmergencyEquipment: itemName updated");
        Check.that(changed.serialNumber().equals("Serial number 2"),
                "EmergencyEquipment: serialNumber updated");
        Check.that(changed.purchasedOn().equals("2026-03-15"),
                "EmergencyEquipment: purchasedOn updated");
        Check.that(changed.cost().equals("102.50"),
                "EmergencyEquipment: cost updated");
        Check.that(changed.condition().equals("Needs repair"),
                "EmergencyEquipment: condition updated");
        Check.that(changed.location().equals("Location 2"),
                "EmergencyEquipment: location updated");
        Check.that(changed.warrantyMonths().equals("4"),
                "EmergencyEquipment: warrantyMonths updated");
        Check.that(changed.notes().equals("Notes 2"),
                "EmergencyEquipment: notes updated");
        Check.that(new EmergencyEquipmentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EmergencyEquipment: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "EmergencyEquipment: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EmergencyEquipment: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EmergencyEquipment: CSV has a header and one row");

        EmergencyEquipmentReport report = EmergencyEquipmentReport.of(service.all());
        Check.that(report.count() == 1, "EmergencyEquipment: report counts rows");
        Check.that(report.costTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "EmergencyEquipment: total of cost");
        Check.that(report.conditionCounts().get("Needs repair") == 1L,
                "EmergencyEquipment: count by condition");
        Check.that(report.warrantyMonthsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyEquipment: total of warrantyMonths");
        Check.that(report.toHtml("/x").contains("Total entries"), "EmergencyEquipment: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("condition", "Needs repair");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EmergencyEquipment: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EmergencyEquipment: filters drop a mismatch");

        EmergencyEquipmentImporter importer = new EmergencyEquipmentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EmergencyEquipment: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EmergencyEquipment: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EmergencyEquipment: bad row refused");
        Check.that(service.all().size() == 2, "EmergencyEquipment: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EmergencyEquipment: delete");
        Check.that(service.find(created.id()).isEmpty(), "EmergencyEquipment: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EmergencyEquipment: no update after delete");
    }
}
