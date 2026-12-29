package com.medicore.modules.generalsurgery.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class GeneralSurgeryProcedureTest {
    private GeneralSurgeryProcedureTest() { }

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
        GeneralSurgeryProcedureService service = new GeneralSurgeryProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GeneralSurgeryProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GeneralSurgeryProcedure: empty form rejected field by field");

        GeneralSurgeryProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GeneralSurgeryProcedure: create then find");
        Check.that(GeneralSurgeryProcedure.decode(created.encode()).equals(created), "GeneralSurgeryProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "GeneralSurgeryProcedure: form round trip");

        GeneralSurgeryProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "GeneralSurgeryProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "GeneralSurgeryProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "GeneralSurgeryProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "GeneralSurgeryProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "GeneralSurgeryProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "GeneralSurgeryProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "GeneralSurgeryProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "GeneralSurgeryProcedure: notes updated");
        Check.that(new GeneralSurgeryProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GeneralSurgeryProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "GeneralSurgeryProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GeneralSurgeryProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GeneralSurgeryProcedure: CSV has a header and one row");

        GeneralSurgeryProcedureReport report = GeneralSurgeryProcedureReport.of(service.all());
        Check.that(report.count() == 1, "GeneralSurgeryProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeneralSurgeryProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "GeneralSurgeryProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "GeneralSurgeryProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "GeneralSurgeryProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GeneralSurgeryProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GeneralSurgeryProcedure: filters drop a mismatch");

        GeneralSurgeryProcedureImporter importer = new GeneralSurgeryProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GeneralSurgeryProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GeneralSurgeryProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GeneralSurgeryProcedure: bad row refused");
        Check.that(service.all().size() == 2, "GeneralSurgeryProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GeneralSurgeryProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "GeneralSurgeryProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GeneralSurgeryProcedure: no update after delete");
    }
}
