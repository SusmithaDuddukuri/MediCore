package com.medicore.modules.hematology.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class HematologyProcedureTest {
    private HematologyProcedureTest() { }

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
        HematologyProcedureService service = new HematologyProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "HematologyProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "HematologyProcedure: empty form rejected field by field");

        HematologyProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "HematologyProcedure: create then find");
        Check.that(HematologyProcedure.decode(created.encode()).equals(created), "HematologyProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "HematologyProcedure: form round trip");

        HematologyProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "HematologyProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "HematologyProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "HematologyProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "HematologyProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "HematologyProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "HematologyProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "HematologyProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "HematologyProcedure: notes updated");
        Check.that(new HematologyProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "HematologyProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "HematologyProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "HematologyProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "HematologyProcedure: CSV has a header and one row");

        HematologyProcedureReport report = HematologyProcedureReport.of(service.all());
        Check.that(report.count() == 1, "HematologyProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "HematologyProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "HematologyProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "HematologyProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "HematologyProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "HematologyProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "HematologyProcedure: filters drop a mismatch");

        HematologyProcedureImporter importer = new HematologyProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "HematologyProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "HematologyProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "HematologyProcedure: bad row refused");
        Check.that(service.all().size() == 2, "HematologyProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "HematologyProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "HematologyProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "HematologyProcedure: no update after delete");
    }
}
