package com.medicore.modules.urology.incident;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for incident reports. */
public final class UrologyIncidentTest {
    private UrologyIncidentTest() { }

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
        UrologyIncidentService service = new UrologyIncidentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "UrologyIncident: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "UrologyIncident: empty form rejected field by field");

        UrologyIncident created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "UrologyIncident: create then find");
        Check.that(UrologyIncident.decode(created.encode()).equals(created), "UrologyIncident: encode and decode");
        Check.that(created.toForm().equals(first()), "UrologyIncident: form round trip");

        UrologyIncident changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.title().equals("Title 2"),
                "UrologyIncident: title updated");
        Check.that(changed.occurredOn().equals("2026-03-15"),
                "UrologyIncident: occurredOn updated");
        Check.that(changed.place().equals("Place 2"),
                "UrologyIncident: place updated");
        Check.that(changed.severity().equals("Major"),
                "UrologyIncident: severity updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "UrologyIncident: reportedBy updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "UrologyIncident: contactPhone updated");
        Check.that(changed.peopleInvolved().equals("4"),
                "UrologyIncident: peopleInvolved updated");
        Check.that(changed.description().equals("Description 2"),
                "UrologyIncident: description updated");
        Check.that(new UrologyIncidentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "UrologyIncident: survives a reload");

        Check.that(service.search("", "title", "asc", 1).total() == 1, "UrologyIncident: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "UrologyIncident: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "UrologyIncident: CSV has a header and one row");

        UrologyIncidentReport report = UrologyIncidentReport.of(service.all());
        Check.that(report.count() == 1, "UrologyIncident: report counts rows");
        Check.that(report.severityCounts().get("Major") == 1L,
                "UrologyIncident: count by severity");
        Check.that(report.peopleInvolvedTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "UrologyIncident: total of peopleInvolved");
        Check.that(report.toHtml("/x").contains("Total entries"), "UrologyIncident: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "Major");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "UrologyIncident: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "UrologyIncident: filters drop a mismatch");

        UrologyIncidentImporter importer = new UrologyIncidentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "UrologyIncident: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "UrologyIncident: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "UrologyIncident: bad row refused");
        Check.that(service.all().size() == 2, "UrologyIncident: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "UrologyIncident: delete");
        Check.that(service.find(created.id()).isEmpty(), "UrologyIncident: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "UrologyIncident: no update after delete");
    }
}
