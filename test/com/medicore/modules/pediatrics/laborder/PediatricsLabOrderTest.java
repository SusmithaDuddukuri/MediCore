package com.medicore.modules.pediatrics.laborder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for lab orders. */
public final class PediatricsLabOrderTest {
    private PediatricsLabOrderTest() { }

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
        PediatricsLabOrderService service = new PediatricsLabOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PediatricsLabOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PediatricsLabOrder: empty form rejected field by field");

        PediatricsLabOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PediatricsLabOrder: create then find");
        Check.that(PediatricsLabOrder.decode(created.encode()).equals(created), "PediatricsLabOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "PediatricsLabOrder: form round trip");

        PediatricsLabOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PediatricsLabOrder: patientName updated");
        Check.that(changed.testName().equals("Test name 2"),
                "PediatricsLabOrder: testName updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "PediatricsLabOrder: orderedOn updated");
        Check.that(changed.orderedBy().equals("Ordered by 2"),
                "PediatricsLabOrder: orderedBy updated");
        Check.that(changed.sample().equals("Tissue"),
                "PediatricsLabOrder: sample updated");
        Check.that(changed.price().equals("102.50"),
                "PediatricsLabOrder: price updated");
        Check.that(changed.turnaroundHours().equals("4"),
                "PediatricsLabOrder: turnaroundHours updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PediatricsLabOrder: notes updated");
        Check.that(new PediatricsLabOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PediatricsLabOrder: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PediatricsLabOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PediatricsLabOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PediatricsLabOrder: CSV has a header and one row");

        PediatricsLabOrderReport report = PediatricsLabOrderReport.of(service.all());
        Check.that(report.count() == 1, "PediatricsLabOrder: report counts rows");
        Check.that(report.sampleCounts().get("Tissue") == 1L,
                "PediatricsLabOrder: count by sample");
        Check.that(report.priceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PediatricsLabOrder: total of price");
        Check.that(report.turnaroundHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PediatricsLabOrder: total of turnaroundHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "PediatricsLabOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("sample", "Tissue");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PediatricsLabOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PediatricsLabOrder: filters drop a mismatch");

        PediatricsLabOrderImporter importer = new PediatricsLabOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PediatricsLabOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PediatricsLabOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PediatricsLabOrder: bad row refused");
        Check.that(service.all().size() == 2, "PediatricsLabOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PediatricsLabOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "PediatricsLabOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PediatricsLabOrder: no update after delete");
    }
}
