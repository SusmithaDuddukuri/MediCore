package com.medicore.modules.immunology.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class ImmunologyProcedureTest {
    private ImmunologyProcedureTest() { }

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
        ImmunologyProcedureService service = new ImmunologyProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ImmunologyProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ImmunologyProcedure: empty form rejected field by field");

        ImmunologyProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ImmunologyProcedure: create then find");
        Check.that(ImmunologyProcedure.decode(created.encode()).equals(created), "ImmunologyProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "ImmunologyProcedure: form round trip");

        ImmunologyProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "ImmunologyProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "ImmunologyProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "ImmunologyProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "ImmunologyProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "ImmunologyProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "ImmunologyProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "ImmunologyProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "ImmunologyProcedure: notes updated");
        Check.that(new ImmunologyProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ImmunologyProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "ImmunologyProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ImmunologyProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ImmunologyProcedure: CSV has a header and one row");

        ImmunologyProcedureReport report = ImmunologyProcedureReport.of(service.all());
        Check.that(report.count() == 1, "ImmunologyProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ImmunologyProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "ImmunologyProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "ImmunologyProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "ImmunologyProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ImmunologyProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ImmunologyProcedure: filters drop a mismatch");

        ImmunologyProcedureImporter importer = new ImmunologyProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ImmunologyProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ImmunologyProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ImmunologyProcedure: bad row refused");
        Check.that(service.all().size() == 2, "ImmunologyProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ImmunologyProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "ImmunologyProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ImmunologyProcedure: no update after delete");
    }
}
