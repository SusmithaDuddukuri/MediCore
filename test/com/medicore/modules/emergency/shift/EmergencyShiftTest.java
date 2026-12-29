package com.medicore.modules.emergency.shift;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff roster. */
public final class EmergencyShiftTest {
    private EmergencyShiftTest() { }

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
        EmergencyShiftService service = new EmergencyShiftService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "EmergencyShift: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "EmergencyShift: empty form rejected field by field");

        EmergencyShift created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "EmergencyShift: create then find");
        Check.that(EmergencyShift.decode(created.encode()).equals(created), "EmergencyShift: encode and decode");
        Check.that(created.toForm().equals(first()), "EmergencyShift: form round trip");

        EmergencyShift changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.staffName().equals("Staff name 2"),
                "EmergencyShift: staffName updated");
        Check.that(changed.role().equals("Technician"),
                "EmergencyShift: role updated");
        Check.that(changed.shiftDate().equals("2026-03-15"),
                "EmergencyShift: shiftDate updated");
        Check.that(changed.shift().equals("Night"),
                "EmergencyShift: shift updated");
        Check.that(changed.hours().equals("4"),
                "EmergencyShift: hours updated");
        Check.that(changed.phone().equals("9000000002"),
                "EmergencyShift: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "EmergencyShift: email updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "EmergencyShift: remarks updated");
        Check.that(new EmergencyShiftService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "EmergencyShift: survives a reload");

        Check.that(service.search("", "staffName", "asc", 1).total() == 1, "EmergencyShift: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "EmergencyShift: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "EmergencyShift: CSV has a header and one row");

        EmergencyShiftReport report = EmergencyShiftReport.of(service.all());
        Check.that(report.count() == 1, "EmergencyShift: report counts rows");
        Check.that(report.roleCounts().get("Technician") == 1L,
                "EmergencyShift: count by role");
        Check.that(report.shiftCounts().get("Night") == 1L,
                "EmergencyShift: count by shift");
        Check.that(report.hoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "EmergencyShift: total of hours");
        Check.that(report.toHtml("/x").contains("Total entries"), "EmergencyShift: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("role", "Technician");
        filters.put("shift", "Night");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "EmergencyShift: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "EmergencyShift: filters drop a mismatch");

        EmergencyShiftImporter importer = new EmergencyShiftImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "EmergencyShift: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "EmergencyShift: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "EmergencyShift: bad row refused");
        Check.that(service.all().size() == 2, "EmergencyShift: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "EmergencyShift: delete");
        Check.that(service.find(created.id()).isEmpty(), "EmergencyShift: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "EmergencyShift: no update after delete");
    }
}
