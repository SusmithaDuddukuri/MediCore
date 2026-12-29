package com.medicore.modules.immunology.equipment;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for equipment. */
public final class ImmunologyEquipmentTest {
    private ImmunologyEquipmentTest() { }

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
        ImmunologyEquipmentService service = new ImmunologyEquipmentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ImmunologyEquipment: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ImmunologyEquipment: empty form rejected field by field");

        ImmunologyEquipment created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ImmunologyEquipment: create then find");
        Check.that(ImmunologyEquipment.decode(created.encode()).equals(created), "ImmunologyEquipment: encode and decode");
        Check.that(created.toForm().equals(first()), "ImmunologyEquipment: form round trip");

        ImmunologyEquipment changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "ImmunologyEquipment: itemName updated");
        Check.that(changed.serialNumber().equals("Serial number 2"),
                "ImmunologyEquipment: serialNumber updated");
        Check.that(changed.purchasedOn().equals("2026-03-15"),
                "ImmunologyEquipment: purchasedOn updated");
        Check.that(changed.cost().equals("102.50"),
                "ImmunologyEquipment: cost updated");
        Check.that(changed.condition().equals("Needs repair"),
                "ImmunologyEquipment: condition updated");
        Check.that(changed.location().equals("Location 2"),
                "ImmunologyEquipment: location updated");
        Check.that(changed.warrantyMonths().equals("4"),
                "ImmunologyEquipment: warrantyMonths updated");
        Check.that(changed.notes().equals("Notes 2"),
                "ImmunologyEquipment: notes updated");
        Check.that(new ImmunologyEquipmentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ImmunologyEquipment: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "ImmunologyEquipment: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ImmunologyEquipment: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ImmunologyEquipment: CSV has a header and one row");

        ImmunologyEquipmentReport report = ImmunologyEquipmentReport.of(service.all());
        Check.that(report.count() == 1, "ImmunologyEquipment: report counts rows");
        Check.that(report.costTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "ImmunologyEquipment: total of cost");
        Check.that(report.conditionCounts().get("Needs repair") == 1L,
                "ImmunologyEquipment: count by condition");
        Check.that(report.warrantyMonthsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ImmunologyEquipment: total of warrantyMonths");
        Check.that(report.toHtml("/x").contains("Total entries"), "ImmunologyEquipment: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("condition", "Needs repair");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ImmunologyEquipment: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ImmunologyEquipment: filters drop a mismatch");

        ImmunologyEquipmentImporter importer = new ImmunologyEquipmentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ImmunologyEquipment: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ImmunologyEquipment: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ImmunologyEquipment: bad row refused");
        Check.that(service.all().size() == 2, "ImmunologyEquipment: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ImmunologyEquipment: delete");
        Check.that(service.find(created.id()).isEmpty(), "ImmunologyEquipment: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ImmunologyEquipment: no update after delete");
    }
}
