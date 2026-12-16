package model.enums;

/**
 * Represents the status of a borrowing transaction.
 */
public enum TransactionStatus {
    BORROWED("Borrowed / Active"),
    RETURNED("Returned"),
    OVERDUE("Overdue");

    private final String displayName;

    TransactionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static TransactionStatus fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return BORROWED;
        }
        for (TransactionStatus status : values()) {
            if (status.name().equalsIgnoreCase(text.trim()) ||
                    status.displayName.equalsIgnoreCase(text.trim())) {
                return status;
            }
        }
        return BORROWED;
    }
}