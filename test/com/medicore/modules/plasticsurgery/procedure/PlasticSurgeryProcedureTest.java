package com.medicore.modules.plasticsurgery.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class PlasticSurgeryProcedureTest {
    private PlasticSurgeryProcedureTest() { }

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
        PlasticSurgeryProcedureService service = new PlasticSurgeryProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PlasticSurgeryProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PlasticSurgeryProcedure: empty form rejected field by field");

        PlasticSurgeryProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PlasticSurgeryProcedure: create then find");
        Check.that(PlasticSurgeryProcedure.decode(created.encode()).equals(created), "PlasticSurgeryProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "PlasticSurgeryProcedure: form round trip");

        PlasticSurgeryProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PlasticSurgeryProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "PlasticSurgeryProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "PlasticSurgeryProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "PlasticSurgeryProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "PlasticSurgeryProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "PlasticSurgeryProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "PlasticSurgeryProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PlasticSurgeryProcedure: notes updated");
        Check.that(new PlasticSurgeryProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PlasticSurgeryProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PlasticSurgeryProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PlasticSurgeryProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PlasticSurgeryProcedure: CSV has a header and one row");

        PlasticSurgeryProcedureReport report = PlasticSurgeryProcedureReport.of(service.all());
        Check.that(report.count() == 1, "PlasticSurgeryProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PlasticSurgeryProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PlasticSurgeryProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "PlasticSurgeryProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "PlasticSurgeryProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PlasticSurgeryProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PlasticSurgeryProcedure: filters drop a mismatch");

        PlasticSurgeryProcedureImporter importer = new PlasticSurgeryProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PlasticSurgeryProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PlasticSurgeryProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PlasticSurgeryProcedure: bad row refused");
        Check.that(service.all().size() == 2, "PlasticSurgeryProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PlasticSurgeryProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "PlasticSurgeryProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PlasticSurgeryProcedure: no update after delete");
    }
}
