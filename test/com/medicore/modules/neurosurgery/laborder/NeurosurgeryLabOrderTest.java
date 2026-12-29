package com.medicore.modules.neurosurgery.laborder;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for lab orders. */
public final class NeurosurgeryLabOrderTest {
    private NeurosurgeryLabOrderTest() { }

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
        NeurosurgeryLabOrderService service = new NeurosurgeryLabOrderService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeurosurgeryLabOrder: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeurosurgeryLabOrder: empty form rejected field by field");

        NeurosurgeryLabOrder created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeurosurgeryLabOrder: create then find");
        Check.that(NeurosurgeryLabOrder.decode(created.encode()).equals(created), "NeurosurgeryLabOrder: encode and decode");
        Check.that(created.toForm().equals(first()), "NeurosurgeryLabOrder: form round trip");

        NeurosurgeryLabOrder changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "NeurosurgeryLabOrder: patientName updated");
        Check.that(changed.testName().equals("Test name 2"),
                "NeurosurgeryLabOrder: testName updated");
        Check.that(changed.orderedOn().equals("2026-03-15"),
                "NeurosurgeryLabOrder: orderedOn updated");
        Check.that(changed.orderedBy().equals("Ordered by 2"),
                "NeurosurgeryLabOrder: orderedBy updated");
        Check.that(changed.sample().equals("Tissue"),
                "NeurosurgeryLabOrder: sample updated");
        Check.that(changed.price().equals("102.50"),
                "NeurosurgeryLabOrder: price updated");
        Check.that(changed.turnaroundHours().equals("4"),
                "NeurosurgeryLabOrder: turnaroundHours updated");
        Check.that(changed.notes().equals("Notes 2"),
                "NeurosurgeryLabOrder: notes updated");
        Check.that(new NeurosurgeryLabOrderService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeurosurgeryLabOrder: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "NeurosurgeryLabOrder: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeurosurgeryLabOrder: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeurosurgeryLabOrder: CSV has a header and one row");

        NeurosurgeryLabOrderReport report = NeurosurgeryLabOrderReport.of(service.all());
        Check.that(report.count() == 1, "NeurosurgeryLabOrder: report counts rows");
        Check.that(report.sampleCounts().get("Tissue") == 1L,
                "NeurosurgeryLabOrder: count by sample");
        Check.that(report.priceTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "NeurosurgeryLabOrder: total of price");
        Check.that(report.turnaroundHoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurosurgeryLabOrder: total of turnaroundHours");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeurosurgeryLabOrder: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("sample", "Tissue");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeurosurgeryLabOrder: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeurosurgeryLabOrder: filters drop a mismatch");

        NeurosurgeryLabOrderImporter importer = new NeurosurgeryLabOrderImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeurosurgeryLabOrder: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeurosurgeryLabOrder: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeurosurgeryLabOrder: bad row refused");
        Check.that(service.all().size() == 2, "NeurosurgeryLabOrder: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeurosurgeryLabOrder: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeurosurgeryLabOrder: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeurosurgeryLabOrder: no update after delete");
    }
}
