package com.medicore.modules.urology.shift;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff roster. */
public final class UrologyShiftTest {
    private UrologyShiftTest() { }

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
        UrologyShiftService service = new UrologyShiftService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "UrologyShift: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "UrologyShift: empty form rejected field by field");

        UrologyShift created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "UrologyShift: create then find");
        Check.that(UrologyShift.decode(created.encode()).equals(created), "UrologyShift: encode and decode");
        Check.that(created.toForm().equals(first()), "UrologyShift: form round trip");

        UrologyShift changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.staffName().equals("Staff name 2"),
                "UrologyShift: staffName updated");
        Check.that(changed.role().equals("Technician"),
                "UrologyShift: role updated");
        Check.that(changed.shiftDate().equals("2026-03-15"),
                "UrologyShift: shiftDate updated");
        Check.that(changed.shift().equals("Night"),
                "UrologyShift: shift updated");
        Check.that(changed.hours().equals("4"),
                "UrologyShift: hours updated");
        Check.that(changed.phone().equals("9000000002"),
                "UrologyShift: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "UrologyShift: email updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "UrologyShift: remarks updated");
        Check.that(new UrologyShiftService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "UrologyShift: survives a reload");

        Check.that(service.search("", "staffName", "asc", 1).total() == 1, "UrologyShift: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "UrologyShift: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "UrologyShift: CSV has a header and one row");

        UrologyShiftReport report = UrologyShiftReport.of(service.all());
        Check.that(report.count() == 1, "UrologyShift: report counts rows");
        Check.that(report.roleCounts().get("Technician") == 1L,
                "UrologyShift: count by role");
        Check.that(report.shiftCounts().get("Night") == 1L,
                "UrologyShift: count by shift");
        Check.that(report.hoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "UrologyShift: total of hours");
        Check.that(report.toHtml("/x").contains("Total entries"), "UrologyShift: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("role", "Technician");
        filters.put("shift", "Night");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "UrologyShift: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "UrologyShift: filters drop a mismatch");

        UrologyShiftImporter importer = new UrologyShiftImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "UrologyShift: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "UrologyShift: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "UrologyShift: bad row refused");
        Check.that(service.all().size() == 2, "UrologyShift: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "UrologyShift: delete");
        Check.that(service.find(created.id()).isEmpty(), "UrologyShift: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "UrologyShift: no update after delete");
    }
}
