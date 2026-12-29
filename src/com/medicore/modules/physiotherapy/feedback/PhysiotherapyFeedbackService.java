package com.medicore.modules.physiotherapy.feedback;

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

/** Business rules for patient feedback. */
public final class PhysiotherapyFeedbackService {
    public static final List<String> CHANNEL_OPTIONS = List.of("Desk", "Phone", "Online");

    private final Table<PhysiotherapyFeedback> table;

    public PhysiotherapyFeedbackService(Path dataDir) {
        table = new Table<>(dataDir, "physiotherapy-feedback", PhysiotherapyFeedback::encode, PhysiotherapyFeedback::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.date(errors, "receivedOn", value(form, "receivedOn"));
        Validate.number(errors, "rating", value(form, "rating"), 1, 5);
        Validate.choice(errors, "channel", value(form, "channel"), CHANNEL_OPTIONS);
        Validate.phone(errors, "phone", value(form, "phone"));
        Validate.email(errors, "email", value(form, "email"));
        Validate.text(errors, "assignedTo", value(form, "assignedTo"), 120);
        Validate.text(errors, "comments", value(form, "comments"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public PhysiotherapyFeedback create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        PhysiotherapyFeedback row = PhysiotherapyFeedback.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<PhysiotherapyFeedback> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            PhysiotherapyFeedback row = PhysiotherapyFeedback.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<PhysiotherapyFeedback> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<PhysiotherapyFeedback> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<PhysiotherapyFeedback> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<PhysiotherapyFeedback> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<PhysiotherapyFeedback> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<PhysiotherapyFeedback> search(Map<String, String> filters, int page) {
        Comparator<PhysiotherapyFeedback> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<PhysiotherapyFeedback> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("channel"),
                        row.channel()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.receivedOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.receivedOn()))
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

    private static Comparator<PhysiotherapyFeedback> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(PhysiotherapyFeedback::patientName, String.CASE_INSENSITIVE_ORDER);
            case "receivedOn" -> Comparator.comparing(PhysiotherapyFeedback::receivedOn, String.CASE_INSENSITIVE_ORDER);
            case "rating" -> Comparator.comparingLong(row -> Long.parseLong(row.rating()));
            case "channel" -> Comparator.comparing(PhysiotherapyFeedback::channel, String.CASE_INSENSITIVE_ORDER);
            case "phone" -> Comparator.comparing(PhysiotherapyFeedback::phone, String.CASE_INSENSITIVE_ORDER);
            case "email" -> Comparator.comparing(PhysiotherapyFeedback::email, String.CASE_INSENSITIVE_ORDER);
            case "assignedTo" -> Comparator.comparing(PhysiotherapyFeedback::assignedTo, String.CASE_INSENSITIVE_ORDER);
            case "comments" -> Comparator.comparing(PhysiotherapyFeedback::comments, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(PhysiotherapyFeedback::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Received on",
                "Rating 1 to 5",
                "Channel",
                "Phone",
                "Email",
                "Assigned to",
                "Comments"));
        for (PhysiotherapyFeedback row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
