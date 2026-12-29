package com.medicore.modules.palliativecare.discharge;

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

/** Business rules for discharges. */
public final class PalliativeCareDischargeService {
    public static final List<String> OUTCOME_OPTIONS = List.of("Recovered", "Improved", "Transferred");

    private final Table<PalliativeCareDischarge> table;

    public PalliativeCareDischargeService(Path dataDir) {
        table = new Table<>(dataDir, "palliative-care-discharges", PalliativeCareDischarge::encode, PalliativeCareDischarge::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.date(errors, "dischargedOn", value(form, "dischargedOn"));
        Validate.text(errors, "doctor", value(form, "doctor"), 120);
        Validate.choice(errors, "outcome", value(form, "outcome"), OUTCOME_OPTIONS);
        Validate.number(errors, "followUpDays", value(form, "followUpDays"), 0, 100000);
        Validate.money(errors, "finalAmount", value(form, "finalAmount"));
        Validate.phone(errors, "contactPhone", value(form, "contactPhone"));
        Validate.text(errors, "summary", value(form, "summary"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public PalliativeCareDischarge create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        PalliativeCareDischarge row = PalliativeCareDischarge.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<PalliativeCareDischarge> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            PalliativeCareDischarge row = PalliativeCareDischarge.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<PalliativeCareDischarge> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<PalliativeCareDischarge> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<PalliativeCareDischarge> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<PalliativeCareDischarge> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<PalliativeCareDischarge> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<PalliativeCareDischarge> search(Map<String, String> filters, int page) {
        Comparator<PalliativeCareDischarge> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<PalliativeCareDischarge> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("outcome"),
                        row.outcome()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.dischargedOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.dischargedOn()))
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

    private static Comparator<PalliativeCareDischarge> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(PalliativeCareDischarge::patientName, String.CASE_INSENSITIVE_ORDER);
            case "dischargedOn" -> Comparator.comparing(PalliativeCareDischarge::dischargedOn, String.CASE_INSENSITIVE_ORDER);
            case "doctor" -> Comparator.comparing(PalliativeCareDischarge::doctor, String.CASE_INSENSITIVE_ORDER);
            case "outcome" -> Comparator.comparing(PalliativeCareDischarge::outcome, String.CASE_INSENSITIVE_ORDER);
            case "followUpDays" -> Comparator.comparingLong(row -> Long.parseLong(row.followUpDays()));
            case "finalAmount" -> Comparator.comparing(row -> Validate.amount(row.finalAmount()));
            case "contactPhone" -> Comparator.comparing(PalliativeCareDischarge::contactPhone, String.CASE_INSENSITIVE_ORDER);
            case "summary" -> Comparator.comparing(PalliativeCareDischarge::summary, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(PalliativeCareDischarge::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Discharged on",
                "Doctor",
                "Outcome",
                "Follow-up in days",
                "Final amount",
                "Contact phone",
                "Summary"));
        for (PalliativeCareDischarge row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
