package com.medicore.modules.pulmonology.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class PulmonologyProcedureTest {
    private PulmonologyProcedureTest() { }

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
        PulmonologyProcedureService service = new PulmonologyProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PulmonologyProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PulmonologyProcedure: empty form rejected field by field");

        PulmonologyProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PulmonologyProcedure: create then find");
        Check.that(PulmonologyProcedure.decode(created.encode()).equals(created), "PulmonologyProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "PulmonologyProcedure: form round trip");

        PulmonologyProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PulmonologyProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "PulmonologyProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "PulmonologyProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "PulmonologyProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "PulmonologyProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "PulmonologyProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "PulmonologyProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PulmonologyProcedure: notes updated");
        Check.that(new PulmonologyProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PulmonologyProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PulmonologyProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PulmonologyProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PulmonologyProcedure: CSV has a header and one row");

        PulmonologyProcedureReport report = PulmonologyProcedureReport.of(service.all());
        Check.that(report.count() == 1, "PulmonologyProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PulmonologyProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PulmonologyProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "PulmonologyProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "PulmonologyProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PulmonologyProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PulmonologyProcedure: filters drop a mismatch");

        PulmonologyProcedureImporter importer = new PulmonologyProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PulmonologyProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PulmonologyProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PulmonologyProcedure: bad row refused");
        Check.that(service.all().size() == 2, "PulmonologyProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PulmonologyProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "PulmonologyProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PulmonologyProcedure: no update after delete");
    }
}
