package com.medicore.modules.thoracicsurgery.vitalsign;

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

/** Business rules for vital signs. */
public final class ThoracicSurgeryVitalSignService {

    private final Table<ThoracicSurgeryVitalSign> table;

    public ThoracicSurgeryVitalSignService(Path dataDir) {
        table = new Table<>(dataDir, "thoracic-surgery-vitals", ThoracicSurgeryVitalSign::encode, ThoracicSurgeryVitalSign::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.date(errors, "recordedOn", value(form, "recordedOn"));
        Validate.number(errors, "pulse", value(form, "pulse"), 0, 100000);
        Validate.number(errors, "systolic", value(form, "systolic"), 0, 100000);
        Validate.number(errors, "diastolic", value(form, "diastolic"), 0, 100000);
        Validate.number(errors, "oxygen", value(form, "oxygen"), 0, 100000);
        Validate.text(errors, "recordedBy", value(form, "recordedBy"), 120);
        Validate.text(errors, "notes", value(form, "notes"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public ThoracicSurgeryVitalSign create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        ThoracicSurgeryVitalSign row = ThoracicSurgeryVitalSign.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<ThoracicSurgeryVitalSign> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            ThoracicSurgeryVitalSign row = ThoracicSurgeryVitalSign.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<ThoracicSurgeryVitalSign> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<ThoracicSurgeryVitalSign> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<ThoracicSurgeryVitalSign> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<ThoracicSurgeryVitalSign> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<ThoracicSurgeryVitalSign> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<ThoracicSurgeryVitalSign> search(Map<String, String> filters, int page) {
        Comparator<ThoracicSurgeryVitalSign> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<ThoracicSurgeryVitalSign> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.recordedOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.recordedOn()))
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

    private static Comparator<ThoracicSurgeryVitalSign> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(ThoracicSurgeryVitalSign::patientName, String.CASE_INSENSITIVE_ORDER);
            case "recordedOn" -> Comparator.comparing(ThoracicSurgeryVitalSign::recordedOn, String.CASE_INSENSITIVE_ORDER);
            case "pulse" -> Comparator.comparingLong(row -> Long.parseLong(row.pulse()));
            case "systolic" -> Comparator.comparingLong(row -> Long.parseLong(row.systolic()));
            case "diastolic" -> Comparator.comparingLong(row -> Long.parseLong(row.diastolic()));
            case "oxygen" -> Comparator.comparingLong(row -> Long.parseLong(row.oxygen()));
            case "recordedBy" -> Comparator.comparing(ThoracicSurgeryVitalSign::recordedBy, String.CASE_INSENSITIVE_ORDER);
            case "notes" -> Comparator.comparing(ThoracicSurgeryVitalSign::notes, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(ThoracicSurgeryVitalSign::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Recorded on",
                "Pulse",
                "Systolic pressure",
                "Diastolic pressure",
                "Oxygen percent",
                "Recorded by",
                "Notes"));
        for (ThoracicSurgeryVitalSign row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
