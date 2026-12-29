package com.medicore.modules.otolaryngology.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class OtolaryngologyProcedureTest {
    private OtolaryngologyProcedureTest() { }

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
        OtolaryngologyProcedureService service = new OtolaryngologyProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OtolaryngologyProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OtolaryngologyProcedure: empty form rejected field by field");

        OtolaryngologyProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OtolaryngologyProcedure: create then find");
        Check.that(OtolaryngologyProcedure.decode(created.encode()).equals(created), "OtolaryngologyProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "OtolaryngologyProcedure: form round trip");

        OtolaryngologyProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "OtolaryngologyProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "OtolaryngologyProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "OtolaryngologyProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "OtolaryngologyProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "OtolaryngologyProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "OtolaryngologyProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "OtolaryngologyProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "OtolaryngologyProcedure: notes updated");
        Check.that(new OtolaryngologyProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OtolaryngologyProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "OtolaryngologyProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OtolaryngologyProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OtolaryngologyProcedure: CSV has a header and one row");

        OtolaryngologyProcedureReport report = OtolaryngologyProcedureReport.of(service.all());
        Check.that(report.count() == 1, "OtolaryngologyProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OtolaryngologyProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "OtolaryngologyProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "OtolaryngologyProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "OtolaryngologyProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OtolaryngologyProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OtolaryngologyProcedure: filters drop a mismatch");

        OtolaryngologyProcedureImporter importer = new OtolaryngologyProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OtolaryngologyProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OtolaryngologyProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OtolaryngologyProcedure: bad row refused");
        Check.that(service.all().size() == 2, "OtolaryngologyProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OtolaryngologyProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "OtolaryngologyProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OtolaryngologyProcedure: no update after delete");
    }
}
