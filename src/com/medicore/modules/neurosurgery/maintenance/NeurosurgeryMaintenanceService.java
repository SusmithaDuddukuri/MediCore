package com.medicore.modules.neurosurgery.maintenance;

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

/** Business rules for maintenance requests. */
public final class NeurosurgeryMaintenanceService {
    public static final List<String> SEVERITY_OPTIONS = List.of("Low", "Medium", "High");

    private final Table<NeurosurgeryMaintenance> table;

    public NeurosurgeryMaintenanceService(Path dataDir) {
        table = new Table<>(dataDir, "neurosurgery-maintenance", NeurosurgeryMaintenance::encode, NeurosurgeryMaintenance::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "itemName", value(form, "itemName"), 120);
        Validate.date(errors, "reportedOn", value(form, "reportedOn"));
        Validate.text(errors, "reportedBy", value(form, "reportedBy"), 120);
        Validate.choice(errors, "severity", value(form, "severity"), SEVERITY_OPTIONS);
        Validate.text(errors, "technician", value(form, "technician"), 120);
        Validate.money(errors, "estimate", value(form, "estimate"));
        Validate.number(errors, "downtimeHours", value(form, "downtimeHours"), 0, 100000);
        Validate.text(errors, "problem", value(form, "problem"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public NeurosurgeryMaintenance create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        NeurosurgeryMaintenance row = NeurosurgeryMaintenance.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<NeurosurgeryMaintenance> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            NeurosurgeryMaintenance row = NeurosurgeryMaintenance.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<NeurosurgeryMaintenance> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<NeurosurgeryMaintenance> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<NeurosurgeryMaintenance> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<NeurosurgeryMaintenance> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<NeurosurgeryMaintenance> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<NeurosurgeryMaintenance> search(Map<String, String> filters, int page) {
        Comparator<NeurosurgeryMaintenance> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<NeurosurgeryMaintenance> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("severity"),
                        row.severity()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.reportedOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.reportedOn()))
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

    private static Comparator<NeurosurgeryMaintenance> order(String sort) {
        return switch (sort) {
            case "itemName" -> Comparator.comparing(NeurosurgeryMaintenance::itemName, String.CASE_INSENSITIVE_ORDER);
            case "reportedOn" -> Comparator.comparing(NeurosurgeryMaintenance::reportedOn, String.CASE_INSENSITIVE_ORDER);
            case "reportedBy" -> Comparator.comparing(NeurosurgeryMaintenance::reportedBy, String.CASE_INSENSITIVE_ORDER);
            case "severity" -> Comparator.comparing(NeurosurgeryMaintenance::severity, String.CASE_INSENSITIVE_ORDER);
            case "technician" -> Comparator.comparing(NeurosurgeryMaintenance::technician, String.CASE_INSENSITIVE_ORDER);
            case "estimate" -> Comparator.comparing(row -> Validate.amount(row.estimate()));
            case "downtimeHours" -> Comparator.comparingLong(row -> Long.parseLong(row.downtimeHours()));
            case "problem" -> Comparator.comparing(NeurosurgeryMaintenance::problem, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(NeurosurgeryMaintenance::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Item name",
                "Reported on",
                "Reported by",
                "Severity",
                "Technician",
                "Estimate",
                "Downtime hours",
                "Problem"));
        for (NeurosurgeryMaintenance row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
