package com.medicore.modules.neurosurgery.shift;

import com.medicore.Check;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create, read, search, update, delete and reload checks for staff roster. */
public final class NeurosurgeryShiftTest {
    private NeurosurgeryShiftTest() { }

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
        NeurosurgeryShiftService service = new NeurosurgeryShiftService(dataDir);
        Check.that(service.validate(first()).isEmpty(), "NeurosurgeryShift: valid input accepted");
        Check.that(service.validate(Map.of()).size() == 8, "NeurosurgeryShift: empty form rejected field by field");

        NeurosurgeryShift created = service.create(first());
        Check.that(service.find(created.id()).orElseThrow().equals(created), "NeurosurgeryShift: create then find");
        Check.that(NeurosurgeryShift.decode(created.encode()).equals(created), "NeurosurgeryShift: encode and decode");
        Check.that(created.toForm().equals(first()), "NeurosurgeryShift: form round trip");

        NeurosurgeryShift changed = service.update(created.id(), second()).orElseThrow();
        Check.that(changed.staffName().equals("Staff name 2"),
                "NeurosurgeryShift: staffName updated");
        Check.that(changed.role().equals("Technician"),
                "NeurosurgeryShift: role updated");
        Check.that(changed.shiftDate().equals("2026-03-15"),
                "NeurosurgeryShift: shiftDate updated");
        Check.that(changed.shift().equals("Night"),
                "NeurosurgeryShift: shift updated");
        Check.that(changed.hours().equals("4"),
                "NeurosurgeryShift: hours updated");
        Check.that(changed.phone().equals("9000000002"),
                "NeurosurgeryShift: phone updated");
        Check.that(changed.email().equals("user2@example.com"),
                "NeurosurgeryShift: email updated");
        Check.that(changed.remarks().equals("Remarks 2"),
                "NeurosurgeryShift: remarks updated");
        Check.that(new NeurosurgeryShiftService(dataDir).find(created.id()).orElseThrow().equals(changed),
                "NeurosurgeryShift: survives a reload");

        Check.that(service.search("", "staffName", "asc", 1).total() == 1, "NeurosurgeryShift: listed");
        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "NeurosurgeryShift: search filters");
        Check.that(service.exportCsv().lines().count() == 2, "NeurosurgeryShift: CSV has a header and one row");

        NeurosurgeryShiftReport report = NeurosurgeryShiftReport.of(service.all());
        Check.that(report.count() == 1, "NeurosurgeryShift: report counts rows");
        Check.that(report.roleCounts().get("Technician") == 1L,
                "NeurosurgeryShift: count by role");
        Check.that(report.shiftCounts().get("Night") == 1L,
                "NeurosurgeryShift: count by shift");
        Check.that(report.hoursTotal().compareTo(new java.math.BigDecimal("4")) == 0,
                "NeurosurgeryShift: total of hours");
        Check.that(report.toHtml("/x").contains("Total entries"), "NeurosurgeryShift: report renders");

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("role", "Technician");
        filters.put("shift", "Night");
        filters.put("from", "2026-03-15");
        filters.put("to", "2026-03-15");
        Check.that(service.search(filters, 1).total() == 1, "NeurosurgeryShift: filters keep a match");
        filters.put("q", "no-such-text");
        Check.that(service.search(filters, 1).total() == 0, "NeurosurgeryShift: filters drop a mismatch");

        NeurosurgeryShiftImporter importer = new NeurosurgeryShiftImporter(service);
        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
        Check.that(importer.run(sheet).imported() == 1, "NeurosurgeryShift: import one row");
        Check.that(!importer.run("wrong,header\n1,2").problems().isEmpty(), "NeurosurgeryShift: bad header refused");
        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "NeurosurgeryShift: bad row refused");
        Check.that(service.all().size() == 2, "NeurosurgeryShift: refused imports add nothing");
        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

        Check.that(service.delete(created.id()), "NeurosurgeryShift: delete");
        Check.that(service.find(created.id()).isEmpty(), "NeurosurgeryShift: gone after delete");
        Check.that(service.update(created.id(), second()).isEmpty(), "NeurosurgeryShift: no update after delete");
    }
}
