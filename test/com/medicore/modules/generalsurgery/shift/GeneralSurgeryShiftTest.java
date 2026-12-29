package com.medicore.modules.generalsurgery.shift;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff roster. */
public final class GeneralSurgeryShiftTest {
    private GeneralSurgeryShiftTest() { }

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
        GeneralSurgeryShiftService service = new GeneralSurgeryShiftService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "GeneralSurgeryShift: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "GeneralSurgeryShift: empty form rejected field by field");

        GeneralSurgeryShift created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "GeneralSurgeryShift: create then find");
        Check.that(GeneralSurgeryShift.decode(created.encode()).equals(created), "GeneralSurgeryShift: encode and decode");
        Check.that(created.toForm().equals(first()), "GeneralSurgeryShift: form round trip");

        GeneralSurgeryShift changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.staffName().equals("Staff name 2"),
                "GeneralSurgeryShift: staffName updated");
        Check.that(changed.role().equals("Technician"),
                "GeneralSurgeryShift: role updated");
        Check.that(changed.shiftDate().equals("2026-03-15"),
                "GeneralSurgeryShift: shiftDate updated");
        Check.that(changed.shift().equals("Night"),
                "GeneralSurgeryShift: shift updated");
        Check.that(changed.hours().equals("4"),
                "GeneralSurgeryShift: hours updated");
        Check.that(changed.phone().equals("9000000002"),
                "GeneralSurgeryShift: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "GeneralSurgeryShift: email updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "GeneralSurgeryShift: remarks updated");
        Check.that(new GeneralSurgeryShiftService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "GeneralSurgeryShift: survives a reload");

        Check.that(service.search("", "staffName", "asc", 1).total() == 1, "GeneralSurgeryShift: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "GeneralSurgeryShift: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "GeneralSurgeryShift: CSV has a header and one row");

        GeneralSurgeryShiftReport report = GeneralSurgeryShiftReport.of(service.all());
        Check.that(report.count() == 1, "GeneralSurgeryShift: report counts rows");
        Check.that(report.roleCounts().get("Technician") == 1L,
                "GeneralSurgeryShift: count by role");
        Check.that(report.shiftCounts().get("Night") == 1L,
                "GeneralSurgeryShift: count by shift");
        Check.that(report.hoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "GeneralSurgeryShift: total of hours");
        Check.that(report.toHtml("/x").contains("Total entries"), "GeneralSurgeryShift: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("role", "Technician");
        filters.put("shift", "Night");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "GeneralSurgeryShift: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "GeneralSurgeryShift: filters drop a mismatch");

        GeneralSurgeryShiftImporter importer = new GeneralSurgeryShiftImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "GeneralSurgeryShift: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "GeneralSurgeryShift: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "GeneralSurgeryShift: bad row refused");
        Check.that(service.all().size() == 2, "GeneralSurgeryShift: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "GeneralSurgeryShift: delete");
        Check.that(service.find(created.id()).isEmpty(), "GeneralSurgeryShift: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "GeneralSurgeryShift: no update after delete");
    }
}
