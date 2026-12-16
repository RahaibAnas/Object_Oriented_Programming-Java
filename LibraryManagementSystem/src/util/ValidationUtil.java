package util;

import java.time.Year;
import java.util.regex.Pattern;

/**
 * Utility class providing centralized validation rules for books, members,
 * and library settings.
 */
public final class ValidationUtil {

    // Regex for standard email addresses
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    // Regex for phone numbers: allows optional +, spaces, hyphens, and 7 to 15
    // digits
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?[0-9\\-\\s()]{7,20}$");

    // Regex for cleaned ISBN (supports 10 or 13 digits, allowing 'X' at the end of
    // ISBN-10)
    private static final Pattern ISBN_CLEAN_PATTERN = Pattern.compile(
            "^(?:\\d{9}[\\dXx]|\\d{13})$");

    private ValidationUtil() {
        throw new UnsupportedOperationException("ValidationUtil is a utility class and cannot be instantiated.");
    }

    /**
     * Checks if a string is null or contains only whitespace.
     *
     * @param input string to test
     * @return true if null or blank
     */
    public static boolean isNullOrBlank(String input) {
        return input == null || input.trim().isEmpty();
    }

    /**
     * Safely trims a string, returning an empty string if null.
     *
     * @param input string to clean
     * @return trimmed string
     */
    public static String cleanString(String input) {
        return input == null ? "" : input.trim();
    }

    /**
     * Validates an ISBN string (supports ISBN-10 and ISBN-13, with or without
     * hyphens/spaces).
     *
     * @param isbn the ISBN string to validate
     * @return true if valid ISBN format
     */
    public static boolean isValidISBN(String isbn) {
        if (isNullOrBlank(isbn)) {
            return false;
        }
        // Remove hyphens and spaces before checking digits
        String normalized = normalizeISBN(isbn);
        return ISBN_CLEAN_PATTERN.matcher(normalized).matches();
    }

    /**
     * Normalizes an ISBN by stripping spaces and hyphens and converting to
     * uppercase.
     * Ensures that "978-0-13-468599-1" and "9780134685991" are recognized as
     * identical.
     *
     * @param isbn raw ISBN input
     * @return normalized ISBN string
     */
    public static String normalizeISBN(String isbn) {
        if (isbn == null) {
            return "";
        }
        return isbn.replaceAll("[\\s\\-]", "").toUpperCase();
    }

    /**
     * Validates an email address format.
     *
     * @param email email string
     * @return true if valid email
     */
    public static boolean isValidEmail(String email) {
        if (isNullOrBlank(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates a phone number format (requires at least 7 actual digits).
     *
     * @param phone phone string
     * @return true if valid phone number
     */
    public static boolean isValidPhone(String phone) {
        if (isNullOrBlank(phone)) {
            return false;
        }
        String trimmed = phone.trim();
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            return false;
        }
        // Ensure there are at least 7 numeric digits
        String digitsOnly = trimmed.replaceAll("\\D", "");
        return digitsOnly.length() >= 7 && digitsOnly.length() <= 15;
    }

    /**
     * Validates that a publication year is reasonable (between 1450 and current
     * year + 1).
     *
     * @param year publication year
     * @return true if within valid range
     */
    public static boolean isValidPublicationYear(int year) {
        int currentYear = Year.now().getValue();
        return year >= 1450 && year <= (currentYear + 1);
    }

    /**
     * Safely parses a positive integer from text (used for copies, year, settings).
     *
     * @param text         input string
     * @param defaultValue value to return if parsing fails
     * @return parsed integer or defaultValue
     */
    public static int parseIntOrDefault(String text, int defaultValue) {
        if (isNullOrBlank(text)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Safely parses a non-negative double from text (used for fine per day).
     *
     * @param text         input string
     * @param defaultValue value to return if parsing fails
     * @return parsed double or defaultValue
     */
    public static double parseDoubleOrDefault(String text, double defaultValue) {
        if (isNullOrBlank(text)) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}