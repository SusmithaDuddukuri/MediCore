package com.medicore.modules.neurosurgery.discharge;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for discharges. */
public final class NeurosurgeryDischargeTest {
    private NeurosurgeryDischargeTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("dischargedOn", "2026-02-15");
        form.put("doctor", "Doctor 1");
        form.put("outcome", "Improved");
        form.put("followUpDays", "3");
        form.put("finalAmount", "101.50");
        form.put("contactPhone", "9000000001");
        form.put("summary", "Summary 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("dischargedOn", "2026-03-15");
        form.put("doctor", "Doctor 2");
        form.put("outcome", "Transferred");
        form.put("followUpDays", "4");
        form.put("finalAmount", "102.50");
        form.put("contactPhone", "9000000002");
        form.put("summary", "Summary 2");
        return form;
    }

    public static void run(Path dataDir) {
        NeurosurgeryDischargeService service = new NeurosurgeryDischargeService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeurosurgeryDischarge: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeurosurgeryDischarge: empty form rejected field by field");

        NeurosurgeryDischarge created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeurosurgeryDischarge: create then find");
        Check.that(NeurosurgeryDischarge.decode(created.encode()).equals(created), "NeurosurgeryDischarge: encode and decode");
        Check.that(created.toForm().equals(first()), "NeurosurgeryDischarge: form round trip");

        NeurosurgeryDischarge changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "NeurosurgeryDischarge: patientName updated");
        Check.that(changed.dischargedOn().equals("2026-03-15"),
                "NeurosurgeryDischarge: dischargedOn updated");
        Check.that(changed.doctor().equals("Doctor 2"),
                "NeurosurgeryDischarge: doctor updated");
        Check.that(changed.outcome().equals("Transferred"),
                "NeurosurgeryDischarge: outcome updated");
        Check.that(changed.followUpDays().equals("4"),
                "NeurosurgeryDischarge: followUpDays updated");
        Check.that(changed.finalAmount().equals("102.50"),
                "NeurosurgeryDischarge: finalAmount updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "NeurosurgeryDischarge: contactPhone updated");
        Check.that(changed.summary().equals("Summary 2"),
                "NeurosurgeryDischarge: summary updated");
        Check.that(new NeurosurgeryDischargeService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeurosurgeryDischarge: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "NeurosurgeryDischarge: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeurosurgeryDischarge: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeurosurgeryDischarge: CSV has a header and one row");

        NeurosurgeryDischargeReport report = NeurosurgeryDischargeReport.of(service.all());
        Check.that(report.count() == 1, "NeurosurgeryDischarge: report counts rows");
        Check.that(report.outcomeCounts().get("Transferred") == 1L,
                "NeurosurgeryDischarge: count by outcome");
        Check.that(report.followUpDaysTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurosurgeryDischarge: total of followUpDays");
        Check.that(report.finalAmountTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "NeurosurgeryDischarge: total of finalAmount");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeurosurgeryDischarge: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("outcome", "Transferred");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeurosurgeryDischarge: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeurosurgeryDischarge: filters drop a mismatch");

        NeurosurgeryDischargeImporter importer = new NeurosurgeryDischargeImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeurosurgeryDischarge: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeurosurgeryDischarge: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeurosurgeryDischarge: bad row refused");
        Check.that(service.all().size() == 2, "NeurosurgeryDischarge: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeurosurgeryDischarge: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeurosurgeryDischarge: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeurosurgeryDischarge: no update after delete");
    }
}
