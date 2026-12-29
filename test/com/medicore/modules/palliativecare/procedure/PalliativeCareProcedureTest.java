package com.medicore.modules.palliativecare.procedure;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for procedures. */
public final class PalliativeCareProcedureTest {
    private PalliativeCareProcedureTest() { }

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
        PalliativeCareProcedureService service = new PalliativeCareProcedureService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "PalliativeCareProcedure: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "PalliativeCareProcedure: empty form rejected field by field");

        PalliativeCareProcedure created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "PalliativeCareProcedure: create then find");
        Check.that(PalliativeCareProcedure.decode(created.encode()).equals(created), "PalliativeCareProcedure: encode and decode");
        Check.that(created.toForm().equals(first()), "PalliativeCareProcedure: form round trip");

        PalliativeCareProcedure changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.patientName().equals("Patient name 2"),
                "PalliativeCareProcedure: patientName updated");
        Check.that(changed.procedureName().equals("Procedure name 2"),
                "PalliativeCareProcedure: procedureName updated");
        Check.that(changed.scheduledOn().equals("2026-03-15"),
                "PalliativeCareProcedure: scheduledOn updated");
        Check.that(changed.surgeon().equals("Surgeon 2"),
                "PalliativeCareProcedure: surgeon updated");
        Check.that(changed.theatre().equals("4"),
                "PalliativeCareProcedure: theatre updated");
        Check.that(changed.estimate().equals("102.50"),
                "PalliativeCareProcedure: estimate updated");
        Check.that(changed.consent().equals("Refused"),
                "PalliativeCareProcedure: consent updated");
        Check.that(changed.notes().equals("Notes 2"),
                "PalliativeCareProcedure: notes updated");
        Check.that(new PalliativeCareProcedureService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "PalliativeCareProcedure: survives a reload");

        Check.that(service.search("", "patientName", "asc", 1).total() == 1, "PalliativeCareProcedure: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "PalliativeCareProcedure: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "PalliativeCareProcedure: CSV has a header and one row");

        PalliativeCareProcedureReport report = PalliativeCareProcedureReport.of(service.all());
        Check.that(report.count() == 1, "PalliativeCareProcedure: report counts rows");
        Check.that(report.theatreTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "PalliativeCareProcedure: total of theatre");
        Check.that(report.estimateTotal().compareTo(new java.math.BigDecimal("102.50")) == 0,
                "PalliativeCareProcedure: total of estimate");
        Check.that(report.consentCounts().get("Refused") == 1L,
                "PalliativeCareProcedure: count by consent");
        Check.that(report.toHtml("/x").contains("Total entries"), "PalliativeCareProcedure: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("consent", "Refused");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "PalliativeCareProcedure: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "PalliativeCareProcedure: filters drop a mismatch");

        PalliativeCareProcedureImporter importer = new PalliativeCareProcedureImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "PalliativeCareProcedure: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "PalliativeCareProcedure: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "PalliativeCareProcedure: bad row refused");
        Check.that(service.all().size() == 2, "PalliativeCareProcedure: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "PalliativeCareProcedure: delete");
        Check.that(service.find(created.id()).isEmpty(), "PalliativeCareProcedure: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "PalliativeCareProcedure: no update after delete");
    }
}
