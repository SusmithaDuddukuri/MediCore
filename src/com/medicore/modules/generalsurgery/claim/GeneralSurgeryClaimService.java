package com.medicore.modules.generalsurgery.claim;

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
public final class GeneralSurgeryClaimService {
    public static final List<String> STAGE_OPTIONS = List.of("Filed", "Review", "Settled", "Rejected");

    private final Table<GeneralSurgeryClaim> table;

    public GeneralSurgeryClaimService(Path dataDir) {
        table = new Table<>(dataDir, "general-surgery-insurance-claims", GeneralSurgeryClaim::encode, GeneralSurgeryClaim::decode);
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

    public GeneralSurgeryClaim create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        GeneralSurgeryClaim row = GeneralSurgeryClaim.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<GeneralSurgeryClaim> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            GeneralSurgeryClaim row = GeneralSurgeryClaim.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<GeneralSurgeryClaim> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<GeneralSurgeryClaim> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<GeneralSurgeryClaim> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<GeneralSurgeryClaim> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<GeneralSurgeryClaim> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<GeneralSurgeryClaim> search(Map<String, String> filters, int page) {
        Comparator<GeneralSurgeryClaim> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<GeneralSurgeryClaim> rows = table.all().stream()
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

    private static Comparator<GeneralSurgeryClaim> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(GeneralSurgeryClaim::patientName, String.CASE_INSENSITIVE_ORDER);
            case "insurer" -> Comparator.comparing(GeneralSurgeryClaim::insurer, String.CASE_INSENSITIVE_ORDER);
            case "policyNumber" -> Comparator.comparing(GeneralSurgeryClaim::policyNumber, String.CASE_INSENSITIVE_ORDER);
            case "filedOn" -> Comparator.comparing(GeneralSurgeryClaim::filedOn, String.CASE_INSENSITIVE_ORDER);
            case "claimed" -> Comparator.comparing(row -> Validate.amount(row.claimed()));
            case "approved" -> Comparator.comparing(row -> Validate.amount(row.approved()));
            case "stage" -> Comparator.comparing(GeneralSurgeryClaim::stage, String.CASE_INSENSITIVE_ORDER);
            case "remarks" -> Comparator.comparing(GeneralSurgeryClaim::remarks, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(GeneralSurgeryClaim::id);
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
        for (GeneralSurgeryClaim row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
