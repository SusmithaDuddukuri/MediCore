package com.medicore.modules.gastroenterology.claim;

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

/** Business rules for insurance claims. */
public final class GastroenterologyClaimService {
    public static final List<String> STAGE_OPTIONS = List.of("Filed", "Review", "Settled", "Rejected");

    private final Table<GastroenterologyClaim> table;

    public GastroenterologyClaimService(Path dataDir) {
        table = new Table<>(dataDir, "gastroenterology-insurance-claims", GastroenterologyClaim::encode, GastroenterologyClaim::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.text(errors, "insurer", value(form, "insurer"), 120);
        Validate.text(errors, "policyNumber", value(form, "policyNumber"), 120);
        Validate.date(errors, "filedOn", value(form, "filedOn"));
        Validate.money(errors, "claimed", value(form, "claimed"));
        Validate.money(errors, "approved", value(form, "approved"));
        Validate.choice(errors, "stage", value(form, "stage"), STAGE_OPTIONS);
        Validate.text(errors, "remarks", value(form, "remarks"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public GastroenterologyClaim create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        GastroenterologyClaim row = GastroenterologyClaim.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<GastroenterologyClaim> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            GastroenterologyClaim row = GastroenterologyClaim.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<GastroenterologyClaim> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<GastroenterologyClaim> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<GastroenterologyClaim> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<GastroenterologyClaim> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<GastroenterologyClaim> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<GastroenterologyClaim> search(Map<String, String> filters, int page) {
        Comparator<GastroenterologyClaim> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<GastroenterologyClaim> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("stage"),
                        row.stage()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.filedOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.filedOn()))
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

    private static Comparator<GastroenterologyClaim> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(GastroenterologyClaim::patientName, String.CASE_INSENSITIVE_ORDER);
            case "insurer" -> Comparator.comparing(GastroenterologyClaim::insurer, String.CASE_INSENSITIVE_ORDER);
            case "policyNumber" -> Comparator.comparing(GastroenterologyClaim::policyNumber, String.CASE_INSENSITIVE_ORDER);
            case "filedOn" -> Comparator.comparing(GastroenterologyClaim::filedOn, String.CASE_INSENSITIVE_ORDER);
            case "claimed" -> Comparator.comparing(row -> Validate.amount(row.claimed()));
            case "approved" -> Comparator.comparing(row -> Validate.amount(row.approved()));
            case "stage" -> Comparator.comparing(GastroenterologyClaim::stage, String.CASE_INSENSITIVE_ORDER);
            case "remarks" -> Comparator.comparing(GastroenterologyClaim::remarks, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(GastroenterologyClaim::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Insurer",
                "Policy number",
                "Filed on",
                "Claimed amount",
                "Approved amount",
                "Stage",
                "Remarks"));
        for (GastroenterologyClaim row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
