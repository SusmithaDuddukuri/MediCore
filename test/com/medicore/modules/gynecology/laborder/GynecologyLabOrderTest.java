package com.medicore.modules.gynecology.laborder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for lab orders. */
public final class GynecologyLabOrderTest {
    private GynecologyLabOrderTest() { }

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
        GynecologyLabOrderService service = new GynecologyLabOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GynecologyLabOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GynecologyLabOrder: empty form rejected field by field");

        GynecologyLabOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GynecologyLabOrder: create then find");
        Check.that(GynecologyLabOrder.decode(created.encode()).equals(created), "GynecologyLabOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "GynecologyLabOrder: form round trip");

        GynecologyLabOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GynecologyLabOrder: patientName updated");
        Check.that(changed.testName().equals("Test name 2"),
                "GynecologyLabOrder: testName updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "GynecologyLabOrder: orderedOn updated");
        Check.that(changed.orderedBy().equals("Ordered by 2"),
                "GynecologyLabOrder: orderedBy updated");
        Check.that(changed.sample().equals("Tissue"),
                "GynecologyLabOrder: sample updated");
        Check.that(changed.price().equals("102.50"),
                "GynecologyLabOrder: price updated");
        Check.that(changed.turnaroundHours().equals("4"),
                "GynecologyLabOrder: turnaroundHours updated");
        Check.that(changed.notes().equals("Notes 2"),
                "GynecologyLabOrder: notes updated");
        Check.that(new GynecologyLabOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GynecologyLabOrder: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GynecologyLabOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GynecologyLabOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GynecologyLabOrder: CSV has a header and one row");

        GynecologyLabOrderReport report = GynecologyLabOrderReport.of(service.all());
        Check.that(report.count() == 1, "GynecologyLabOrder: report counts rows");
        Check.that(report.sampleCounts().get("Tissue") == 1L,
                "GynecologyLabOrder: count by sample");
        Check.that(report.priceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GynecologyLabOrder: total of price");
        Check.that(report.turnaroundHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GynecologyLabOrder: total of turnaroundHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "GynecologyLabOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("sample", "Tissue");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GynecologyLabOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GynecologyLabOrder: filters drop a mismatch");

        GynecologyLabOrderImporter importer = new GynecologyLabOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GynecologyLabOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GynecologyLabOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GynecologyLabOrder: bad row refused");
        Check.that(service.all().size() == 2, "GynecologyLabOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GynecologyLabOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "GynecologyLabOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GynecologyLabOrder: no update after delete");
    }
}
