package com.medicore.modules.gastroenterology.procedure;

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
public final class GastroenterologyProcedureService {
    public static final List<String> CONSENT_OPTIONS = List.of("Pending", "Signed", "Refused");

    private final Table<GastroenterologyProcedure> table;

    public GastroenterologyProcedureService(Path dataDir) {
        table = new Table<>(dataDir, "gastroenterology-procedures", GastroenterologyProcedure::encode, GastroenterologyProcedure::decode);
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

    public GastroenterologyProcedure create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        GastroenterologyProcedure row = GastroenterologyProcedure.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<GastroenterologyProcedure> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            GastroenterologyProcedure row = GastroenterologyProcedure.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<GastroenterologyProcedure> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<GastroenterologyProcedure> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<GastroenterologyProcedure> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<GastroenterologyProcedure> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<GastroenterologyProcedure> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<GastroenterologyProcedure> search(Map<String, String> filters, int page) {
        Comparator<GastroenterologyProcedure> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<GastroenterologyProcedure> rows = table.all().stream()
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

    private static Comparator<GastroenterologyProcedure> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(GastroenterologyProcedure::patientName, String.CASE_INSENSITIVE_ORDER);
            case "procedureName" -> Comparator.comparing(GastroenterologyProcedure::procedureName, String.CASE_INSENSITIVE_ORDER);
            case "scheduledOn" -> Comparator.comparing(GastroenterologyProcedure::scheduledOn, String.CASE_INSENSITIVE_ORDER);
            case "surgeon" -> Comparator.comparing(GastroenterologyProcedure::surgeon, String.CASE_INSENSITIVE_ORDER);
            case "theatre" -> Comparator.comparingLong(row -> Long.parseLong(row.theatre()));
            case "estimate" -> Comparator.comparing(row -> Validate.amount(row.estimate()));
            case "consent" -> Comparator.comparing(GastroenterologyProcedure::consent, String.CASE_INSENSITIVE_ORDER);
            case "notes" -> Comparator.comparing(GastroenterologyProcedure::notes, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(GastroenterologyProcedure::id);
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
        for (GastroenterologyProcedure row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
