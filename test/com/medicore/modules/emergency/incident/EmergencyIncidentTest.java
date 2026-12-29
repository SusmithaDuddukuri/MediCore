package com.medicore.modules.emergency.incident;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for incident reports. */
public final class EmergencyIncidentTest {
    private EmergencyIncidentTest() { }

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
        EmergencyIncidentService service = new EmergencyIncidentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EmergencyIncident: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EmergencyIncident: empty form rejected field by field");

        EmergencyIncident created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EmergencyIncident: create then find");
        Check.that(EmergencyIncident.decode(created.encode()).equals(created), "EmergencyIncident: encode and decode");
        Check.that(created.toForm().equals(first()), "EmergencyIncident: form round trip");

        EmergencyIncident changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.title().equals("Title 2"),
                "EmergencyIncident: title updated");
        Check.that(changed.occurredOn().equals("2026-03-15"),
                "EmergencyIncident: occurredOn updated");
        Check.that(changed.place().equals("Place 2"),
                "EmergencyIncident: place updated");
        Check.that(changed.severity().equals("Major"),
                "EmergencyIncident: severity updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "EmergencyIncident: reportedBy updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "EmergencyIncident: contactPhone updated");
        Check.that(changed.peopleInvolved().equals("4"),
                "EmergencyIncident: peopleInvolved updated");
        Check.that(changed.description().equals("Description 2"),
                "EmergencyIncident: description updated");
        Check.that(new EmergencyIncidentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EmergencyIncident: survives a reload");

        Check.that(service.search("", "title", "asc", 1).total() == 1, "EmergencyIncident: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EmergencyIncident: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EmergencyIncident: CSV has a header and one row");

        EmergencyIncidentReport report = EmergencyIncidentReport.of(service.all());
        Check.that(report.count() == 1, "EmergencyIncident: report counts rows");
        Check.that(report.severityCounts().get("Major") == 1L,
                "EmergencyIncident: count by severity");
        Check.that(report.peopleInvolvedTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyIncident: total of peopleInvolved");
        Check.that(report.toHtml("/x").contains("Total entries"), "EmergencyIncident: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "Major");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EmergencyIncident: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EmergencyIncident: filters drop a mismatch");

        EmergencyIncidentImporter importer = new EmergencyIncidentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EmergencyIncident: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EmergencyIncident: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EmergencyIncident: bad row refused");
        Check.that(service.all().size() == 2, "EmergencyIncident: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EmergencyIncident: delete");
        Check.that(service.find(created.id()).isEmpty(), "EmergencyIncident: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EmergencyIncident: no update after delete");
    }
}
