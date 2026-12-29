package com.medicore.modules.dentistry.shift;

import com.medicore.data.Page;
import com.medicore.data.Table;
import com.medicore.data.Validate;
import com.medicore.web.Csv;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Business rules for staff roster. */
public final class DentistryShiftService {
    public static final List<String> ROLE_OPTIONS = List.of("Doctor", "Nurse", "Technician", "Attendant");
    public static final List<String> SHIFT_OPTIONS = List.of("Morning", "Evening", "Night");

    private final Table<DentistryShift> table;

    public DentistryShiftService(Path dataDir) {
        table = new Table<>(dataDir, "dentistry-staff-roster", DentistryShift::encode, DentistryShift::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "staffName", value(form, "staffName"), 120);
        Validate.choice(errors, "role", value(form, "role"), ROLE_OPTIONS);
        Validate.date(errors, "shiftDate", value(form, "shiftDate"));
        Validate.choice(errors, "shift", value(form, "shift"), SHIFT_OPTIONS);
        Validate.number(errors, "hours", value(form, "hours"), 0, 100000);
        Validate.phone(errors, "phone", value(form, "phone"));
        Validate.email(errors, "email", value(form, "email"));
        Validate.text(errors, "remarks", value(form, "remarks"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public DentistryShift create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        DentistryShift row = DentistryShift.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<DentistryShift> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            DentistryShift row = DentistryShift.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<DentistryShift> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<DentistryShift> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<DentistryShift> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<DentistryShift> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<DentistryShift> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<DentistryShift> search(Map<String, String> filters, int page) {
        Comparator<DentistryShift> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<DentistryShift> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("role"),
                        row.role()))
                .filter(row -> matches(filters.get("shift"),
                        row.shift()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.shiftDate()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.shiftDate()))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    private static boolean matches(String wanted, String actual) {
        return wanted == null || wanted.isEmpty() || wanted.equals(actual);
    }

    private static boolean onOrAfter(String from, String date) {
        return from == null || from.isEmpty() || date.compareTo(from) >= 0;
    }

    private static boolean onOrBefore(String to, String date) {
        return to == null || to.isEmpty() || date.compareTo(to) <= 0;
    }

    private static Comparator<DentistryShift> order(String sort) {
        return switch (sort) {
            case "staffName" -> Comparator.comparing(DentistryShift::staffName, String.CASE_INSENSITIVE_ORDER);
            case "role" -> Comparator.comparing(DentistryShift::role, String.CASE_INSENSITIVE_ORDER);
            case "shiftDate" -> Comparator.comparing(DentistryShift::shiftDate, String.CASE_INSENSITIVE_ORDER);
            case "shift" -> Comparator.comparing(DentistryShift::shift, String.CASE_INSENSITIVE_ORDER);
            case "hours" -> Comparator.comparingLong(row -> Long.parseLong(row.hours()));
            case "phone" -> Comparator.comparing(DentistryShift::phone, String.CASE_INSENSITIVE_ORDER);
            case "email" -> Comparator.comparing(DentistryShift::email, String.CASE_INSENSITIVE_ORDER);
            case "remarks" -> Comparator.comparing(DentistryShift::remarks, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(DentistryShift::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Staff name",
                "Role",
                "Shift date",
                "Shift",
                "Hours",
                "Phone",
                "Email",
                "Remarks"));
        for (DentistryShift row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
