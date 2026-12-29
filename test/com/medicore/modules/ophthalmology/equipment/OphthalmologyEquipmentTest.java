package com.medicore.modules.ophthalmology.equipment;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for equipment. */
public final class OphthalmologyEquipmentTest {
    private OphthalmologyEquipmentTest() { }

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
        OphthalmologyEquipmentService service = new OphthalmologyEquipmentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OphthalmologyEquipment: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OphthalmologyEquipment: empty form rejected field by field");

        OphthalmologyEquipment created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OphthalmologyEquipment: create then find");
        Check.that(OphthalmologyEquipment.decode(created.encode()).equals(created), "OphthalmologyEquipment: encode and decode");
        Check.that(created.toForm().equals(first()), "OphthalmologyEquipment: form round trip");

        OphthalmologyEquipment changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "OphthalmologyEquipment: itemName updated");
        Check.that(changed.serialNumber().equals("Serial number 2"),
                "OphthalmologyEquipment: serialNumber updated");
        Check.that(changed.purchasedOn().equals("2026-03-15"),
                "OphthalmologyEquipment: purchasedOn updated");
        Check.that(changed.cost().equals("102.50"),
                "OphthalmologyEquipment: cost updated");
        Check.that(changed.condition().equals("Needs repair"),
                "OphthalmologyEquipment: condition updated");
        Check.that(changed.location().equals("Location 2"),
                "OphthalmologyEquipment: location updated");
        Check.that(changed.warrantyMonths().equals("4"),
                "OphthalmologyEquipment: warrantyMonths updated");
        Check.that(changed.notes().equals("Notes 2"),
                "OphthalmologyEquipment: notes updated");
        Check.that(new OphthalmologyEquipmentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OphthalmologyEquipment: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "OphthalmologyEquipment: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OphthalmologyEquipment: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OphthalmologyEquipment: CSV has a header and one row");

        OphthalmologyEquipmentReport report = OphthalmologyEquipmentReport.of(service.all());
        Check.that(report.count() == 1, "OphthalmologyEquipment: report counts rows");
        Check.that(report.costTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OphthalmologyEquipment: total of cost");
        Check.that(report.conditionCounts().get("Needs repair") == 1L,
                "OphthalmologyEquipment: count by condition");
        Check.that(report.warrantyMonthsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OphthalmologyEquipment: total of warrantyMonths");
        Check.that(report.toHtml("/x").contains("Total entries"), "OphthalmologyEquipment: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("condition", "Needs repair");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OphthalmologyEquipment: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OphthalmologyEquipment: filters drop a mismatch");

        OphthalmologyEquipmentImporter importer = new OphthalmologyEquipmentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OphthalmologyEquipment: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OphthalmologyEquipment: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OphthalmologyEquipment: bad row refused");
        Check.that(service.all().size() == 2, "OphthalmologyEquipment: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OphthalmologyEquipment: delete");
        Check.that(service.find(created.id()).isEmpty(), "OphthalmologyEquipment: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OphthalmologyEquipment: no update after delete");
    }
}
