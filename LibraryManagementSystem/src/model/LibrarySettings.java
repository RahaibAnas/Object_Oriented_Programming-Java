package model;

import util.ValidationUtil;
import java.io.Serializable;

/**
 * Represents system-wide library configuration settings.
 */
public class LibrarySettings implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String DEFAULT_LIBRARY_NAME = "Central Academic Library";
    public static final double DEFAULT_FINE_PER_DAY = 10.0; // Rs. 10.0 per day
    public static final int DEFAULT_BORROWING_PERIOD_DAYS = 14;
    public static final int DEFAULT_MAX_BOOKS_PER_MEMBER = 5;

    private String libraryName;
    private double finePerDay;
    private int defaultBorrowingPeriodDays;
    private int maxBooksPerMember;
    private String dataStoragePath;

    public LibrarySettings() {
        this.libraryName = DEFAULT_LIBRARY_NAME;
        this.finePerDay = DEFAULT_FINE_PER_DAY;
        this.defaultBorrowingPeriodDays = DEFAULT_BORROWING_PERIOD_DAYS;
        this.maxBooksPerMember = DEFAULT_MAX_BOOKS_PER_MEMBER;
        this.dataStoragePath = "library_data";
    }

    public LibrarySettings(String libraryName, double finePerDay,
            int defaultBorrowingPeriodDays, int maxBooksPerMember, String dataStoragePath) {
        this.libraryName = ValidationUtil.isNullOrBlank(libraryName) ? DEFAULT_LIBRARY_NAME : libraryName.trim();
        this.finePerDay = Math.max(0.0, finePerDay);
        this.defaultBorrowingPeriodDays = Math.max(1, defaultBorrowingPeriodDays);
        this.maxBooksPerMember = Math.max(1, maxBooksPerMember);
        this.dataStoragePath = ValidationUtil.isNullOrBlank(dataStoragePath) ? "library_data" : dataStoragePath.trim();
    }

    public String getLibraryName() {
        return libraryName;
    }

    public void setLibraryName(String libraryName) {
        this.libraryName = ValidationUtil.isNullOrBlank(libraryName) ? DEFAULT_LIBRARY_NAME : libraryName.trim();
    }

    public double getFinePerDay() {
        return finePerDay;
    }

    public void setFinePerDay(double finePerDay) {
        this.finePerDay = Math.max(0.0, finePerDay);
    }

    public int getDefaultBorrowingPeriodDays() {
        return defaultBorrowingPeriodDays;
    }

    public void setDefaultBorrowingPeriodDays(int defaultBorrowingPeriodDays) {
        this.defaultBorrowingPeriodDays = Math.max(1, defaultBorrowingPeriodDays);
    }

    public int getMaxBooksPerMember() {
        return maxBooksPerMember;
    }

    public void setMaxBooksPerMember(int maxBooksPerMember) {
        this.maxBooksPerMember = Math.max(1, maxBooksPerMember);
    }

    public String getDataStoragePath() {
        return dataStoragePath;
    }

    public void setDataStoragePath(String dataStoragePath) {
        this.dataStoragePath = ValidationUtil.isNullOrBlank(dataStoragePath) ? "library_data" : dataStoragePath.trim();
    }

    @Override
    public String toString() {
        return libraryName + " (Fine: Rs." + finePerDay + "/day, Period: " + defaultBorrowingPeriodDays + " days)";
    }
}