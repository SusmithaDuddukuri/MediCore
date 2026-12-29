package com.medicore.modules.endocrinology.laborder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for lab orders. */
public final class EndocrinologyLabOrderTest {
    private EndocrinologyLabOrderTest() { }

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
        EndocrinologyLabOrderService service = new EndocrinologyLabOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EndocrinologyLabOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EndocrinologyLabOrder: empty form rejected field by field");

        EndocrinologyLabOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EndocrinologyLabOrder: create then find");
        Check.that(EndocrinologyLabOrder.decode(created.encode()).equals(created), "EndocrinologyLabOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "EndocrinologyLabOrder: form round trip");

        EndocrinologyLabOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "EndocrinologyLabOrder: patientName updated");
        Check.that(changed.testName().equals("Test name 2"),
                "EndocrinologyLabOrder: testName updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "EndocrinologyLabOrder: orderedOn updated");
        Check.that(changed.orderedBy().equals("Ordered by 2"),
                "EndocrinologyLabOrder: orderedBy updated");
        Check.that(changed.sample().equals("Tissue"),
                "EndocrinologyLabOrder: sample updated");
        Check.that(changed.price().equals("102.50"),
                "EndocrinologyLabOrder: price updated");
        Check.that(changed.turnaroundHours().equals("4"),
                "EndocrinologyLabOrder: turnaroundHours updated");
        Check.that(changed.notes().equals("Notes 2"),
                "EndocrinologyLabOrder: notes updated");
        Check.that(new EndocrinologyLabOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EndocrinologyLabOrder: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "EndocrinologyLabOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EndocrinologyLabOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EndocrinologyLabOrder: CSV has a header and one row");

        EndocrinologyLabOrderReport report = EndocrinologyLabOrderReport.of(service.all());
        Check.that(report.count() == 1, "EndocrinologyLabOrder: report counts rows");
        Check.that(report.sampleCounts().get("Tissue") == 1L,
                "EndocrinologyLabOrder: count by sample");
        Check.that(report.priceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "EndocrinologyLabOrder: total of price");
        Check.that(report.turnaroundHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EndocrinologyLabOrder: total of turnaroundHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "EndocrinologyLabOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("sample", "Tissue");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EndocrinologyLabOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EndocrinologyLabOrder: filters drop a mismatch");

        EndocrinologyLabOrderImporter importer = new EndocrinologyLabOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EndocrinologyLabOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EndocrinologyLabOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EndocrinologyLabOrder: bad row refused");
        Check.that(service.all().size() == 2, "EndocrinologyLabOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EndocrinologyLabOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "EndocrinologyLabOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EndocrinologyLabOrder: no update after delete");
    }
}
