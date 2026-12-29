package com.medicore.modules.vascularsurgery.vitalsign;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for vital signs. */
public final class VascularSurgeryVitalSignTest {
    private VascularSurgeryVitalSignTest() { }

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
        VascularSurgeryVitalSignService service = new VascularSurgeryVitalSignService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "VascularSurgeryVitalSign: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "VascularSurgeryVitalSign: empty form rejected field by field");

        VascularSurgeryVitalSign created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "VascularSurgeryVitalSign: create then find");
        Check.that(VascularSurgeryVitalSign.decode(created.encode()).equals(created), "VascularSurgeryVitalSign: encode and decode");
        Check.that(created.toForm().equals(first()), "VascularSurgeryVitalSign: form round trip");

        VascularSurgeryVitalSign changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "VascularSurgeryVitalSign: patientName updated");
        Check.that(changed.recordedOn().equals("2026-03-15"),
                "VascularSurgeryVitalSign: recordedOn updated");
        Check.that(changed.pulse().equals("4"),
                "VascularSurgeryVitalSign: pulse updated");
        Check.that(changed.systolic().equals("4"),
                "VascularSurgeryVitalSign: systolic updated");
        Check.that(changed.diastolic().equals("4"),
                "VascularSurgeryVitalSign: diastolic updated");
        Check.that(changed.oxygen().equals("4"),
                "VascularSurgeryVitalSign: oxygen updated");
        Check.that(changed.recordedBy().equals("Recorded by 2"),
                "VascularSurgeryVitalSign: recordedBy updated");
        Check.that(changed.notes().equals("Notes 2"),
                "VascularSurgeryVitalSign: notes updated");
        Check.that(new VascularSurgeryVitalSignService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "VascularSurgeryVitalSign: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "VascularSurgeryVitalSign: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "VascularSurgeryVitalSign: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "VascularSurgeryVitalSign: CSV has a header and one row");

        VascularSurgeryVitalSignReport report = VascularSurgeryVitalSignReport.of(service.all());
        Check.that(report.count() == 1, "VascularSurgeryVitalSign: report counts rows");
        Check.that(report.pulseTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "VascularSurgeryVitalSign: total of pulse");
        Check.that(report.systolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "VascularSurgeryVitalSign: total of systolic");
        Check.that(report.diastolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "VascularSurgeryVitalSign: total of diastolic");
        Check.that(report.oxygenTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "VascularSurgeryVitalSign: total of oxygen");
        Check.that(report.toHtml("/x").contains("Total entries"), "VascularSurgeryVitalSign: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "VascularSurgeryVitalSign: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "VascularSurgeryVitalSign: filters drop a mismatch");

        VascularSurgeryVitalSignImporter importer = new VascularSurgeryVitalSignImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "VascularSurgeryVitalSign: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "VascularSurgeryVitalSign: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "VascularSurgeryVitalSign: bad row refused");
        Check.that(service.all().size() == 2, "VascularSurgeryVitalSign: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "VascularSurgeryVitalSign: delete");
        Check.that(service.find(created.id()).isEmpty(), "VascularSurgeryVitalSign: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "VascularSurgeryVitalSign: no update after delete");
    }
}
