package com.medicore.modules.generalsurgery.vitalsign;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for vital signs. */
public final class GeneralSurgeryVitalSignTest {
    private GeneralSurgeryVitalSignTest() { }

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
        GeneralSurgeryVitalSignService service = new GeneralSurgeryVitalSignService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GeneralSurgeryVitalSign: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GeneralSurgeryVitalSign: empty form rejected field by field");

        GeneralSurgeryVitalSign created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GeneralSurgeryVitalSign: create then find");
        Check.that(GeneralSurgeryVitalSign.decode(created.encode()).equals(created), "GeneralSurgeryVitalSign: encode and decode");
        Check.that(created.toForm().equals(first()), "GeneralSurgeryVitalSign: form round trip");

        GeneralSurgeryVitalSign changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GeneralSurgeryVitalSign: patientName updated");
        Check.that(changed.recordedOn().equals("2026-03-15"),
                "GeneralSurgeryVitalSign: recordedOn updated");
        Check.that(changed.pulse().equals("4"),
                "GeneralSurgeryVitalSign: pulse updated");
        Check.that(changed.systolic().equals("4"),
                "GeneralSurgeryVitalSign: systolic updated");
        Check.that(changed.diastolic().equals("4"),
                "GeneralSurgeryVitalSign: diastolic updated");
        Check.that(changed.oxygen().equals("4"),
                "GeneralSurgeryVitalSign: oxygen updated");
        Check.that(changed.recordedBy().equals("Recorded by 2"),
                "GeneralSurgeryVitalSign: recordedBy updated");
        Check.that(changed.notes().equals("Notes 2"),
                "GeneralSurgeryVitalSign: notes updated");
        Check.that(new GeneralSurgeryVitalSignService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GeneralSurgeryVitalSign: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GeneralSurgeryVitalSign: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GeneralSurgeryVitalSign: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GeneralSurgeryVitalSign: CSV has a header and one row");

        GeneralSurgeryVitalSignReport report = GeneralSurgeryVitalSignReport.of(service.all());
        Check.that(report.count() == 1, "GeneralSurgeryVitalSign: report counts rows");
        Check.that(report.pulseTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeneralSurgeryVitalSign: total of pulse");
        Check.that(report.systolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeneralSurgeryVitalSign: total of systolic");
        Check.that(report.diastolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeneralSurgeryVitalSign: total of diastolic");
        Check.that(report.oxygenTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeneralSurgeryVitalSign: total of oxygen");
        Check.that(report.toHtml("/x").contains("Total entries"), "GeneralSurgeryVitalSign: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GeneralSurgeryVitalSign: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GeneralSurgeryVitalSign: filters drop a mismatch");

        GeneralSurgeryVitalSignImporter importer = new GeneralSurgeryVitalSignImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GeneralSurgeryVitalSign: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GeneralSurgeryVitalSign: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GeneralSurgeryVitalSign: bad row refused");
        Check.that(service.all().size() == 2, "GeneralSurgeryVitalSign: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GeneralSurgeryVitalSign: delete");
        Check.that(service.find(created.id()).isEmpty(), "GeneralSurgeryVitalSign: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GeneralSurgeryVitalSign: no update after delete");
    }
}
