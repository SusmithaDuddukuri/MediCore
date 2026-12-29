package com.medicore.modules.orthopedics.incident;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for incident reports. */
public final class OrthopedicsIncidentTest {
    private OrthopedicsIncidentTest() { }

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
        OrthopedicsIncidentService service = new OrthopedicsIncidentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OrthopedicsIncident: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OrthopedicsIncident: empty form rejected field by field");

        OrthopedicsIncident created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OrthopedicsIncident: create then find");
        Check.that(OrthopedicsIncident.decode(created.encode()).equals(created), "OrthopedicsIncident: encode and decode");
        Check.that(created.toForm().equals(first()), "OrthopedicsIncident: form round trip");

        OrthopedicsIncident changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.title().equals("Title 2"),
                "OrthopedicsIncident: title updated");
        Check.that(changed.occurredOn().equals("2026-03-15"),
                "OrthopedicsIncident: occurredOn updated");
        Check.that(changed.place().equals("Place 2"),
                "OrthopedicsIncident: place updated");
        Check.that(changed.severity().equals("Major"),
                "OrthopedicsIncident: severity updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "OrthopedicsIncident: reportedBy updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "OrthopedicsIncident: contactPhone updated");
        Check.that(changed.peopleInvolved().equals("4"),
                "OrthopedicsIncident: peopleInvolved updated");
        Check.that(changed.description().equals("Description 2"),
                "OrthopedicsIncident: description updated");
        Check.that(new OrthopedicsIncidentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OrthopedicsIncident: survives a reload");

        Check.that(service.search("", "title", "asc", 1).total() == 1, "OrthopedicsIncident: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OrthopedicsIncident: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OrthopedicsIncident: CSV has a header and one row");

        OrthopedicsIncidentReport report = OrthopedicsIncidentReport.of(service.all());
        Check.that(report.count() == 1, "OrthopedicsIncident: report counts rows");
        Check.that(report.severityCounts().get("Major") == 1L,
                "OrthopedicsIncident: count by severity");
        Check.that(report.peopleInvolvedTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OrthopedicsIncident: total of peopleInvolved");
        Check.that(report.toHtml("/x").contains("Total entries"), "OrthopedicsIncident: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "Major");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OrthopedicsIncident: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OrthopedicsIncident: filters drop a mismatch");

        OrthopedicsIncidentImporter importer = new OrthopedicsIncidentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OrthopedicsIncident: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OrthopedicsIncident: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OrthopedicsIncident: bad row refused");
        Check.that(service.all().size() == 2, "OrthopedicsIncident: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OrthopedicsIncident: delete");
        Check.that(service.find(created.id()).isEmpty(), "OrthopedicsIncident: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OrthopedicsIncident: no update after delete");
    }
}
