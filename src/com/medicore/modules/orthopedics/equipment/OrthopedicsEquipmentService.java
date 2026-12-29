package com.medicore.modules.orthopedics.equipment;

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
public final class OrthopedicsEquipmentService {
    public static final List<String> CONDITION_OPTIONS = List.of("Good", "Fair", "Needs repair");

    private final Table<OrthopedicsEquipment> table;

    public OrthopedicsEquipmentService(Path dataDir) {
        table = new Table<>(dataDir, "orthopedics-equipment", OrthopedicsEquipment::encode, OrthopedicsEquipment::decode);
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

    public OrthopedicsEquipment create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        OrthopedicsEquipment row = OrthopedicsEquipment.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<OrthopedicsEquipment> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            OrthopedicsEquipment row = OrthopedicsEquipment.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<OrthopedicsEquipment> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<OrthopedicsEquipment> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<OrthopedicsEquipment> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<OrthopedicsEquipment> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<OrthopedicsEquipment> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<OrthopedicsEquipment> search(Map<String, String> filters, int page) {
        Comparator<OrthopedicsEquipment> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<OrthopedicsEquipment> rows = table.all().stream()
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

    private static Comparator<OrthopedicsEquipment> order(String sort) {
        return switch (sort) {
            case "itemName" -> Comparator.comparing(OrthopedicsEquipment::itemName, String.CASE_INSENSITIVE_ORDER);
            case "serialNumber" -> Comparator.comparing(OrthopedicsEquipment::serialNumber, String.CASE_INSENSITIVE_ORDER);
            case "purchasedOn" -> Comparator.comparing(OrthopedicsEquipment::purchasedOn, String.CASE_INSENSITIVE_ORDER);
            case "cost" -> Comparator.comparing(row -> Validate.amount(row.cost()));
            case "condition" -> Comparator.comparing(OrthopedicsEquipment::condition, String.CASE_INSENSITIVE_ORDER);
            case "location" -> Comparator.comparing(OrthopedicsEquipment::location, String.CASE_INSENSITIVE_ORDER);
            case "warrantyMonths" -> Comparator.comparingLong(row -> Long.parseLong(row.warrantyMonths()));
            case "notes" -> Comparator.comparing(OrthopedicsEquipment::notes, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(OrthopedicsEquipment::id);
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
        for (OrthopedicsEquipment row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
