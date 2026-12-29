package com.medicore.modules.gynecology.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class GynecologyProcedureTest {
    private GynecologyProcedureTest() { }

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
        GynecologyProcedureService service = new GynecologyProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GynecologyProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GynecologyProcedure: empty form rejected field by field");

        GynecologyProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GynecologyProcedure: create then find");
        Check.that(GynecologyProcedure.decode(created.encode()).equals(created), "GynecologyProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "GynecologyProcedure: form round trip");

        GynecologyProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GynecologyProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "GynecologyProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "GynecologyProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "GynecologyProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "GynecologyProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "GynecologyProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "GynecologyProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "GynecologyProcedure: notes updated");
        Check.that(new GynecologyProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GynecologyProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GynecologyProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GynecologyProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GynecologyProcedure: CSV has a header and one row");

        GynecologyProcedureReport report = GynecologyProcedureReport.of(service.all());
        Check.that(report.count() == 1, "GynecologyProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GynecologyProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GynecologyProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "GynecologyProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "GynecologyProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GynecologyProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GynecologyProcedure: filters drop a mismatch");

        GynecologyProcedureImporter importer = new GynecologyProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GynecologyProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GynecologyProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GynecologyProcedure: bad row refused");
        Check.that(service.all().size() == 2, "GynecologyProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GynecologyProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "GynecologyProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GynecologyProcedure: no update after delete");
    }
}
