package com.medicore.modules.gynecology.vitalsign;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for vital signs. */
public final class GynecologyVitalSignTest {
    private GynecologyVitalSignTest() { }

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
        GynecologyVitalSignService service = new GynecologyVitalSignService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GynecologyVitalSign: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GynecologyVitalSign: empty form rejected field by field");

        GynecologyVitalSign created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GynecologyVitalSign: create then find");
        Check.that(GynecologyVitalSign.decode(created.encode()).equals(created), "GynecologyVitalSign: encode and decode");
        Check.that(created.toForm().equals(first()), "GynecologyVitalSign: form round trip");

        GynecologyVitalSign changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GynecologyVitalSign: patientName updated");
        Check.that(changed.recordedOn().equals("2026-03-15"),
                "GynecologyVitalSign: recordedOn updated");
        Check.that(changed.pulse().equals("4"),
                "GynecologyVitalSign: pulse updated");
        Check.that(changed.systolic().equals("4"),
                "GynecologyVitalSign: systolic updated");
        Check.that(changed.diastolic().equals("4"),
                "GynecologyVitalSign: diastolic updated");
        Check.that(changed.oxygen().equals("4"),
                "GynecologyVitalSign: oxygen updated");
        Check.that(changed.recordedBy().equals("Recorded by 2"),
                "GynecologyVitalSign: recordedBy updated");
        Check.that(changed.notes().equals("Notes 2"),
                "GynecologyVitalSign: notes updated");
        Check.that(new GynecologyVitalSignService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GynecologyVitalSign: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GynecologyVitalSign: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GynecologyVitalSign: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GynecologyVitalSign: CSV has a header and one row");

        GynecologyVitalSignReport report = GynecologyVitalSignReport.of(service.all());
        Check.that(report.count() == 1, "GynecologyVitalSign: report counts rows");
        Check.that(report.pulseTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GynecologyVitalSign: total of pulse");
        Check.that(report.systolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GynecologyVitalSign: total of systolic");
        Check.that(report.diastolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GynecologyVitalSign: total of diastolic");
        Check.that(report.oxygenTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GynecologyVitalSign: total of oxygen");
        Check.that(report.toHtml("/x").contains("Total entries"), "GynecologyVitalSign: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GynecologyVitalSign: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GynecologyVitalSign: filters drop a mismatch");

        GynecologyVitalSignImporter importer = new GynecologyVitalSignImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GynecologyVitalSign: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GynecologyVitalSign: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GynecologyVitalSign: bad row refused");
        Check.that(service.all().size() == 2, "GynecologyVitalSign: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GynecologyVitalSign: delete");
        Check.that(service.find(created.id()).isEmpty(), "GynecologyVitalSign: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GynecologyVitalSign: no update after delete");
    }
}
