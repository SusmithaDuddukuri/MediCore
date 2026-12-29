package com.medicore.modules.sportsmedicine.referral;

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

/** Business rules for referrals. */
public final class SportsMedicineReferralService {
    public static final List<String> URGENCY_OPTIONS = List.of("Routine", "Soon", "Immediate");

    private final Table<SportsMedicineReferral> table;

    public SportsMedicineReferralService(Path dataDir) {
        table = new Table<>(dataDir, "sports-medicine-referrals", SportsMedicineReferral::encode, SportsMedicineReferral::decode);
    }

    public Map<String, String> validate(Map<String, String> form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.text(errors, "patientName", value(form, "patientName"), 120);
        Validate.text(errors, "referredTo", value(form, "referredTo"), 120);
        Validate.date(errors, "referredOn", value(form, "referredOn"));
        Validate.choice(errors, "urgency", value(form, "urgency"), URGENCY_OPTIONS);
        Validate.text(errors, "referrer", value(form, "referrer"), 120);
        Validate.email(errors, "replyEmail", value(form, "replyEmail"));
        Validate.phone(errors, "contactPhone", value(form, "contactPhone"));
        Validate.text(errors, "summary", value(form, "summary"), 1000);
        return errors;
    }

    private static String value(Map<String, String> form, String key) {
        return form.getOrDefault(key, "").trim();
    }

    public SportsMedicineReferral create(Map<String, String> form) {
        requireValid(form);
        long id = table.nextId();
        SportsMedicineReferral row = SportsMedicineReferral.fromForm(id, form);
        table.save(id, row);
        return row;
    }

    public Optional<SportsMedicineReferral> update(long id, Map<String, String> form) {
        requireValid(form);
        synchronized (table) {
            if (table.find(id).isEmpty()) return Optional.empty();
            SportsMedicineReferral row = SportsMedicineReferral.fromForm(id, form);
            table.save(id, row);
            return Optional.of(row);
        }
    }

    private void requireValid(Map<String, String> form) {
        Map<String, String> errors = validate(form);
        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
    }

    public Optional<SportsMedicineReferral> find(long id) { return table.find(id); }

    public boolean delete(long id) { return table.delete(id); }

    public Page<SportsMedicineReferral> search(String query, String sort, String direction, int page) {
        String wanted = query.toLowerCase(Locale.ROOT);
        Comparator<SportsMedicineReferral> order = order(sort);
        if ("desc".equals(direction)) order = order.reversed();
        List<SportsMedicineReferral> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(order)
                .toList();
        return Page.of(rows, page);
    }

    public List<SportsMedicineReferral> all() { return table.all(); }

    /** Search plus the drop-down and date-range filters of the list screen. */
    public Page<SportsMedicineReferral> search(Map<String, String> filters, int page) {
        Comparator<SportsMedicineReferral> order = order(filters.getOrDefault("sort", ""));
        if ("desc".equals(filters.get("dir"))) order = order.reversed();
        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
        List<SportsMedicineReferral> rows = table.all().stream()
                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                .filter(row -> matches(filters.get("urgency"),
                        row.urgency()))
                .filter(row -> onOrAfter(filters.get("from"),
                        row.referredOn()))
                .filter(row -> onOrBefore(filters.get("to"),
                        row.referredOn()))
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

    private static Comparator<SportsMedicineReferral> order(String sort) {
        return switch (sort) {
            case "patientName" -> Comparator.comparing(SportsMedicineReferral::patientName, String.CASE_INSENSITIVE_ORDER);
            case "referredTo" -> Comparator.comparing(SportsMedicineReferral::referredTo, String.CASE_INSENSITIVE_ORDER);
            case "referredOn" -> Comparator.comparing(SportsMedicineReferral::referredOn, String.CASE_INSENSITIVE_ORDER);
            case "urgency" -> Comparator.comparing(SportsMedicineReferral::urgency, String.CASE_INSENSITIVE_ORDER);
            case "referrer" -> Comparator.comparing(SportsMedicineReferral::referrer, String.CASE_INSENSITIVE_ORDER);
            case "replyEmail" -> Comparator.comparing(SportsMedicineReferral::replyEmail, String.CASE_INSENSITIVE_ORDER);
            case "contactPhone" -> Comparator.comparing(SportsMedicineReferral::contactPhone, String.CASE_INSENSITIVE_ORDER);
            case "summary" -> Comparator.comparing(SportsMedicineReferral::summary, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingLong(SportsMedicineReferral::id);
        };
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder(Csv.line(
                "Id",
                "Patient name",
                "Referred to",
                "Referred on",
                "Urgency",
                "Referrer",
                "Reply email",
                "Contact phone",
                "Summary"));
        for (SportsMedicineReferral row : table.all()) {
            csv.append(Csv.line((Object[]) row.encode()));
        }
        return csv.toString();
    }
}
