package com.medicore.modules.dentistry.shift;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff roster. */
public final class DentistryShiftTest {
    private DentistryShiftTest() { }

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
        DentistryShiftService service = new DentistryShiftService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "DentistryShift: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "DentistryShift: empty form rejected field by field");

        DentistryShift created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "DentistryShift: create then find");
        Check.that(DentistryShift.decode(created.encode()).equals(created), "DentistryShift: encode and decode");
        Check.that(created.toForm().equals(first()), "DentistryShift: form round trip");

        DentistryShift changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.staffName().equals("Staff name 2"),
                "DentistryShift: staffName updated");
        Check.that(changed.role().equals("Technician"),
                "DentistryShift: role updated");
        Check.that(changed.shiftDate().equals("2026-03-15"),
                "DentistryShift: shiftDate updated");
        Check.that(changed.shift().equals("Night"),
                "DentistryShift: shift updated");
        Check.that(changed.hours().equals("4"),
                "DentistryShift: hours updated");
        Check.that(changed.phone().equals("9000000002"),
                "DentistryShift: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "DentistryShift: email updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "DentistryShift: remarks updated");
        Check.that(new DentistryShiftService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "DentistryShift: survives a reload");

        Check.that(service.search("", "staffName", "asc", 1).total() == 1, "DentistryShift: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "DentistryShift: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "DentistryShift: CSV has a header and one row");

        DentistryShiftReport report = DentistryShiftReport.of(service.all());
        Check.that(report.count() == 1, "DentistryShift: report counts rows");
        Check.that(report.roleCounts().get("Technician") == 1L,
                "DentistryShift: count by role");
        Check.that(report.shiftCounts().get("Night") == 1L,
                "DentistryShift: count by shift");
        Check.that(report.hoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "DentistryShift: total of hours");
        Check.that(report.toHtml("/x").contains("Total entries"), "DentistryShift: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("role", "Technician");
        filters.put("shift", "Night");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "DentistryShift: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "DentistryShift: filters drop a mismatch");

        DentistryShiftImporter importer = new DentistryShiftImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "DentistryShift: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "DentistryShift: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "DentistryShift: bad row refused");
        Check.that(service.all().size() == 2, "DentistryShift: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "DentistryShift: delete");
        Check.that(service.find(created.id()).isEmpty(), "DentistryShift: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "DentistryShift: no update after delete");
    }
}
