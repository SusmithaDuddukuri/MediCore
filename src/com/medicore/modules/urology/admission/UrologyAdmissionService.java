package com.medicore.modules.urology.admission;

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

/** Business rules for admissions. */
public final class UrologyAdmissionService {
    public static final List<String> PRIORITY_OPTIONS = List.of("Routine", "Urgent", "Critical");

    private final Table<UrologyAdmission> table;

    public UrologyAdmissionService(Path dataDir) {
        table = new Table<>(dataDir, "urology-admissions", UrologyAdmission::encode, UrologyAdmission::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.date(errors, "admittedOn", value(form, "admittedOn"));
        Validate.text(errors, "ward", value(form, "ward"), 120);
        Validate.number(errors, "bedNumber", value(form, "bedNumber"), 0, 100000);
        Validate.choice(errors, "priority", value(form, "priority"), PRIORITY_OPTIONS);
        Validate.phone(errors, "contactPhone", value(form, "contactPhone"));
        Validate.text(errors, "reason", value(form, "reason"), 1000);
        Validate.money(errors, "deposit", value(form, "deposit"));
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public UrologyAdmission create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        UrologyAdmission row = UrologyAdmission.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<UrologyAdmission> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            UrologyAdmission row = UrologyAdmission.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<UrologyAdmission> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<UrologyAdmission> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<UrologyAdmission> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<UrologyAdmission> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<UrologyAdmission> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<UrologyAdmission> search(Map<String, String> filters, int page) {
        Comparator<UrologyAdmission> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<UrologyAdmission> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("priority"),
                        row.priority()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.admittedOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.admittedOn()))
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

    private static Comparator<UrologyAdmission> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(UrologyAdmission::patientName, String.CASE_INSENSITIVE_ORDER);
            case "admittedOn" -> Comparator.comparing(UrologyAdmission::admittedOn, String.CASE_INSENSITIVE_ORDER);
            case "ward" -> Comparator.comparing(UrologyAdmission::ward, String.CASE_INSENSITIVE_ORDER);
            case "bedNumber" -> Comparator.comparingLong(row -> Long.parseLong(row.bedNumber()));
            case "priority" -> Comparator.comparing(UrologyAdmission::priority, String.CASE_INSENSITIVE_ORDER);
            case "contactPhone" -> Comparator.comparing(UrologyAdmission::contactPhone, String.CASE_INSENSITIVE_ORDER);
            case "reason" -> Comparator.comparing(UrologyAdmission::reason, String.CASE_INSENSITIVE_ORDER);
            case "deposit" -> Comparator.comparing(row -> Validate.amount(row.deposit()));
            default -> Comparator.comparingLong(UrologyAdmission::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Admitted on",
                "Ward",
                "Bed number",
                "Priority",
                "Contact phone",
                "Reason",
                "Deposit"));
        for (UrologyAdmission row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
