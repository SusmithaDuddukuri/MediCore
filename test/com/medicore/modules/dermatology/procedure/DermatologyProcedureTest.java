package com.medicore.modules.dermatology.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class DermatologyProcedureTest {
    private DermatologyProcedureTest() { }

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
        DermatologyProcedureService service = new DermatologyProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "DermatologyProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "DermatologyProcedure: empty form rejected field by field");

        DermatologyProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "DermatologyProcedure: create then find");
        Check.that(DermatologyProcedure.decode(created.encode()).equals(created), "DermatologyProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "DermatologyProcedure: form round trip");

        DermatologyProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "DermatologyProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "DermatologyProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "DermatologyProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "DermatologyProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "DermatologyProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "DermatologyProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "DermatologyProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "DermatologyProcedure: notes updated");
        Check.that(new DermatologyProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "DermatologyProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "DermatologyProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "DermatologyProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "DermatologyProcedure: CSV has a header and one row");

        DermatologyProcedureReport report = DermatologyProcedureReport.of(service.all());
        Check.that(report.count() == 1, "DermatologyProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "DermatologyProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "DermatologyProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "DermatologyProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "DermatologyProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "DermatologyProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "DermatologyProcedure: filters drop a mismatch");

        DermatologyProcedureImporter importer = new DermatologyProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "DermatologyProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "DermatologyProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "DermatologyProcedure: bad row refused");
        Check.that(service.all().size() == 2, "DermatologyProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "DermatologyProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "DermatologyProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "DermatologyProcedure: no update after delete");
    }
}
