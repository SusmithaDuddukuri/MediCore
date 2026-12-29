package com.medicore.modules.hematology.shift;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff roster. */
public final class HematologyShiftTest {
    private HematologyShiftTest() { }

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
        HematologyShiftService service = new HematologyShiftService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "HematologyShift: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "HematologyShift: empty form rejected field by field");

        HematologyShift created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "HematologyShift: create then find");
        Check.that(HematologyShift.decode(created.encode()).equals(created), "HematologyShift: encode and decode");
        Check.that(created.toForm().equals(first()), "HematologyShift: form round trip");

        HematologyShift changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.staffName().equals("Staff name 2"),
                "HematologyShift: staffName updated");
        Check.that(changed.role().equals("Technician"),
                "HematologyShift: role updated");
        Check.that(changed.shiftDate().equals("2026-03-15"),
                "HematologyShift: shiftDate updated");
        Check.that(changed.shift().equals("Night"),
                "HematologyShift: shift updated");
        Check.that(changed.hours().equals("4"),
                "HematologyShift: hours updated");
        Check.that(changed.phone().equals("9000000002"),
                "HematologyShift: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "HematologyShift: email updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "HematologyShift: remarks updated");
        Check.that(new HematologyShiftService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "HematologyShift: survives a reload");

        Check.that(service.search("", "staffName", "asc", 1).total() == 1, "HematologyShift: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "HematologyShift: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "HematologyShift: CSV has a header and one row");

        HematologyShiftReport report = HematologyShiftReport.of(service.all());
        Check.that(report.count() == 1, "HematologyShift: report counts rows");
        Check.that(report.roleCounts().get("Technician") == 1L,
                "HematologyShift: count by role");
        Check.that(report.shiftCounts().get("Night") == 1L,
                "HematologyShift: count by shift");
        Check.that(report.hoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "HematologyShift: total of hours");
        Check.that(report.toHtml("/x").contains("Total entries"), "HematologyShift: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("role", "Technician");
        filters.put("shift", "Night");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "HematologyShift: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "HematologyShift: filters drop a mismatch");

        HematologyShiftImporter importer = new HematologyShiftImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "HematologyShift: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "HematologyShift: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "HematologyShift: bad row refused");
        Check.that(service.all().size() == 2, "HematologyShift: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "HematologyShift: delete");
        Check.that(service.find(created.id()).isEmpty(), "HematologyShift: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "HematologyShift: no update after delete");
    }
}
