package com.medicore.modules.vascularsurgery.incident;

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

/** Business rules for incident reports. */
public final class VascularSurgeryIncidentService {
    public static final List<String> SEVERITY_OPTIONS = List.of("Minor", "Moderate", "Major");

    private final Table<VascularSurgeryIncident> table;

    public VascularSurgeryIncidentService(Path dataDir) {
        table = new Table<>(dataDir, "vascular-surgery-incidents", VascularSurgeryIncident::encode, VascularSurgeryIncident::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "title", value(form, "title"), 120);
        Validate.date(errors, "occurredOn", value(form, "occurredOn"));
        Validate.text(errors, "place", value(form, "place"), 120);
        Validate.choice(errors, "severity", value(form, "severity"), SEVERITY_OPTIONS);
        Validate.text(errors, "reportedBy", value(form, "reportedBy"), 120);
        Validate.phone(errors, "contactPhone", value(form, "contactPhone"));
        Validate.number(errors, "peopleInvolved", value(form, "peopleInvolved"), 0, 100000);
        Validate.text(errors, "description", value(form, "description"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public VascularSurgeryIncident create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        VascularSurgeryIncident row = VascularSurgeryIncident.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<VascularSurgeryIncident> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            VascularSurgeryIncident row = VascularSurgeryIncident.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<VascularSurgeryIncident> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<VascularSurgeryIncident> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<VascularSurgeryIncident> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<VascularSurgeryIncident> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<VascularSurgeryIncident> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<VascularSurgeryIncident> search(Map<String, String> filters, int page) {
        Comparator<VascularSurgeryIncident> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<VascularSurgeryIncident> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("severity"),
                        row.severity()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.occurredOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.occurredOn()))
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

    private static Comparator<VascularSurgeryIncident> order(String sort) {
        return switch (sort) {
            case "title" -> Comparator.comparing(VascularSurgeryIncident::title, String.CASE_INSENSITIVE_ORDER);
            case "occurredOn" -> Comparator.comparing(VascularSurgeryIncident::occurredOn, String.CASE_INSENSITIVE_ORDER);
            case "place" -> Comparator.comparing(VascularSurgeryIncident::place, String.CASE_INSENSITIVE_ORDER);
            case "severity" -> Comparator.comparing(VascularSurgeryIncident::severity, String.CASE_INSENSITIVE_ORDER);
            case "reportedBy" -> Comparator.comparing(VascularSurgeryIncident::reportedBy, String.CASE_INSENSITIVE_ORDER);
            case "contactPhone" -> Comparator.comparing(VascularSurgeryIncident::contactPhone, String.CASE_INSENSITIVE_ORDER);
            case "peopleInvolved" -> Comparator.comparingLong(row -> Long.parseLong(row.peopleInvolved()));
            case "description" -> Comparator.comparing(VascularSurgeryIncident::description, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(VascularSurgeryIncident::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Title",
                "Occurred on",
                "Place",
                "Severity",
                "Reported by",
                "Contact phone",
                "People involved",
                "Description"));
        for (VascularSurgeryIncident row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
