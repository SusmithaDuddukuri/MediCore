package com.medicore.modules.obstetrics.incident;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for incident reports. */
public final class ObstetricsIncidentTest {
    private ObstetricsIncidentTest() { }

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
        ObstetricsIncidentService service = new ObstetricsIncidentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ObstetricsIncident: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ObstetricsIncident: empty form rejected field by field");

        ObstetricsIncident created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ObstetricsIncident: create then find");
        Check.that(ObstetricsIncident.decode(created.encode()).equals(created), "ObstetricsIncident: encode and decode");
        Check.that(created.toForm().equals(first()), "ObstetricsIncident: form round trip");

        ObstetricsIncident changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.title().equals("Title 2"),
                "ObstetricsIncident: title updated");
        Check.that(changed.occurredOn().equals("2026-03-15"),
                "ObstetricsIncident: occurredOn updated");
        Check.that(changed.place().equals("Place 2"),
                "ObstetricsIncident: place updated");
        Check.that(changed.severity().equals("Major"),
                "ObstetricsIncident: severity updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "ObstetricsIncident: reportedBy updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "ObstetricsIncident: contactPhone updated");
        Check.that(changed.peopleInvolved().equals("4"),
                "ObstetricsIncident: peopleInvolved updated");
        Check.that(changed.description().equals("Description 2"),
                "ObstetricsIncident: description updated");
        Check.that(new ObstetricsIncidentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ObstetricsIncident: survives a reload");

        Check.that(service.search("", "title", "asc", 1).total() == 1, "ObstetricsIncident: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ObstetricsIncident: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ObstetricsIncident: CSV has a header and one row");

        ObstetricsIncidentReport report = ObstetricsIncidentReport.of(service.all());
        Check.that(report.count() == 1, "ObstetricsIncident: report counts rows");
        Check.that(report.severityCounts().get("Major") == 1L,
                "ObstetricsIncident: count by severity");
        Check.that(report.peopleInvolvedTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ObstetricsIncident: total of peopleInvolved");
        Check.that(report.toHtml("/x").contains("Total entries"), "ObstetricsIncident: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "Major");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ObstetricsIncident: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ObstetricsIncident: filters drop a mismatch");

        ObstetricsIncidentImporter importer = new ObstetricsIncidentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ObstetricsIncident: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ObstetricsIncident: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ObstetricsIncident: bad row refused");
        Check.that(service.all().size() == 2, "ObstetricsIncident: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ObstetricsIncident: delete");
        Check.that(service.find(created.id()).isEmpty(), "ObstetricsIncident: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ObstetricsIncident: no update after delete");
    }
}
