package com.medicore.modules.endocrinology.equipment;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for equipment. */
public final class EndocrinologyEquipmentTest {
    private EndocrinologyEquipmentTest() { }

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
        EndocrinologyEquipmentService service = new EndocrinologyEquipmentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EndocrinologyEquipment: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EndocrinologyEquipment: empty form rejected field by field");

        EndocrinologyEquipment created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EndocrinologyEquipment: create then find");
        Check.that(EndocrinologyEquipment.decode(created.encode()).equals(created), "EndocrinologyEquipment: encode and decode");
        Check.that(created.toForm().equals(first()), "EndocrinologyEquipment: form round trip");

        EndocrinologyEquipment changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.itemName().equals("Item name 2"),
                "EndocrinologyEquipment: itemName updated");
        Check.that(changed.serialNumber().equals("Serial number 2"),
                "EndocrinologyEquipment: serialNumber updated");
        Check.that(changed.purchasedOn().equals("2026-03-15"),
                "EndocrinologyEquipment: purchasedOn updated");
        Check.that(changed.cost().equals("102.50"),
                "EndocrinologyEquipment: cost updated");
        Check.that(changed.condition().equals("Needs repair"),
                "EndocrinologyEquipment: condition updated");
        Check.that(changed.location().equals("Location 2"),
                "EndocrinologyEquipment: location updated");
        Check.that(changed.warrantyMonths().equals("4"),
                "EndocrinologyEquipment: warrantyMonths updated");
        Check.that(changed.notes().equals("Notes 2"),
                "EndocrinologyEquipment: notes updated");
        Check.that(new EndocrinologyEquipmentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EndocrinologyEquipment: survives a reload");

        Check.that(service.search("", "itemName", "asc", 1).total() == 1, "EndocrinologyEquipment: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EndocrinologyEquipment: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EndocrinologyEquipment: CSV has a header and one row");

        EndocrinologyEquipmentReport report = EndocrinologyEquipmentReport.of(service.all());
        Check.that(report.count() == 1, "EndocrinologyEquipment: report counts rows");
        Check.that(report.costTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "EndocrinologyEquipment: total of cost");
        Check.that(report.conditionCounts().get("Needs repair") == 1L,
                "EndocrinologyEquipment: count by condition");
        Check.that(report.warrantyMonthsTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EndocrinologyEquipment: total of warrantyMonths");
        Check.that(report.toHtml("/x").contains("Total entries"), "EndocrinologyEquipment: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("condition", "Needs repair");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EndocrinologyEquipment: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EndocrinologyEquipment: filters drop a mismatch");

        EndocrinologyEquipmentImporter importer = new EndocrinologyEquipmentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EndocrinologyEquipment: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EndocrinologyEquipment: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EndocrinologyEquipment: bad row refused");
        Check.that(service.all().size() == 2, "EndocrinologyEquipment: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EndocrinologyEquipment: delete");
        Check.that(service.find(created.id()).isEmpty(), "EndocrinologyEquipment: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EndocrinologyEquipment: no update after delete");
    }
}
