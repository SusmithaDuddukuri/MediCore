package com.medicore.modules.orthopedics.vitalsign;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for vital signs. */
public final class OrthopedicsVitalSignTest {
    private OrthopedicsVitalSignTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("recordedOn", "2026-02-15");
        form.put("pulse", "3");
        form.put("systolic", "3");
        form.put("diastolic", "3");
        form.put("oxygen", "3");
        form.put("recordedBy", "Recorded by 1");
        form.put("notes", "Notes 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("recordedOn", "2026-03-15");
        form.put("pulse", "4");
        form.put("systolic", "4");
        form.put("diastolic", "4");
        form.put("oxygen", "4");
        form.put("recordedBy", "Recorded by 2");
        form.put("notes", "Notes 2");
        return form;
    }

    public static void run(Path dataDir) {
        OrthopedicsVitalSignService service = new OrthopedicsVitalSignService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OrthopedicsVitalSign: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OrthopedicsVitalSign: empty form rejected field by field");

        OrthopedicsVitalSign created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OrthopedicsVitalSign: create then find");
        Check.that(OrthopedicsVitalSign.decode(created.encode()).equals(created), "OrthopedicsVitalSign: encode and decode");
        Check.that(created.toForm().equals(first()), "OrthopedicsVitalSign: form round trip");

        OrthopedicsVitalSign changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OrthopedicsVitalSign: patientName updated");
        Check.that(changed.recordedOn().equals("2026-03-15"),
                "OrthopedicsVitalSign: recordedOn updated");
        Check.that(changed.pulse().equals("4"),
                "OrthopedicsVitalSign: pulse updated");
        Check.that(changed.systolic().equals("4"),
                "OrthopedicsVitalSign: systolic updated");
        Check.that(changed.diastolic().equals("4"),
                "OrthopedicsVitalSign: diastolic updated");
        Check.that(changed.oxygen().equals("4"),
                "OrthopedicsVitalSign: oxygen updated");
        Check.that(changed.recordedBy().equals("Recorded by 2"),
                "OrthopedicsVitalSign: recordedBy updated");
        Check.that(changed.notes().equals("Notes 2"),
                "OrthopedicsVitalSign: notes updated");
        Check.that(new OrthopedicsVitalSignService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OrthopedicsVitalSign: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OrthopedicsVitalSign: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OrthopedicsVitalSign: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OrthopedicsVitalSign: CSV has a header and one row");

        OrthopedicsVitalSignReport report = OrthopedicsVitalSignReport.of(service.all());
        Check.that(report.count() == 1, "OrthopedicsVitalSign: report counts rows");
        Check.that(report.pulseTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsVitalSign: total of pulse");
        Check.that(report.systolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsVitalSign: total of systolic");
        Check.that(report.diastolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsVitalSign: total of diastolic");
        Check.that(report.oxygenTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsVitalSign: total of oxygen");
        Check.that(report.toHtml("/x").contains("Total entries"), "OrthopedicsVitalSign: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OrthopedicsVitalSign: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OrthopedicsVitalSign: filters drop a mismatch");

        OrthopedicsVitalSignImporter importer = new OrthopedicsVitalSignImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OrthopedicsVitalSign: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OrthopedicsVitalSign: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OrthopedicsVitalSign: bad row refused");
        Check.that(service.all().size() == 2, "OrthopedicsVitalSign: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OrthopedicsVitalSign: delete");
        Check.that(service.find(created.id()).isEmpty(), "OrthopedicsVitalSign: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OrthopedicsVitalSign: no update after delete");
    }
}
