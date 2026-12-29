package com.medicore.modules.oncology.laborder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for lab orders. */
public final class OncologyLabOrderTest {
    private OncologyLabOrderTest() { }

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
        OncologyLabOrderService service = new OncologyLabOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OncologyLabOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OncologyLabOrder: empty form rejected field by field");

        OncologyLabOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OncologyLabOrder: create then find");
        Check.that(OncologyLabOrder.decode(created.encode()).equals(created), "OncologyLabOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "OncologyLabOrder: form round trip");

        OncologyLabOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OncologyLabOrder: patientName updated");
        Check.that(changed.testName().equals("Test name 2"),
                "OncologyLabOrder: testName updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "OncologyLabOrder: orderedOn updated");
        Check.that(changed.orderedBy().equals("Ordered by 2"),
                "OncologyLabOrder: orderedBy updated");
        Check.that(changed.sample().equals("Tissue"),
                "OncologyLabOrder: sample updated");
        Check.that(changed.price().equals("102.50"),
                "OncologyLabOrder: price updated");
        Check.that(changed.turnaroundHours().equals("4"),
                "OncologyLabOrder: turnaroundHours updated");
        Check.that(changed.notes().equals("Notes 2"),
                "OncologyLabOrder: notes updated");
        Check.that(new OncologyLabOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OncologyLabOrder: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OncologyLabOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OncologyLabOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OncologyLabOrder: CSV has a header and one row");

        OncologyLabOrderReport report = OncologyLabOrderReport.of(service.all());
        Check.that(report.count() == 1, "OncologyLabOrder: report counts rows");
        Check.that(report.sampleCounts().get("Tissue") == 1L,
                "OncologyLabOrder: count by sample");
        Check.that(report.priceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OncologyLabOrder: total of price");
        Check.that(report.turnaroundHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OncologyLabOrder: total of turnaroundHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "OncologyLabOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("sample", "Tissue");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OncologyLabOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OncologyLabOrder: filters drop a mismatch");

        OncologyLabOrderImporter importer = new OncologyLabOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OncologyLabOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OncologyLabOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OncologyLabOrder: bad row refused");
        Check.that(service.all().size() == 2, "OncologyLabOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OncologyLabOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "OncologyLabOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OncologyLabOrder: no update after delete");
    }
}
