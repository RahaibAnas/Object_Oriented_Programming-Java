package model;

/**
 * Represents one book TITLE in the library.
 * A single Book object stands for many physical copies,
 * tracked through totalCopies and availableCopies.
 */
public class Book extends LibraryItem {

    private String author;
    private String isbn;
    private int totalCopies;
    private int availableCopies;

    public Book(String itemId, String title, String author, String isbn, int totalCopies) {
        super(itemId, title);      // initialise the parent part (id, title)
        setAuthor(author);
        setIsbn(isbn);
        if (totalCopies <= 0) {
            throw new IllegalArgumentException("Total copies must be greater than zero.");
        }
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;   // a new book: all copies on the shelf
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be empty.");
        }
        this.isbn = isbn;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    /**
     * Changes the number of physical copies of this title.
     * Rule: totalCopies can never drop below the copies currently issued.
     * Issued copies stay with the members, so availableCopies
     * is recalculated to keep the inventory consistent.
     */
    public void setTotalCopies(int newTotalCopies) {
        if (newTotalCopies <= 0) {
            throw new IllegalArgumentException("Total copies must be greater than zero.");
        }
        int issuedCopies = getIssuedCopies();
        if (newTotalCopies < issuedCopies) {
            throw new IllegalArgumentException(
                    "Total copies (" + newTotalCopies
                    + ") cannot be less than currently issued copies (" + issuedCopies + ").");
        }
        this.totalCopies = newTotalCopies;
        this.availableCopies = newTotalCopies - issuedCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int newAvailableCopies) {
        if (newAvailableCopies < 0) {
            throw new IllegalArgumentException("Available copies cannot be negative.");
        }
        if (newAvailableCopies > totalCopies) {
            throw new IllegalArgumentException("Available copies cannot exceed total copies.");
        }
        this.availableCopies = newAvailableCopies;
    }

    /**
     * Copies currently borrowed by members.
     */
    public int getIssuedCopies() {
        return totalCopies - availableCopies;
    }

    /**
     * Records that one physical copy has been issued to a member.
     */
    public void issueCopy() {
        if (availableCopies <= 0) {
            throw new IllegalStateException(
                    "No copy of '" + getTitle() + "' is currently available to issue.");
        }
        availableCopies--;
    }

    /**
     * Records that one physical copy has been returned by a member.
     */
    public void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException(
                    "All copies of '" + getTitle() + "' are already in the library.");
        }
        availableCopies++;
    }

    @Override
    public String getItemType() {
        return "Book";
    }

    @Override
    public String toString() {
        return getItemId() + " | " + getTitle() + " | " + author
                + " | Available: " + availableCopies + "/" + totalCopies;
    }
}