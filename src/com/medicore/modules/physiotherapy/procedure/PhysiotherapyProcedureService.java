package com.medicore.modules.physiotherapy.procedure;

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
public final class PhysiotherapyProcedureService {
    public static final List<String> CONSENT_OPTIONS = List.of("Pending", "Signed", "Refused");

    private final Table<PhysiotherapyProcedure> table;

    public PhysiotherapyProcedureService(Path dataDir) {
        table = new Table<>(dataDir, "physiotherapy-procedures", PhysiotherapyProcedure::encode, PhysiotherapyProcedure::decode);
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

    public PhysiotherapyProcedure create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        PhysiotherapyProcedure row = PhysiotherapyProcedure.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<PhysiotherapyProcedure> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            PhysiotherapyProcedure row = PhysiotherapyProcedure.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<PhysiotherapyProcedure> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<PhysiotherapyProcedure> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<PhysiotherapyProcedure> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<PhysiotherapyProcedure> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<PhysiotherapyProcedure> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<PhysiotherapyProcedure> search(Map<String, String> filters, int page) {
        Comparator<PhysiotherapyProcedure> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<PhysiotherapyProcedure> rows = table.all().stream()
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

    private static Comparator<PhysiotherapyProcedure> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(PhysiotherapyProcedure::patientName, String.CASE_INSENSITIVE_ORDER);
            case "procedureName" -> Comparator.comparing(PhysiotherapyProcedure::procedureName, String.CASE_INSENSITIVE_ORDER);
            case "scheduledOn" -> Comparator.comparing(PhysiotherapyProcedure::scheduledOn, String.CASE_INSENSITIVE_ORDER);
            case "surgeon" -> Comparator.comparing(PhysiotherapyProcedure::surgeon, String.CASE_INSENSITIVE_ORDER);
            case "theatre" -> Comparator.comparingLong(row -> Long.parseLong(row.theatre()));
            case "estimate" -> Comparator.comparing(row -> Validate.amount(row.estimate()));
            case "consent" -> Comparator.comparing(PhysiotherapyProcedure::consent, String.CASE_INSENSITIVE_ORDER);
            case "notes" -> Comparator.comparing(PhysiotherapyProcedure::notes, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(PhysiotherapyProcedure::id);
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
        for (PhysiotherapyProcedure row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
