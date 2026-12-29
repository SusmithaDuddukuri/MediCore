package com.medicore.modules.rheumatology.incident;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for incident reports. */
public final class RheumatologyIncidentTest {
    private RheumatologyIncidentTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("title", "Title 1");
        form.put("occurredOn", "2026-02-15");
        form.put("place", "Place 1");
        form.put("severity", "Moderate");
        form.put("reportedBy", "Reported by 1");
        form.put("contactPhone", "9000000001");
        form.put("peopleInvolved", "3");
        form.put("description", "Description 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("title", "Title 2");
        form.put("occurredOn", "2026-03-15");
        form.put("place", "Place 2");
        form.put("severity", "Major");
        form.put("reportedBy", "Reported by 2");
        form.put("contactPhone", "9000000002");
        form.put("peopleInvolved", "4");
        form.put("description", "Description 2");
        return form;
    }

    public static void run(Path dataDir) {
        RheumatologyIncidentService service = new RheumatologyIncidentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "RheumatologyIncident: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "RheumatologyIncident: empty form rejected field by field");

        RheumatologyIncident created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "RheumatologyIncident: create then find");
        Check.that(RheumatologyIncident.decode(created.encode()).equals(created), "RheumatologyIncident: encode and decode");
        Check.that(created.toForm().equals(first()), "RheumatologyIncident: form round trip");

        RheumatologyIncident changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.title().equals("Title 2"),
                "RheumatologyIncident: title updated");
        Check.that(changed.occurredOn().equals("2026-03-15"),
                "RheumatologyIncident: occurredOn updated");
        Check.that(changed.place().equals("Place 2"),
                "RheumatologyIncident: place updated");
        Check.that(changed.severity().equals("Major"),
                "RheumatologyIncident: severity updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "RheumatologyIncident: reportedBy updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "RheumatologyIncident: contactPhone updated");
        Check.that(changed.peopleInvolved().equals("4"),
                "RheumatologyIncident: peopleInvolved updated");
        Check.that(changed.description().equals("Description 2"),
                "RheumatologyIncident: description updated");
        Check.that(new RheumatologyIncidentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "RheumatologyIncident: survives a reload");

        Check.that(service.search("", "title", "asc", 1).total() == 1, "RheumatologyIncident: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "RheumatologyIncident: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "RheumatologyIncident: CSV has a header and one row");

        RheumatologyIncidentReport report = RheumatologyIncidentReport.of(service.all());
        Check.that(report.count() == 1, "RheumatologyIncident: report counts rows");
        Check.that(report.severityCounts().get("Major") == 1L,
                "RheumatologyIncident: count by severity");
        Check.that(report.peopleInvolvedTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "RheumatologyIncident: total of peopleInvolved");
        Check.that(report.toHtml("/x").contains("Total entries"), "RheumatologyIncident: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "Major");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "RheumatologyIncident: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "RheumatologyIncident: filters drop a mismatch");

        RheumatologyIncidentImporter importer = new RheumatologyIncidentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "RheumatologyIncident: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "RheumatologyIncident: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "RheumatologyIncident: bad row refused");
        Check.that(service.all().size() == 2, "RheumatologyIncident: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "RheumatologyIncident: delete");
        Check.that(service.find(created.id()).isEmpty(), "RheumatologyIncident: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "RheumatologyIncident: no update after delete");
    }
}
