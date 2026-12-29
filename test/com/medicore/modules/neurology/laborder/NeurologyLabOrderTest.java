package com.medicore.modules.neurology.laborder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for lab orders. */
public final class NeurologyLabOrderTest {
    private NeurologyLabOrderTest() { }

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
        NeurologyLabOrderService service = new NeurologyLabOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeurologyLabOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeurologyLabOrder: empty form rejected field by field");

        NeurologyLabOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeurologyLabOrder: create then find");
        Check.that(NeurologyLabOrder.decode(created.encode()).equals(created), "NeurologyLabOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "NeurologyLabOrder: form round trip");

        NeurologyLabOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "NeurologyLabOrder: patientName updated");
        Check.that(changed.testName().equals("Test name 2"),
                "NeurologyLabOrder: testName updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "NeurologyLabOrder: orderedOn updated");
        Check.that(changed.orderedBy().equals("Ordered by 2"),
                "NeurologyLabOrder: orderedBy updated");
        Check.that(changed.sample().equals("Tissue"),
                "NeurologyLabOrder: sample updated");
        Check.that(changed.price().equals("102.50"),
                "NeurologyLabOrder: price updated");
        Check.that(changed.turnaroundHours().equals("4"),
                "NeurologyLabOrder: turnaroundHours updated");
        Check.that(changed.notes().equals("Notes 2"),
                "NeurologyLabOrder: notes updated");
        Check.that(new NeurologyLabOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeurologyLabOrder: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "NeurologyLabOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeurologyLabOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeurologyLabOrder: CSV has a header and one row");

        NeurologyLabOrderReport report = NeurologyLabOrderReport.of(service.all());
        Check.that(report.count() == 1, "NeurologyLabOrder: report counts rows");
        Check.that(report.sampleCounts().get("Tissue") == 1L,
                "NeurologyLabOrder: count by sample");
        Check.that(report.priceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "NeurologyLabOrder: total of price");
        Check.that(report.turnaroundHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurologyLabOrder: total of turnaroundHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeurologyLabOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("sample", "Tissue");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeurologyLabOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeurologyLabOrder: filters drop a mismatch");

        NeurologyLabOrderImporter importer = new NeurologyLabOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeurologyLabOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeurologyLabOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeurologyLabOrder: bad row refused");
        Check.that(service.all().size() == 2, "NeurologyLabOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeurologyLabOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeurologyLabOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeurologyLabOrder: no update after delete");
    }
}
