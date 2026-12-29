package com.medicore.modules.anesthesiology.equipment;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for equipment. */
public final class AnesthesiologyEquipmentTest {
    private AnesthesiologyEquipmentTest() { }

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
        AnesthesiologyEquipmentService service = new AnesthesiologyEquipmentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "AnesthesiologyEquipment: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "AnesthesiologyEquipment: empty form rejected field by field");

        AnesthesiologyEquipment created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "AnesthesiologyEquipment: create then find");
        Check.that(AnesthesiologyEquipment.decode(created.encode()).equals(created), "AnesthesiologyEquipment: encode and decode");
        Check.that(created.toForm().equals(first()), "AnesthesiologyEquipment: form round trip");

        AnesthesiologyEquipment changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "AnesthesiologyEquipment: itemName updated");
        Check.that(changed.serialNumber().equals("Serial number 2"),
                "AnesthesiologyEquipment: serialNumber updated");
        Check.that(changed.purchasedOn().equals("2026-03-15"),
                "AnesthesiologyEquipment: purchasedOn updated");
        Check.that(changed.cost().equals("102.50"),
                "AnesthesiologyEquipment: cost updated");
        Check.that(changed.condition().equals("Needs repair"),
                "AnesthesiologyEquipment: condition updated");
        Check.that(changed.location().equals("Location 2"),
                "AnesthesiologyEquipment: location updated");
        Check.that(changed.warrantyMonths().equals("4"),
                "AnesthesiologyEquipment: warrantyMonths updated");
        Check.that(changed.notes().equals("Notes 2"),
                "AnesthesiologyEquipment: notes updated");
        Check.that(new AnesthesiologyEquipmentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "AnesthesiologyEquipment: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "AnesthesiologyEquipment: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "AnesthesiologyEquipment: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "AnesthesiologyEquipment: CSV has a header and one row");

        AnesthesiologyEquipmentReport report = AnesthesiologyEquipmentReport.of(service.all());
        Check.that(report.count() == 1, "AnesthesiologyEquipment: report counts rows");
        Check.that(report.costTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "AnesthesiologyEquipment: total of cost");
        Check.that(report.conditionCounts().get("Needs repair") == 1L,
                "AnesthesiologyEquipment: count by condition");
        Check.that(report.warrantyMonthsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "AnesthesiologyEquipment: total of warrantyMonths");
        Check.that(report.toHtml("/x").contains("Total entries"), "AnesthesiologyEquipment: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("condition", "Needs repair");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "AnesthesiologyEquipment: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "AnesthesiologyEquipment: filters drop a mismatch");

        AnesthesiologyEquipmentImporter importer = new AnesthesiologyEquipmentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "AnesthesiologyEquipment: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "AnesthesiologyEquipment: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "AnesthesiologyEquipment: bad row refused");
        Check.that(service.all().size() == 2, "AnesthesiologyEquipment: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "AnesthesiologyEquipment: delete");
        Check.that(service.find(created.id()).isEmpty(), "AnesthesiologyEquipment: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "AnesthesiologyEquipment: no update after delete");
    }
}
