package com.medicore.data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/** Shared field checks. Each records the first problem found for a field. */
public final class Validate {
    private Validate() { }

    public static void text(Map<String, String> errors, String key, String value, int max) {
        if (value.isBlank()) errors.put(key, "This field is required");
        else if (value.length() > max) errors.put(key, "Use at most " + max + " characters");
    }

    public static void number(Map<String, String> errors, String key, String value, long min, long max) {
        try {
            long n = Long.parseLong(value);
            if (n < min || n > max) errors.put(key, "Enter a number from " + min + " to " + max);
        } catch (NumberFormatException e) {
            errors.put(key, "Enter a whole number");
        }
    }

    public static void money(Map<String, String> errors, String key, String value) {
        if (!value.matches("\\d{1,9}(\\.\\d{1,2})?")) errors.put(key, "Enter an amount such as 1500 or 1500.50");
    }

    public static void date(Map<String, String> errors, String key, String value) {
        try { LocalDate.parse(value); }
        catch (DateTimeParseException e) { errors.put(key, "Enter a valid date"); }
    }

    public static void time(Map<String, String> errors, String key, String value) {
        try { LocalTime.parse(value); }
        catch (DateTimeParseException e) { errors.put(key, "Enter a valid time"); }
    }

    public static void choice(Map<String, String> errors, String key, String value, List<String> allowed) {
        if (!allowed.contains(value)) errors.put(key, "Choose one of the listed options");
    }

    public static void phone(Map<String, String> errors, String key, String value) {
        if (!value.matches("\\+?[0-9 -]{7,15}")) errors.put(key, "Enter a phone number of 7 to 15 digits");
    }

    public static void email(Map<String, String> errors, String key, String value) {
        if (!value.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) errors.put(key, "Enter a valid email address");
    }

    public static BigDecimal amount(String value) {
        try { return new BigDecimal(value); }
        catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }
}
