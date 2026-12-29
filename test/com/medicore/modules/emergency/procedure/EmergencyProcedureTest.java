package com.medicore.modules.emergency.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class EmergencyProcedureTest {
    private EmergencyProcedureTest() { }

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
        EmergencyProcedureService service = new EmergencyProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EmergencyProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EmergencyProcedure: empty form rejected field by field");

        EmergencyProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EmergencyProcedure: create then find");
        Check.that(EmergencyProcedure.decode(created.encode()).equals(created), "EmergencyProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "EmergencyProcedure: form round trip");

        EmergencyProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "EmergencyProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "EmergencyProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "EmergencyProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "EmergencyProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "EmergencyProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "EmergencyProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "EmergencyProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "EmergencyProcedure: notes updated");
        Check.that(new EmergencyProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EmergencyProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "EmergencyProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EmergencyProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EmergencyProcedure: CSV has a header and one row");

        EmergencyProcedureReport report = EmergencyProcedureReport.of(service.all());
        Check.that(report.count() == 1, "EmergencyProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "EmergencyProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "EmergencyProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "EmergencyProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EmergencyProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EmergencyProcedure: filters drop a mismatch");

        EmergencyProcedureImporter importer = new EmergencyProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EmergencyProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EmergencyProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EmergencyProcedure: bad row refused");
        Check.that(service.all().size() == 2, "EmergencyProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EmergencyProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "EmergencyProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EmergencyProcedure: no update after delete");
    }
}
