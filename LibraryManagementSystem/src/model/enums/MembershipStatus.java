package model.enums;

/**
 * Represents the account status of a registered library member.
 */
public enum MembershipStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    SUSPENDED("Suspended");

    private final String displayName;

    MembershipStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static MembershipStatus fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return ACTIVE;
        }
        for (MembershipStatus status : values()) {
            if (status.name().equalsIgnoreCase(text.trim()) ||
                    status.displayName.equalsIgnoreCase(text.trim())) {
                return status;
            }
        }
        return ACTIVE;
    }
}