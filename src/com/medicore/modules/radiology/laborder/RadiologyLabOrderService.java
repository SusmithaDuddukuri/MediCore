package com.medicore.modules.radiology.laborder;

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

/** Business rules for lab orders. */
public final class RadiologyLabOrderService {
    public static final List<String> SAMPLE_OPTIONS = List.of("Blood", "Urine", "Tissue", "Swab");

    private final Table<RadiologyLabOrder> table;

    public RadiologyLabOrderService(Path dataDir) {
        table = new Table<>(dataDir, "radiology-lab-orders", RadiologyLabOrder::encode, RadiologyLabOrder::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.text(errors, "testName", value(form, "testName"), 120);
        Validate.date(errors, "orderedOn", value(form, "orderedOn"));
        Validate.text(errors, "orderedBy", value(form, "orderedBy"), 120);
        Validate.choice(errors, "sample", value(form, "sample"), SAMPLE_OPTIONS);
        Validate.money(errors, "price", value(form, "price"));
        Validate.number(errors, "turnaroundHours", value(form, "turnaroundHours"), 0, 100000);
        Validate.text(errors, "notes", value(form, "notes"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public RadiologyLabOrder create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        RadiologyLabOrder row = RadiologyLabOrder.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<RadiologyLabOrder> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            RadiologyLabOrder row = RadiologyLabOrder.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<RadiologyLabOrder> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<RadiologyLabOrder> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<RadiologyLabOrder> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<RadiologyLabOrder> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<RadiologyLabOrder> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<RadiologyLabOrder> search(Map<String, String> filters, int page) {
        Comparator<RadiologyLabOrder> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<RadiologyLabOrder> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("sample"),
                        row.sample()))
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

    private static Comparator<RadiologyLabOrder> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(RadiologyLabOrder::patientName, String.CASE_INSENSITIVE_ORDER);
            case "testName" -> Comparator.comparing(RadiologyLabOrder::testName, String.CASE_INSENSITIVE_ORDER);
            case "orderedOn" -> Comparator.comparing(RadiologyLabOrder::orderedOn, String.CASE_INSENSITIVE_ORDER);
            case "orderedBy" -> Comparator.comparing(RadiologyLabOrder::orderedBy, String.CASE_INSENSITIVE_ORDER);
            case "sample" -> Comparator.comparing(RadiologyLabOrder::sample, String.CASE_INSENSITIVE_ORDER);
            case "price" -> Comparator.comparing(row -> Validate.amount(row.price()));
            case "turnaroundHours" -> Comparator.comparingLong(row -> Long.parseLong(row.turnaroundHours()));
            case "notes" -> Comparator.comparing(RadiologyLabOrder::notes, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(RadiologyLabOrder::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Test name",
                "Ordered on",
                "Ordered by",
                "Sample",
                "Price",
                "Turnaround hours",
                "Notes"));
        for (RadiologyLabOrder row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
