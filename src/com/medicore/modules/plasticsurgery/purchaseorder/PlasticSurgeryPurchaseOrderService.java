package com.medicore.modules.plasticsurgery.purchaseorder;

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

/** Business rules for purchase orders. */
public final class PlasticSurgeryPurchaseOrderService {
    public static final List<String> APPROVAL_OPTIONS = List.of("Requested", "Approved", "Rejected");

    private final Table<PlasticSurgeryPurchaseOrder> table;

    public PlasticSurgeryPurchaseOrderService(Path dataDir) {
        table = new Table<>(dataDir, "plastic-surgery-purchases", PlasticSurgeryPurchaseOrder::encode, PlasticSurgeryPurchaseOrder::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "itemName", value(form, "itemName"), 120);
        Validate.text(errors, "supplier", value(form, "supplier"), 120);
        Validate.date(errors, "orderedOn", value(form, "orderedOn"));
        Validate.number(errors, "quantity", value(form, "quantity"), 0, 100000);
        Validate.money(errors, "unitPrice", value(form, "unitPrice"));
        Validate.choice(errors, "approval", value(form, "approval"), APPROVAL_OPTIONS);
        Validate.text(errors, "requestedBy", value(form, "requestedBy"), 120);
        Validate.text(errors, "justification", value(form, "justification"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public PlasticSurgeryPurchaseOrder create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        PlasticSurgeryPurchaseOrder row = PlasticSurgeryPurchaseOrder.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<PlasticSurgeryPurchaseOrder> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            PlasticSurgeryPurchaseOrder row = PlasticSurgeryPurchaseOrder.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<PlasticSurgeryPurchaseOrder> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<PlasticSurgeryPurchaseOrder> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<PlasticSurgeryPurchaseOrder> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<PlasticSurgeryPurchaseOrder> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<PlasticSurgeryPurchaseOrder> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<PlasticSurgeryPurchaseOrder> search(Map<String, String> filters, int page) {
        Comparator<PlasticSurgeryPurchaseOrder> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<PlasticSurgeryPurchaseOrder> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("approval"),
                        row.approval()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.orderedOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.orderedOn()))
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

    private static Comparator<PlasticSurgeryPurchaseOrder> order(String sort) {
        return switch (sort) {
            case "itemName" -> Comparator.comparing(PlasticSurgeryPurchaseOrder::itemName, String.CASE_INSENSITIVE_ORDER);
            case "supplier" -> Comparator.comparing(PlasticSurgeryPurchaseOrder::supplier, String.CASE_INSENSITIVE_ORDER);
            case "orderedOn" -> Comparator.comparing(PlasticSurgeryPurchaseOrder::orderedOn, String.CASE_INSENSITIVE_ORDER);
            case "quantity" -> Comparator.comparingLong(row -> Long.parseLong(row.quantity()));
            case "unitPrice" -> Comparator.comparing(row -> Validate.amount(row.unitPrice()));
            case "approval" -> Comparator.comparing(PlasticSurgeryPurchaseOrder::approval, String.CASE_INSENSITIVE_ORDER);
            case "requestedBy" -> Comparator.comparing(PlasticSurgeryPurchaseOrder::requestedBy, String.CASE_INSENSITIVE_ORDER);
            case "justification" -> Comparator.comparing(PlasticSurgeryPurchaseOrder::justification, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(PlasticSurgeryPurchaseOrder::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Item name",
                "Supplier",
                "Ordered on",
                "Quantity",
                "Unit price",
                "Approval",
                "Requested by",
                "Justification"));
        for (PlasticSurgeryPurchaseOrder row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
