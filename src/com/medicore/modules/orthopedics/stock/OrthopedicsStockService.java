package com.medicore.modules.orthopedics.stock;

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

/** Business rules for inventory. */
public final class OrthopedicsStockService {

    private final Table<OrthopedicsStock> table;

    public OrthopedicsStockService(Path dataDir) {
        table = new Table<>(dataDir, "orthopedics-inventory", OrthopedicsStock::encode, OrthopedicsStock::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "itemName", value(form, "itemName"), 120);
        Validate.text(errors, "batch", value(form, "batch"), 120);
        Validate.number(errors, "quantity", value(form, "quantity"), 0, 100000);
        Validate.number(errors, "reorderLevel", value(form, "reorderLevel"), 0, 100000);
        Validate.money(errors, "unitPrice", value(form, "unitPrice"));
        Validate.date(errors, "expiresOn", value(form, "expiresOn"));
        Validate.text(errors, "supplier", value(form, "supplier"), 120);
        Validate.text(errors, "notes", value(form, "notes"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public OrthopedicsStock create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        OrthopedicsStock row = OrthopedicsStock.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<OrthopedicsStock> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            OrthopedicsStock row = OrthopedicsStock.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<OrthopedicsStock> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<OrthopedicsStock> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<OrthopedicsStock> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<OrthopedicsStock> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<OrthopedicsStock> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<OrthopedicsStock> search(Map<String, String> filters, int page) {
        Comparator<OrthopedicsStock> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<OrthopedicsStock> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.expiresOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.expiresOn()))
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

    private static Comparator<OrthopedicsStock> order(String sort) {
        return switch (sort) {
            case "itemName" -> Comparator.comparing(OrthopedicsStock::itemName, String.CASE_INSENSITIVE_ORDER);
            case "batch" -> Comparator.comparing(OrthopedicsStock::batch, String.CASE_INSENSITIVE_ORDER);
            case "quantity" -> Comparator.comparingLong(row -> Long.parseLong(row.quantity()));
            case "reorderLevel" -> Comparator.comparingLong(row -> Long.parseLong(row.reorderLevel()));
            case "unitPrice" -> Comparator.comparing(row -> Validate.amount(row.unitPrice()));
            case "expiresOn" -> Comparator.comparing(OrthopedicsStock::expiresOn, String.CASE_INSENSITIVE_ORDER);
            case "supplier" -> Comparator.comparing(OrthopedicsStock::supplier, String.CASE_INSENSITIVE_ORDER);
            case "notes" -> Comparator.comparing(OrthopedicsStock::notes, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(OrthopedicsStock::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Item name",
                "Batch",
                "Quantity",
                "Reorder level",
                "Unit price",
                "Expires on",
                "Supplier",
                "Notes"));
        for (OrthopedicsStock row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
