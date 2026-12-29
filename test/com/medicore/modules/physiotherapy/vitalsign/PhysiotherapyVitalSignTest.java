package com.medicore.modules.physiotherapy.vitalsign;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for vital signs. */
public final class PhysiotherapyVitalSignTest {
    private PhysiotherapyVitalSignTest() { }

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
        PhysiotherapyVitalSignService service = new PhysiotherapyVitalSignService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PhysiotherapyVitalSign: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PhysiotherapyVitalSign: empty form rejected field by field");

        PhysiotherapyVitalSign created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PhysiotherapyVitalSign: create then find");
        Check.that(PhysiotherapyVitalSign.decode(created.encode()).equals(created), "PhysiotherapyVitalSign: encode and decode");
        Check.that(created.toForm().equals(first()), "PhysiotherapyVitalSign: form round trip");

        PhysiotherapyVitalSign changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PhysiotherapyVitalSign: patientName updated");
        Check.that(changed.recordedOn().equals("2026-03-15"),
                "PhysiotherapyVitalSign: recordedOn updated");
        Check.that(changed.pulse().equals("4"),
                "PhysiotherapyVitalSign: pulse updated");
        Check.that(changed.systolic().equals("4"),
                "PhysiotherapyVitalSign: systolic updated");
        Check.that(changed.diastolic().equals("4"),
                "PhysiotherapyVitalSign: diastolic updated");
        Check.that(changed.oxygen().equals("4"),
                "PhysiotherapyVitalSign: oxygen updated");
        Check.that(changed.recordedBy().equals("Recorded by 2"),
                "PhysiotherapyVitalSign: recordedBy updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PhysiotherapyVitalSign: notes updated");
        Check.that(new PhysiotherapyVitalSignService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PhysiotherapyVitalSign: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PhysiotherapyVitalSign: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PhysiotherapyVitalSign: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PhysiotherapyVitalSign: CSV has a header and one row");

        PhysiotherapyVitalSignReport report = PhysiotherapyVitalSignReport.of(service.all());
        Check.that(report.count() == 1, "PhysiotherapyVitalSign: report counts rows");
        Check.that(report.pulseTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PhysiotherapyVitalSign: total of pulse");
        Check.that(report.systolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PhysiotherapyVitalSign: total of systolic");
        Check.that(report.diastolicTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PhysiotherapyVitalSign: total of diastolic");
        Check.that(report.oxygenTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PhysiotherapyVitalSign: total of oxygen");
        Check.that(report.toHtml("/x").contains("Total entries"), "PhysiotherapyVitalSign: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PhysiotherapyVitalSign: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PhysiotherapyVitalSign: filters drop a mismatch");

        PhysiotherapyVitalSignImporter importer = new PhysiotherapyVitalSignImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PhysiotherapyVitalSign: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PhysiotherapyVitalSign: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PhysiotherapyVitalSign: bad row refused");
        Check.that(service.all().size() == 2, "PhysiotherapyVitalSign: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PhysiotherapyVitalSign: delete");
        Check.that(service.find(created.id()).isEmpty(), "PhysiotherapyVitalSign: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PhysiotherapyVitalSign: no update after delete");
    }
}
