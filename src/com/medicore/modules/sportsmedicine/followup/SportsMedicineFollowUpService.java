package com.medicore.modules.sportsmedicine.followup;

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

/** Business rules for follow-ups. */
public final class SportsMedicineFollowUpService {
    public static final List<String> MODE_OPTIONS = List.of("Visit", "Phone", "Video");

    private final Table<SportsMedicineFollowUp> table;

    public SportsMedicineFollowUpService(Path dataDir) {
        table = new Table<>(dataDir, "sports-medicine-follow-ups", SportsMedicineFollowUp::encode, SportsMedicineFollowUp::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.date(errors, "dueOn", value(form, "dueOn"));
        Validate.text(errors, "doctor", value(form, "doctor"), 120);
        Validate.choice(errors, "mode", value(form, "mode"), MODE_OPTIONS);
        Validate.phone(errors, "phone", value(form, "phone"));
        Validate.email(errors, "email", value(form, "email"));
        Validate.number(errors, "attempts", value(form, "attempts"), 0, 100000);
        Validate.text(errors, "notes", value(form, "notes"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public SportsMedicineFollowUp create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        SportsMedicineFollowUp row = SportsMedicineFollowUp.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<SportsMedicineFollowUp> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            SportsMedicineFollowUp row = SportsMedicineFollowUp.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<SportsMedicineFollowUp> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<SportsMedicineFollowUp> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<SportsMedicineFollowUp> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<SportsMedicineFollowUp> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<SportsMedicineFollowUp> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<SportsMedicineFollowUp> search(Map<String, String> filters, int page) {
        Comparator<SportsMedicineFollowUp> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<SportsMedicineFollowUp> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("mode"),
                        row.mode()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.dueOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.dueOn()))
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

    private static Comparator<SportsMedicineFollowUp> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(SportsMedicineFollowUp::patientName, String.CASE_INSENSITIVE_ORDER);
            case "dueOn" -> Comparator.comparing(SportsMedicineFollowUp::dueOn, String.CASE_INSENSITIVE_ORDER);
            case "doctor" -> Comparator.comparing(SportsMedicineFollowUp::doctor, String.CASE_INSENSITIVE_ORDER);
            case "mode" -> Comparator.comparing(SportsMedicineFollowUp::mode, String.CASE_INSENSITIVE_ORDER);
            case "phone" -> Comparator.comparing(SportsMedicineFollowUp::phone, String.CASE_INSENSITIVE_ORDER);
            case "email" -> Comparator.comparing(SportsMedicineFollowUp::email, String.CASE_INSENSITIVE_ORDER);
            case "attempts" -> Comparator.comparingLong(row -> Long.parseLong(row.attempts()));
            case "notes" -> Comparator.comparing(SportsMedicineFollowUp::notes, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(SportsMedicineFollowUp::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Due on",
                "Doctor",
                "Mode",
                "Phone",
                "Email",
                "Contact attempts",
                "Notes"));
        for (SportsMedicineFollowUp row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
