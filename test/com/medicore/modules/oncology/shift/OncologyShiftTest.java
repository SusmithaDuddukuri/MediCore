package com.medicore.modules.oncology.shift;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff roster. */
public final class OncologyShiftTest {
    private OncologyShiftTest() { }

    private static Map<String, String> first() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("staffName", "Staff name 1");
        form.put("role", "Nurse");
        form.put("shiftDate", "2026-02-15");
        form.put("shift", "Evening");
        form.put("hours", "3");
        form.put("phone", "9000000001");
        form.put("email", "user1@example.com");
        form.put("remarks", "Remarks 1");
        return form;
    }

    private static Map<String, String> second() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("staffName", "Staff name 2");
        form.put("role", "Technician");
        form.put("shiftDate", "2026-03-15");
        form.put("shift", "Night");
        form.put("hours", "4");
        form.put("phone", "9000000002");
        form.put("email", "user2@example.com");
        form.put("remarks", "Remarks 2");
        return form;
    }

    public static void run(Path dataDir) {
        OncologyShiftService service = new OncologyShiftService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "OncologyShift: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "OncologyShift: empty form rejected field by field");

        OncologyShift created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "OncologyShift: create then find");
        Check.that(OncologyShift.decode(created.encode()).equals(created), "OncologyShift: encode and decode");
        Check.that(created.toForm().equals(first()), "OncologyShift: form round trip");

        OncologyShift changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.staffName().equals("Staff name 2"),
                "OncologyShift: staffName updated");
        Check.that(changed.role().equals("Technician"),
                "OncologyShift: role updated");
        Check.that(changed.shiftDate().equals("2026-03-15"),
                "OncologyShift: shiftDate updated");
        Check.that(changed.shift().equals("Night"),
                "OncologyShift: shift updated");
        Check.that(changed.hours().equals("4"),
                "OncologyShift: hours updated");
        Check.that(changed.phone().equals("9000000002"),
                "OncologyShift: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "OncologyShift: email updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "OncologyShift: remarks updated");
        Check.that(new OncologyShiftService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "OncologyShift: survives a reload");

        Check.that(service.search("", "staffName", "asc", 1).total() == 1, "OncologyShift: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "OncologyShift: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "OncologyShift: CSV has a header and one row");

        OncologyShiftReport report = OncologyShiftReport.of(service.all());
        Check.that(report.count() == 1, "OncologyShift: report counts rows");
        Check.that(report.roleCounts().get("Technician") == 1L,
                "OncologyShift: count by role");
        Check.that(report.shiftCounts().get("Night") == 1L,
                "OncologyShift: count by shift");
        Check.that(report.hoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "OncologyShift: total of hours");
        Check.that(report.toHtml("/x").contains("Total entries"), "OncologyShift: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("role", "Technician");
        filters.put("shift", "Night");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "OncologyShift: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "OncologyShift: filters drop a mismatch");

        OncologyShiftImporter importer = new OncologyShiftImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "OncologyShift: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "OncologyShift: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "OncologyShift: bad row refused");
        Check.that(service.all().size() == 2, "OncologyShift: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "OncologyShift: delete");
        Check.that(service.find(created.id()).isEmpty(), "OncologyShift: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "OncologyShift: no update after delete");
    }
}
