package com.medicore.modules.thoracicsurgery.prescription;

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

/** Business rules for prescriptions. */
public final class ThoracicSurgeryPrescriptionService {

    private final Table<ThoracicSurgeryPrescription> table;

    public ThoracicSurgeryPrescriptionService(Path dataDir) {
        table = new Table<>(dataDir, "thoracic-surgery-prescriptions", ThoracicSurgeryPrescription::encode, ThoracicSurgeryPrescription::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.text(errors, "medicine", value(form, "medicine"), 120);
        Validate.text(errors, "dosage", value(form, "dosage"), 120);
        Validate.number(errors, "timesPerDay", value(form, "timesPerDay"), 0, 100000);
        Validate.number(errors, "days", value(form, "days"), 0, 100000);
        Validate.date(errors, "startDate", value(form, "startDate"));
        Validate.text(errors, "prescriber", value(form, "prescriber"), 120);
        Validate.text(errors, "instructions", value(form, "instructions"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public ThoracicSurgeryPrescription create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        ThoracicSurgeryPrescription row = ThoracicSurgeryPrescription.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<ThoracicSurgeryPrescription> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            ThoracicSurgeryPrescription row = ThoracicSurgeryPrescription.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<ThoracicSurgeryPrescription> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<ThoracicSurgeryPrescription> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<ThoracicSurgeryPrescription> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<ThoracicSurgeryPrescription> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<ThoracicSurgeryPrescription> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<ThoracicSurgeryPrescription> search(Map<String, String> filters, int page) {
        Comparator<ThoracicSurgeryPrescription> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<ThoracicSurgeryPrescription> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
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

    private static Comparator<ThoracicSurgeryPrescription> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(ThoracicSurgeryPrescription::patientName, String.CASE_INSENSITIVE_ORDER);
            case "medicine" -> Comparator.comparing(ThoracicSurgeryPrescription::medicine, String.CASE_INSENSITIVE_ORDER);
            case "dosage" -> Comparator.comparing(ThoracicSurgeryPrescription::dosage, String.CASE_INSENSITIVE_ORDER);
            case "timesPerDay" -> Comparator.comparingLong(row -> Long.parseLong(row.timesPerDay()));
            case "days" -> Comparator.comparingLong(row -> Long.parseLong(row.days()));
            case "startDate" -> Comparator.comparing(ThoracicSurgeryPrescription::startDate, String.CASE_INSENSITIVE_ORDER);
            case "prescriber" -> Comparator.comparing(ThoracicSurgeryPrescription::prescriber, String.CASE_INSENSITIVE_ORDER);
            case "instructions" -> Comparator.comparing(ThoracicSurgeryPrescription::instructions, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(ThoracicSurgeryPrescription::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Medicine",
                "Dosage",
                "Times per day",
                "Days",
                "Start date",
                "Prescriber",
                "Instructions"));
        for (ThoracicSurgeryPrescription row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
