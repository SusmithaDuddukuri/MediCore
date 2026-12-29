package com.medicore.modules.nephrology.laborder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for lab orders. */
public final class NephrologyLabOrderTest {
    private NephrologyLabOrderTest() { }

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
        NephrologyLabOrderService service = new NephrologyLabOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NephrologyLabOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NephrologyLabOrder: empty form rejected field by field");

        NephrologyLabOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NephrologyLabOrder: create then find");
        Check.that(NephrologyLabOrder.decode(created.encode()).equals(created), "NephrologyLabOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "NephrologyLabOrder: form round trip");

        NephrologyLabOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "NephrologyLabOrder: patientName updated");
        Check.that(changed.testName().equals("Test name 2"),
                "NephrologyLabOrder: testName updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "NephrologyLabOrder: orderedOn updated");
        Check.that(changed.orderedBy().equals("Ordered by 2"),
                "NephrologyLabOrder: orderedBy updated");
        Check.that(changed.sample().equals("Tissue"),
                "NephrologyLabOrder: sample updated");
        Check.that(changed.price().equals("102.50"),
                "NephrologyLabOrder: price updated");
        Check.that(changed.turnaroundHours().equals("4"),
                "NephrologyLabOrder: turnaroundHours updated");
        Check.that(changed.notes().equals("Notes 2"),
                "NephrologyLabOrder: notes updated");
        Check.that(new NephrologyLabOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NephrologyLabOrder: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "NephrologyLabOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NephrologyLabOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NephrologyLabOrder: CSV has a header and one row");

        NephrologyLabOrderReport report = NephrologyLabOrderReport.of(service.all());
        Check.that(report.count() == 1, "NephrologyLabOrder: report counts rows");
        Check.that(report.sampleCounts().get("Tissue") == 1L,
                "NephrologyLabOrder: count by sample");
        Check.that(report.priceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "NephrologyLabOrder: total of price");
        Check.that(report.turnaroundHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NephrologyLabOrder: total of turnaroundHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "NephrologyLabOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("sample", "Tissue");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NephrologyLabOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NephrologyLabOrder: filters drop a mismatch");

        NephrologyLabOrderImporter importer = new NephrologyLabOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NephrologyLabOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NephrologyLabOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NephrologyLabOrder: bad row refused");
        Check.that(service.all().size() == 2, "NephrologyLabOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NephrologyLabOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "NephrologyLabOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NephrologyLabOrder: no update after delete");
    }
}
