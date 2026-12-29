package com.medicore.modules.obstetrics.shift;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff roster. */
public final class ObstetricsShiftTest {
    private ObstetricsShiftTest() { }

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
        ObstetricsShiftService service = new ObstetricsShiftService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "ObstetricsShift: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "ObstetricsShift: empty form rejected field by field");

        ObstetricsShift created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "ObstetricsShift: create then find");
        Check.that(ObstetricsShift.decode(created.encode()).equals(created), "ObstetricsShift: encode and decode");
        Check.that(created.toForm().equals(first()), "ObstetricsShift: form round trip");

        ObstetricsShift changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.staffName().equals("Staff name 2"),
                "ObstetricsShift: staffName updated");
        Check.that(changed.role().equals("Technician"),
                "ObstetricsShift: role updated");
        Check.that(changed.shiftDate().equals("2026-03-15"),
                "ObstetricsShift: shiftDate updated");
        Check.that(changed.shift().equals("Night"),
                "ObstetricsShift: shift updated");
        Check.that(changed.hours().equals("4"),
                "ObstetricsShift: hours updated");
        Check.that(changed.phone().equals("9000000002"),
                "ObstetricsShift: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "ObstetricsShift: email updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "ObstetricsShift: remarks updated");
        Check.that(new ObstetricsShiftService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "ObstetricsShift: survives a reload");

        Check.that(service.search("", "staffName", "asc", 1).total() == 1, "ObstetricsShift: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "ObstetricsShift: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "ObstetricsShift: CSV has a header and one row");

        ObstetricsShiftReport report = ObstetricsShiftReport.of(service.all());
        Check.that(report.count() == 1, "ObstetricsShift: report counts rows");
        Check.that(report.roleCounts().get("Technician") == 1L,
                "ObstetricsShift: count by role");
        Check.that(report.shiftCounts().get("Night") == 1L,
                "ObstetricsShift: count by shift");
        Check.that(report.hoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "ObstetricsShift: total of hours");
        Check.that(report.toHtml("/x").contains("Total entries"), "ObstetricsShift: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("role", "Technician");
        filters.put("shift", "Night");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "ObstetricsShift: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "ObstetricsShift: filters drop a mismatch");

        ObstetricsShiftImporter importer = new ObstetricsShiftImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "ObstetricsShift: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "ObstetricsShift: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "ObstetricsShift: bad row refused");
        Check.that(service.all().size() == 2, "ObstetricsShift: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "ObstetricsShift: delete");
        Check.that(service.find(created.id()).isEmpty(), "ObstetricsShift: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "ObstetricsShift: no update after delete");
    }
}
