package model;

/**
 * Abstract parent class for every item the library can hold.
 * It defines the shared structure (id and title) but cannot be
 * instantiated on its own — every concrete item must say what it is.
 */
public abstract class LibraryItem {

    private String itemId;
    private String title;

    /**
     * Constructor used by subclasses (currently Book).
     * It reuses the setters so all validation lives in one place.
     */
    public LibraryItem(String itemId, String title) {
        setItemId(itemId);
        setTitle(title);
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        this.itemId = itemId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title;
    }

    /**
     * Every library item must report its own type.
     * Implemented by subclasses — this is polymorphism.
     */
    public abstract String getItemType();
}