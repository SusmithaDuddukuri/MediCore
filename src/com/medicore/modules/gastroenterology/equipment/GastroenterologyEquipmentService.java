package com.medicore.modules.gastroenterology.equipment;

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

/** Business rules for equipment. */
public final class GastroenterologyEquipmentService {
    public static final List<String> CONDITION_OPTIONS = List.of("Good", "Fair", "Needs repair");

    private final Table<GastroenterologyEquipment> table;

    public GastroenterologyEquipmentService(Path dataDir) {
        table = new Table<>(dataDir, "gastroenterology-equipment", GastroenterologyEquipment::encode, GastroenterologyEquipment::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "itemName", value(form, "itemName"), 120);
        Validate.text(errors, "serialNumber", value(form, "serialNumber"), 120);
        Validate.date(errors, "purchasedOn", value(form, "purchasedOn"));
        Validate.money(errors, "cost", value(form, "cost"));
        Validate.choice(errors, "condition", value(form, "condition"), CONDITION_OPTIONS);
        Validate.text(errors, "location", value(form, "location"), 120);
        Validate.number(errors, "warrantyMonths", value(form, "warrantyMonths"), 0, 100000);
        Validate.text(errors, "notes", value(form, "notes"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public GastroenterologyEquipment create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        GastroenterologyEquipment row = GastroenterologyEquipment.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<GastroenterologyEquipment> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            GastroenterologyEquipment row = GastroenterologyEquipment.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<GastroenterologyEquipment> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<GastroenterologyEquipment> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<GastroenterologyEquipment> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<GastroenterologyEquipment> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<GastroenterologyEquipment> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<GastroenterologyEquipment> search(Map<String, String> filters, int page) {
        Comparator<GastroenterologyEquipment> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<GastroenterologyEquipment> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("condition"),
                        row.condition()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.purchasedOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.purchasedOn()))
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

    private static Comparator<GastroenterologyEquipment> order(String sort) {
        return switch (sort) {
            case "itemName" -> Comparator.comparing(GastroenterologyEquipment::itemName, String.CASE_INSENSITIVE_ORDER);
            case "serialNumber" -> Comparator.comparing(GastroenterologyEquipment::serialNumber, String.CASE_INSENSITIVE_ORDER);
            case "purchasedOn" -> Comparator.comparing(GastroenterologyEquipment::purchasedOn, String.CASE_INSENSITIVE_ORDER);
            case "cost" -> Comparator.comparing(row -> Validate.amount(row.cost()));
            case "condition" -> Comparator.comparing(GastroenterologyEquipment::condition, String.CASE_INSENSITIVE_ORDER);
            case "location" -> Comparator.comparing(GastroenterologyEquipment::location, String.CASE_INSENSITIVE_ORDER);
            case "warrantyMonths" -> Comparator.comparingLong(row -> Long.parseLong(row.warrantyMonths()));
            case "notes" -> Comparator.comparing(GastroenterologyEquipment::notes, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(GastroenterologyEquipment::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Item name",
                "Serial number",
                "Purchased on",
                "Cost",
                "Condition",
                "Location",
                "Warranty months",
                "Notes"));
        for (GastroenterologyEquipment row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
