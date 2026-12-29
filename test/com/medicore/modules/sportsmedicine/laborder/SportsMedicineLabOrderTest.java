package com.medicore.modules.sportsmedicine.laborder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for lab orders. */
public final class SportsMedicineLabOrderTest {
    private SportsMedicineLabOrderTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("testName", "Test name 1");
        form.put("orderedOn", "2026-02-15");
        form.put("orderedBy", "Ordered by 1");
        form.put("sample", "Urine");
        form.put("price", "101.50");
        form.put("turnaroundHours", "3");
        form.put("notes", "Notes 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("testName", "Test name 2");
        form.put("orderedOn", "2026-03-15");
        form.put("orderedBy", "Ordered by 2");
        form.put("sample", "Tissue");
        form.put("price", "102.50");
        form.put("turnaroundHours", "4");
        form.put("notes", "Notes 2");
        return form;
    }

    public static void run(Path dataDir) {
        SportsMedicineLabOrderService service = new SportsMedicineLabOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "SportsMedicineLabOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "SportsMedicineLabOrder: empty form rejected field by field");

        SportsMedicineLabOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "SportsMedicineLabOrder: create then find");
        Check.that(SportsMedicineLabOrder.decode(created.encode()).equals(created), "SportsMedicineLabOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "SportsMedicineLabOrder: form round trip");

        SportsMedicineLabOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "SportsMedicineLabOrder: patientName updated");
        Check.that(changed.testName().equals("Test name 2"),
                "SportsMedicineLabOrder: testName updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "SportsMedicineLabOrder: orderedOn updated");
        Check.that(changed.orderedBy().equals("Ordered by 2"),
                "SportsMedicineLabOrder: orderedBy updated");
        Check.that(changed.sample().equals("Tissue"),
                "SportsMedicineLabOrder: sample updated");
        Check.that(changed.price().equals("102.50"),
                "SportsMedicineLabOrder: price updated");
        Check.that(changed.turnaroundHours().equals("4"),
                "SportsMedicineLabOrder: turnaroundHours updated");
        Check.that(changed.notes().equals("Notes 2"),
                "SportsMedicineLabOrder: notes updated");
        Check.that(new SportsMedicineLabOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "SportsMedicineLabOrder: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "SportsMedicineLabOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "SportsMedicineLabOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "SportsMedicineLabOrder: CSV has a header and one row");

        SportsMedicineLabOrderReport report = SportsMedicineLabOrderReport.of(service.all());
        Check.that(report.count() == 1, "SportsMedicineLabOrder: report counts rows");
        Check.that(report.sampleCounts().get("Tissue") == 1L,
                "SportsMedicineLabOrder: count by sample");
        Check.that(report.priceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "SportsMedicineLabOrder: total of price");
        Check.that(report.turnaroundHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "SportsMedicineLabOrder: total of turnaroundHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "SportsMedicineLabOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("sample", "Tissue");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "SportsMedicineLabOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "SportsMedicineLabOrder: filters drop a mismatch");

        SportsMedicineLabOrderImporter importer = new SportsMedicineLabOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "SportsMedicineLabOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "SportsMedicineLabOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "SportsMedicineLabOrder: bad row refused");
        Check.that(service.all().size() == 2, "SportsMedicineLabOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "SportsMedicineLabOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "SportsMedicineLabOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "SportsMedicineLabOrder: no update after delete");
    }
}
