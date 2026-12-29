package com.medicore.modules.physiotherapy.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class PhysiotherapyProcedureTest {
    private PhysiotherapyProcedureTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 1");
        form.put("procedureName", "Procedure name 1");
        form.put("scheduledOn", "2026-02-15");
        form.put("surgeon", "Surgeon 1");
        form.put("theatre", "3");
        form.put("estimate", "101.50");
        form.put("consent", "Signed");
        form.put("notes", "Notes 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", "Patient name 2");
        form.put("procedureName", "Procedure name 2");
        form.put("scheduledOn", "2026-03-15");
        form.put("surgeon", "Surgeon 2");
        form.put("theatre", "4");
        form.put("estimate", "102.50");
        form.put("consent", "Refused");
        form.put("notes", "Notes 2");
        return form;
    }

    public static void run(Path dataDir) {
        PhysiotherapyProcedureService service = new PhysiotherapyProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PhysiotherapyProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PhysiotherapyProcedure: empty form rejected field by field");

        PhysiotherapyProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PhysiotherapyProcedure: create then find");
        Check.that(PhysiotherapyProcedure.decode(created.encode()).equals(created), "PhysiotherapyProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "PhysiotherapyProcedure: form round trip");

        PhysiotherapyProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PhysiotherapyProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "PhysiotherapyProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "PhysiotherapyProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "PhysiotherapyProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "PhysiotherapyProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "PhysiotherapyProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "PhysiotherapyProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PhysiotherapyProcedure: notes updated");
        Check.that(new PhysiotherapyProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PhysiotherapyProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PhysiotherapyProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PhysiotherapyProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PhysiotherapyProcedure: CSV has a header and one row");

        PhysiotherapyProcedureReport report = PhysiotherapyProcedureReport.of(service.all());
        Check.that(report.count() == 1, "PhysiotherapyProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PhysiotherapyProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PhysiotherapyProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "PhysiotherapyProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "PhysiotherapyProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PhysiotherapyProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PhysiotherapyProcedure: filters drop a mismatch");

        PhysiotherapyProcedureImporter importer = new PhysiotherapyProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PhysiotherapyProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PhysiotherapyProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PhysiotherapyProcedure: bad row refused");
        Check.that(service.all().size() == 2, "PhysiotherapyProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PhysiotherapyProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "PhysiotherapyProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PhysiotherapyProcedure: no update after delete");
    }
}
