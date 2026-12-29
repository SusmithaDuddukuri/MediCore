package com.medicore.modules.infectiousdisease.training;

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

/** Business rules for staff trainings. */
public final class InfectiousDiseaseTrainingService {
    public static final List<String> MODE_OPTIONS = List.of("Classroom", "Online", "Workshop");

    private final Table<InfectiousDiseaseTraining> table;

    public InfectiousDiseaseTrainingService(Path dataDir) {
        table = new Table<>(dataDir, "infectious-disease-trainings", InfectiousDiseaseTraining::encode, InfectiousDiseaseTraining::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "topic", value(form, "topic"), 120);
        Validate.text(errors, "trainer", value(form, "trainer"), 120);
        Validate.date(errors, "heldOn", value(form, "heldOn"));
        Validate.number(errors, "seats", value(form, "seats"), 0, 100000);
        Validate.choice(errors, "mode", value(form, "mode"), MODE_OPTIONS);
        Validate.money(errors, "budget", value(form, "budget"));
        Validate.email(errors, "contactEmail", value(form, "contactEmail"));
        Validate.text(errors, "agenda", value(form, "agenda"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public InfectiousDiseaseTraining create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        InfectiousDiseaseTraining row = InfectiousDiseaseTraining.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<InfectiousDiseaseTraining> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            InfectiousDiseaseTraining row = InfectiousDiseaseTraining.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<InfectiousDiseaseTraining> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<InfectiousDiseaseTraining> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<InfectiousDiseaseTraining> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<InfectiousDiseaseTraining> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<InfectiousDiseaseTraining> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<InfectiousDiseaseTraining> search(Map<String, String> filters, int page) {
        Comparator<InfectiousDiseaseTraining> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<InfectiousDiseaseTraining> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("mode"),
                        row.mode()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.heldOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.heldOn()))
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

    private static Comparator<InfectiousDiseaseTraining> order(String sort) {
        return switch (sort) {
            case "topic" -> Comparator.comparing(InfectiousDiseaseTraining::topic, String.CASE_INSENSITIVE_ORDER);
            case "trainer" -> Comparator.comparing(InfectiousDiseaseTraining::trainer, String.CASE_INSENSITIVE_ORDER);
            case "heldOn" -> Comparator.comparing(InfectiousDiseaseTraining::heldOn, String.CASE_INSENSITIVE_ORDER);
            case "seats" -> Comparator.comparingLong(row -> Long.parseLong(row.seats()));
            case "mode" -> Comparator.comparing(InfectiousDiseaseTraining::mode, String.CASE_INSENSITIVE_ORDER);
            case "budget" -> Comparator.comparing(row -> Validate.amount(row.budget()));
            case "contactEmail" -> Comparator.comparing(InfectiousDiseaseTraining::contactEmail, String.CASE_INSENSITIVE_ORDER);
            case "agenda" -> Comparator.comparing(InfectiousDiseaseTraining::agenda, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(InfectiousDiseaseTraining::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Topic",
                "Trainer",
                "Held on",
                "Seats",
                "Mode",
                "Budget",
                "Contact email",
                "Agenda"));
        for (InfectiousDiseaseTraining row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
