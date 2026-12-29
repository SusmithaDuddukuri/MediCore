package com.medicore.modules.intensivecare.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class IntensiveCareProcedureTest {
    private IntensiveCareProcedureTest() { }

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
        IntensiveCareProcedureService service = new IntensiveCareProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "IntensiveCareProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "IntensiveCareProcedure: empty form rejected field by field");

        IntensiveCareProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "IntensiveCareProcedure: create then find");
        Check.that(IntensiveCareProcedure.decode(created.encode()).equals(created), "IntensiveCareProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "IntensiveCareProcedure: form round trip");

        IntensiveCareProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "IntensiveCareProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "IntensiveCareProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "IntensiveCareProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "IntensiveCareProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "IntensiveCareProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "IntensiveCareProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "IntensiveCareProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "IntensiveCareProcedure: notes updated");
        Check.that(new IntensiveCareProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "IntensiveCareProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "IntensiveCareProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "IntensiveCareProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "IntensiveCareProcedure: CSV has a header and one row");

        IntensiveCareProcedureReport report = IntensiveCareProcedureReport.of(service.all());
        Check.that(report.count() == 1, "IntensiveCareProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "IntensiveCareProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "IntensiveCareProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "IntensiveCareProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "IntensiveCareProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "IntensiveCareProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "IntensiveCareProcedure: filters drop a mismatch");

        IntensiveCareProcedureImporter importer = new IntensiveCareProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "IntensiveCareProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "IntensiveCareProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "IntensiveCareProcedure: bad row refused");
        Check.that(service.all().size() == 2, "IntensiveCareProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "IntensiveCareProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "IntensiveCareProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "IntensiveCareProcedure: no update after delete");
    }
}
