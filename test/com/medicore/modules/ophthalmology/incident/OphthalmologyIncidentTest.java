package com.medicore.modules.ophthalmology.incident;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for incident reports. */
public final class OphthalmologyIncidentTest {
    private OphthalmologyIncidentTest() { }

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
        OphthalmologyIncidentService service = new OphthalmologyIncidentService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OphthalmologyIncident: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OphthalmologyIncident: empty form rejected field by field");

        OphthalmologyIncident created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OphthalmologyIncident: create then find");
        Check.that(OphthalmologyIncident.decode(created.encode()).equals(created), "OphthalmologyIncident: encode and decode");
        Check.that(created.toForm().equals(first()), "OphthalmologyIncident: form round trip");

        OphthalmologyIncident changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.title().equals("Title 2"),
                "OphthalmologyIncident: title updated");
        Check.that(changed.occurredOn().equals("2026-03-15"),
                "OphthalmologyIncident: occurredOn updated");
        Check.that(changed.place().equals("Place 2"),
                "OphthalmologyIncident: place updated");
        Check.that(changed.severity().equals("Major"),
                "OphthalmologyIncident: severity updated");
        Check.that(changed.reportedBy().equals("Reported by 2"),
                "OphthalmologyIncident: reportedBy updated");
        Check.that(changed.contactPhone().equals("9000000002"),
                "OphthalmologyIncident: contactPhone updated");
        Check.that(changed.peopleInvolved().equals("4"),
                "OphthalmologyIncident: peopleInvolved updated");
        Check.that(changed.description().equals("Description 2"),
                "OphthalmologyIncident: description updated");
        Check.that(new OphthalmologyIncidentService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OphthalmologyIncident: survives a reload");

        Check.that(service.search("", "title", "asc", 1).total() == 1, "OphthalmologyIncident: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OphthalmologyIncident: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OphthalmologyIncident: CSV has a header and one row");

        OphthalmologyIncidentReport report = OphthalmologyIncidentReport.of(service.all());
        Check.that(report.count() == 1, "OphthalmologyIncident: report counts rows");
        Check.that(report.severityCounts().get("Major") == 1L,
                "OphthalmologyIncident: count by severity");
        Check.that(report.peopleInvolvedTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OphthalmologyIncident: total of peopleInvolved");
        Check.that(report.toHtml("/x").contains("Total entries"), "OphthalmologyIncident: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("severity", "Major");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OphthalmologyIncident: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OphthalmologyIncident: filters drop a mismatch");

        OphthalmologyIncidentImporter importer = new OphthalmologyIncidentImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OphthalmologyIncident: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OphthalmologyIncident: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OphthalmologyIncident: bad row refused");
        Check.that(service.all().size() == 2, "OphthalmologyIncident: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OphthalmologyIncident: delete");
        Check.that(service.find(created.id()).isEmpty(), "OphthalmologyIncident: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OphthalmologyIncident: no update after delete");
    }
}
