package com.medicore.modules.rheumatology.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class RheumatologyProcedureTest {
    private RheumatologyProcedureTest() { }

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
        RheumatologyProcedureService service = new RheumatologyProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "RheumatologyProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "RheumatologyProcedure: empty form rejected field by field");

        RheumatologyProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "RheumatologyProcedure: create then find");
        Check.that(RheumatologyProcedure.decode(created.encode()).equals(created), "RheumatologyProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "RheumatologyProcedure: form round trip");

        RheumatologyProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "RheumatologyProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "RheumatologyProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "RheumatologyProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "RheumatologyProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "RheumatologyProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "RheumatologyProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "RheumatologyProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "RheumatologyProcedure: notes updated");
        Check.that(new RheumatologyProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "RheumatologyProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "RheumatologyProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "RheumatologyProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "RheumatologyProcedure: CSV has a header and one row");

        RheumatologyProcedureReport report = RheumatologyProcedureReport.of(service.all());
        Check.that(report.count() == 1, "RheumatologyProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "RheumatologyProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "RheumatologyProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "RheumatologyProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "RheumatologyProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "RheumatologyProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "RheumatologyProcedure: filters drop a mismatch");

        RheumatologyProcedureImporter importer = new RheumatologyProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "RheumatologyProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "RheumatologyProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "RheumatologyProcedure: bad row refused");
        Check.that(service.all().size() == 2, "RheumatologyProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "RheumatologyProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "RheumatologyProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "RheumatologyProcedure: no update after delete");
    }
}
