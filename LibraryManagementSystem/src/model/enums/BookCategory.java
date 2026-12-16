package model.enums;

/**
 * Standard categories for library book classification.
 */
public enum BookCategory {
    COMPUTER_SCIENCE("Computer Science & IT"),
    MATHEMATICS("Mathematics"),
    PHYSICS("Physics"),
    CHEMISTRY("Chemistry"),
    BIOLOGY("Biology & Life Sciences"),
    ENGINEERING("Engineering & Technology"),
    BUSINESS("Business & Economics"),
    LITERATURE("Literature & Fiction"),
    HISTORY("History & Philosophy"),
    LAW("Law & Political Science"),
    MEDICINE("Medicine & Health"),
    GENERAL("General Reference");

    private final String displayName;

    BookCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    /**
     * Resolves a BookCategory from a string (case-insensitive display name or enum
     * name).
     * Defaults to GENERAL if not found.
     */
    public static BookCategory fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return GENERAL;
        }
        for (BookCategory category : values()) {
            if (category.name().equalsIgnoreCase(text.trim()) ||
                    category.displayName.equalsIgnoreCase(text.trim())) {
                return category;
            }
        }
        return GENERAL;
    }
}