package com.medicore.modules.dermatology.procedure;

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

/** Business rules for procedures. */
public final class DermatologyProcedureService {
    public static final List<String> CONSENT_OPTIONS = List.of("Pending", "Signed", "Refused");

    private final Table<DermatologyProcedure> table;

    public DermatologyProcedureService(Path dataDir) {
        table = new Table<>(dataDir, "dermatology-procedures", DermatologyProcedure::encode, DermatologyProcedure::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.text(errors, "procedureName", value(form, "procedureName"), 120);
        Validate.date(errors, "scheduledOn", value(form, "scheduledOn"));
        Validate.text(errors, "surgeon", value(form, "surgeon"), 120);
        Validate.number(errors, "theatre", value(form, "theatre"), 0, 100000);
        Validate.money(errors, "estimate", value(form, "estimate"));
        Validate.choice(errors, "consent", value(form, "consent"), CONSENT_OPTIONS);
        Validate.text(errors, "notes", value(form, "notes"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public DermatologyProcedure create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        DermatologyProcedure row = DermatologyProcedure.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<DermatologyProcedure> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            DermatologyProcedure row = DermatologyProcedure.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<DermatologyProcedure> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<DermatologyProcedure> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<DermatologyProcedure> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<DermatologyProcedure> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<DermatologyProcedure> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<DermatologyProcedure> search(Map<String, String> filters, int page) {
        Comparator<DermatologyProcedure> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<DermatologyProcedure> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("consent"),
                        row.consent()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.scheduledOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.scheduledOn()))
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

    private static Comparator<DermatologyProcedure> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(DermatologyProcedure::patientName, String.CASE_INSENSITIVE_ORDER);
            case "procedureName" -> Comparator.comparing(DermatologyProcedure::procedureName, String.CASE_INSENSITIVE_ORDER);
            case "scheduledOn" -> Comparator.comparing(DermatologyProcedure::scheduledOn, String.CASE_INSENSITIVE_ORDER);
            case "surgeon" -> Comparator.comparing(DermatologyProcedure::surgeon, String.CASE_INSENSITIVE_ORDER);
            case "theatre" -> Comparator.comparingLong(row -> Long.parseLong(row.theatre()));
            case "estimate" -> Comparator.comparing(row -> Validate.amount(row.estimate()));
            case "consent" -> Comparator.comparing(DermatologyProcedure::consent, String.CASE_INSENSITIVE_ORDER);
            case "notes" -> Comparator.comparing(DermatologyProcedure::notes, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(DermatologyProcedure::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Procedure name",
                "Scheduled on",
                "Surgeon",
                "Theatre number",
                "Estimate",
                "Consent",
                "Notes"));
        for (DermatologyProcedure row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
