package com.medicore.modules.gastroenterology.shift;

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
public final class GastroenterologyShiftService {
    public static final List<String> ROLE_OPTIONS = List.of("Doctor", "Nurse", "Technician", "Attendant");
    public static final List<String> SHIFT_OPTIONS = List.of("Morning", "Evening", "Night");

    private final Table<GastroenterologyShift> table;

    public GastroenterologyShiftService(Path dataDir) {
        table = new Table<>(dataDir, "gastroenterology-staff-roster", GastroenterologyShift::encode, GastroenterologyShift::decode);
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

    public GastroenterologyShift create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        GastroenterologyShift row = GastroenterologyShift.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<GastroenterologyShift> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            GastroenterologyShift row = GastroenterologyShift.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<GastroenterologyShift> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<GastroenterologyShift> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<GastroenterologyShift> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<GastroenterologyShift> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<GastroenterologyShift> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<GastroenterologyShift> search(Map<String, String> filters, int page) {
        Comparator<GastroenterologyShift> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<GastroenterologyShift> rows = table.all().stream()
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

    private static Comparator<GastroenterologyShift> order(String sort) {
        return switch (sort) {
            case "staffName" -> Comparator.comparing(GastroenterologyShift::staffName, String.CASE_INSENSITIVE_ORDER);
            case "role" -> Comparator.comparing(GastroenterologyShift::role, String.CASE_INSENSITIVE_ORDER);
            case "shiftDate" -> Comparator.comparing(GastroenterologyShift::shiftDate, String.CASE_INSENSITIVE_ORDER);
            case "shift" -> Comparator.comparing(GastroenterologyShift::shift, String.CASE_INSENSITIVE_ORDER);
            case "hours" -> Comparator.comparingLong(row -> Long.parseLong(row.hours()));
            case "phone" -> Comparator.comparing(GastroenterologyShift::phone, String.CASE_INSENSITIVE_ORDER);
            case "email" -> Comparator.comparing(GastroenterologyShift::email, String.CASE_INSENSITIVE_ORDER);
            case "remarks" -> Comparator.comparing(GastroenterologyShift::remarks, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(GastroenterologyShift::id);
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
        for (GastroenterologyShift row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
