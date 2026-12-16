package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for handling LocalDate formatting, parsing, due date calculation,
 * and overdue day computation across the Library Management System.
 */
public final class DateUtil {

    // Standard ISO-style display format (YYYY-MM-DD) for consistency in tables and forms
    private static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_DATE_PATTERN);

    // Private constructor prevents instantiation of utility class
    private DateUtil() {
        throw new UnsupportedOperationException("DateUtil is a utility class and cannot be instantiated.");
    }

    /**
     * Returns today's system date.
     *
     * @return current LocalDate
     */
    public static LocalDate today() {
        return LocalDate.now();
    }

    /**
     * Formats a LocalDate into a standard "yyyy-MM-dd" string.
     * Returns "N/A" if the date is null (e.g., a book not yet returned).
     *
     * @param date the LocalDate to format
     * @return formatted date string or "N/A"
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "N/A";
        }
        return date.format(FORMATTER);
    }

    /**
     * Parses a date string in "yyyy-MM-dd" format into a LocalDate object.
     *
     * @param dateStr the string to parse
     * @return parsed LocalDate, or null if invalid/empty
     */
    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty() || "N/A".equalsIgnoreCase(dateStr.trim())) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr.trim(), FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Checks whether a string is a valid date in "yyyy-MM-dd" format.
     *
     * @param dateStr the string to validate
     * @return true if valid date format, false otherwise
     */
    public static boolean isValidDate(String dateStr) {
        return parseDate(dateStr) != null;
    }

    /**
     * Calculates the due date by adding the borrowing period (in days) to the borrow date.
     *
     * @param borrowDate      the date the book was borrowed
     * @param borrowingDays   number of days allowed (e.g., 14 days)
     * @return calculated due LocalDate
     */
    public static LocalDate calculateDueDate(LocalDate borrowDate, int borrowingDays) {
        if (borrowDate == null) {
            throw new IllegalArgumentException("Borrow date cannot be null.");
        }
        if (borrowingDays <= 0) {
            throw new IllegalArgumentException("Borrowing days must be greater than zero.");
        }
        return borrowDate.plusDays(borrowingDays);
    }

    /**
     * Calculates the number of overdue days between the due date and the effective return date.
     * If the book is returned on or before the due date, returns 0.
     *
     * @param dueDate    the date the book was due
     * @param returnDate the actual return date (if null, uses today's date for active loans)
     * @return number of overdue days (0 if not overdue)
     */
    public static long calculateOverdueDays(LocalDate dueDate, LocalDate returnDate) {
        if (dueDate == null) {
            return 0;
        }
        LocalDate effectiveComparisonDate = (returnDate != null) ? returnDate : LocalDate.now();
        if (!effectiveComparisonDate.isAfter(dueDate)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, effectiveComparisonDate);
    }

    /**
     * Checks if a loan is currently overdue.
     *
     * @param dueDate    the due date of the loan
     * @param returnDate the actual return date (null if still borrowed)
     * @return true if overdue days > 0
     */
    public static boolean isOverdue(LocalDate dueDate, LocalDate returnDate) {
        return calculateOverdueDays(dueDate, returnDate) > 0;
    }
}