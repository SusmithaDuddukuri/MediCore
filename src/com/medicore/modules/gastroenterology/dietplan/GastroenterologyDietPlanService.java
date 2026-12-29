package com.medicore.modules.gastroenterology.dietplan;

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

/** Business rules for diet plans. */
public final class GastroenterologyDietPlanService {
    public static final List<String> DIETTYPE_OPTIONS = List.of("Normal", "Soft", "Liquid", "Diabetic");

    private final Table<GastroenterologyDietPlan> table;

    public GastroenterologyDietPlanService(Path dataDir) {
        table = new Table<>(dataDir, "gastroenterology-diet-plans", GastroenterologyDietPlan::encode, GastroenterologyDietPlan::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.date(errors, "startDate", value(form, "startDate"));
        Validate.choice(errors, "dietType", value(form, "dietType"), DIETTYPE_OPTIONS);
        Validate.number(errors, "mealsPerDay", value(form, "mealsPerDay"), 0, 100000);
        Validate.text(errors, "dietitian", value(form, "dietitian"), 120);
        Validate.money(errors, "costPerDay", value(form, "costPerDay"));
        Validate.number(errors, "days", value(form, "days"), 0, 100000);
        Validate.text(errors, "instructions", value(form, "instructions"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public GastroenterologyDietPlan create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        GastroenterologyDietPlan row = GastroenterologyDietPlan.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<GastroenterologyDietPlan> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            GastroenterologyDietPlan row = GastroenterologyDietPlan.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<GastroenterologyDietPlan> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<GastroenterologyDietPlan> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<GastroenterologyDietPlan> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<GastroenterologyDietPlan> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<GastroenterologyDietPlan> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<GastroenterologyDietPlan> search(Map<String, String> filters, int page) {
        Comparator<GastroenterologyDietPlan> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<GastroenterologyDietPlan> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("dietType"),
                        row.dietType()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.startDate()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.startDate()))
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

    private static Comparator<GastroenterologyDietPlan> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(GastroenterologyDietPlan::patientName, String.CASE_INSENSITIVE_ORDER);
            case "startDate" -> Comparator.comparing(GastroenterologyDietPlan::startDate, String.CASE_INSENSITIVE_ORDER);
            case "dietType" -> Comparator.comparing(GastroenterologyDietPlan::dietType, String.CASE_INSENSITIVE_ORDER);
            case "mealsPerDay" -> Comparator.comparingLong(row -> Long.parseLong(row.mealsPerDay()));
            case "dietitian" -> Comparator.comparing(GastroenterologyDietPlan::dietitian, String.CASE_INSENSITIVE_ORDER);
            case "costPerDay" -> Comparator.comparing(row -> Validate.amount(row.costPerDay()));
            case "days" -> Comparator.comparingLong(row -> Long.parseLong(row.days()));
            case "instructions" -> Comparator.comparing(GastroenterologyDietPlan::instructions, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(GastroenterologyDietPlan::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Start date",
                "Diet type",
                "Meals per day",
                "Dietitian",
                "Cost per day",
                "Days",
                "Instructions"));
        for (GastroenterologyDietPlan row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
