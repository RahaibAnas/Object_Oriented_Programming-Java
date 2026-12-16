package model;

import model.enums.BookCategory;
import util.ValidationUtil;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a library book record.
 * Demonstrates Encapsulation, Interface Implementation, and Invariant
 * Protection.
 */
public class Book implements Serializable, Searchable, CsvExportable {

    private static final long serialVersionUID = 1L;

    private String bookId;
    private String isbn;
    private String title;
    private String author;
    private BookCategory category;
    private String publisher;
    private int publicationYear;
    private int totalCopies;
    private int availableCopies;
    private String shelfLocation;
    private String coverImagePath;

    /**
     * Default constructor for serialization.
     */
    public Book() {
        this.bookId = "";
        this.isbn = "";
        this.title = "";
        this.author = "";
        this.category = BookCategory.GENERAL;
        this.publisher = "";
        this.publicationYear = 2000;
        this.totalCopies = 1;
        this.availableCopies = 1;
        this.shelfLocation = "General";
        this.coverImagePath = "";
    }

    /**
     * Full Parameterized Constructor.
     */
    public Book(String bookId, String isbn, String title, String author, BookCategory category,
            String publisher, int publicationYear, int totalCopies, String shelfLocation,
            String coverImagePath) {
        this.bookId = ValidationUtil.cleanString(bookId);
        setIsbn(isbn);
        this.title = ValidationUtil.cleanString(title);
        this.author = ValidationUtil.cleanString(author);
        this.category = (category != null) ? category : BookCategory.GENERAL;
        this.publisher = ValidationUtil.cleanString(publisher);
        this.publicationYear = publicationYear;
        this.totalCopies = Math.max(1, totalCopies);
        this.availableCopies = this.totalCopies;
        this.shelfLocation = ValidationUtil.cleanString(shelfLocation);
        this.coverImagePath = ValidationUtil.cleanString(coverImagePath);
    }

    // --- Domain Business Logic & Invariants ---

    /**
     * Checks if this book has at least one copy available for checkout.
     */
    public boolean isAvailable() {
        return this.availableCopies > 0;
    }

    /**
     * Safely decrements available copies when borrowing.
     *
     * @return true if copy was successfully checked out, false if out of stock
     */
    public synchronized boolean borrowCopy() {
        if (this.availableCopies > 0) {
            this.availableCopies--;
            return true;
        }
        return false;
    }

    /**
     * Safely increments available copies when returned, up to totalCopies limit.
     *
     * @return true if copy was returned, false if already at max capacity
     */
    public synchronized boolean returnCopy() {
        if (this.availableCopies < this.totalCopies) {
            this.availableCopies++;
            return true;
        }
        return false;
    }

    /**
     * Adjusts total copies and recalculates available copies safely.
     */
    public synchronized void setTotalCopies(int newTotal) {
        if (newTotal < 1) {
            newTotal = 1;
        }
        int difference = newTotal - this.totalCopies;
        this.totalCopies = newTotal;
        this.availableCopies = Math.max(0, Math.min(this.totalCopies, this.availableCopies + difference));
    }

    // --- Getters & Setters ---

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = ValidationUtil.cleanString(bookId);
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = ValidationUtil.normalizeISBN(isbn);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = ValidationUtil.cleanString(title);
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = ValidationUtil.cleanString(author);
    }

    public BookCategory getCategory() {
        return category;
    }

    public void setCategory(BookCategory category) {
        this.category = (category != null) ? category : BookCategory.GENERAL;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = ValidationUtil.cleanString(publisher);
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = Math.max(0, Math.min(this.totalCopies, availableCopies));
    }

    public int getBorrowedCopies() {
        return Math.max(0, this.totalCopies - this.availableCopies);
    }

    public String getShelfLocation() {
        return shelfLocation;
    }

    public void setShelfLocation(String shelfLocation) {
        this.shelfLocation = ValidationUtil.cleanString(shelfLocation);
    }

    public String getCoverImagePath() {
        return coverImagePath;
    }

    public void setCoverImagePath(String coverImagePath) {
        this.coverImagePath = ValidationUtil.cleanString(coverImagePath);
    }

    // --- Interface Implementations ---

    @Override
    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return bookId.toLowerCase().contains(q) ||
                isbn.toLowerCase().contains(q) ||
                title.toLowerCase().contains(q) ||
                author.toLowerCase().contains(q) ||
                category.getDisplayName().toLowerCase().contains(q) ||
                publisher.toLowerCase().contains(q) ||
                shelfLocation.toLowerCase().contains(q);
    }

    @Override
    public String getCsvHeader() {
        return "Book ID,ISBN,Title,Author,Category,Publisher,Year,Total Copies,Available Copies,Shelf Location";
    }

    @Override
    public String toCsvRow() {
        return String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,%d,%d,\"%s\"",
                escapeCsv(bookId),
                escapeCsv(isbn),
                escapeCsv(title),
                escapeCsv(author),
                escapeCsv(category.getDisplayName()),
                escapeCsv(publisher),
                publicationYear,
                totalCopies,
                availableCopies,
                escapeCsv(shelfLocation));
    }

    private String escapeCsv(String input) {
        return (input == null) ? "" : input.replace("\"", "\"\"");
    }

    // --- Identity & Equality ---

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Book))
            return false;
        Book book = (Book) o;
        return Objects.equals(bookId, book.bookId) || Objects.equals(isbn, book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookId, isbn);
    }

    @Override
    public String toString() {
        return title + " by " + author + " [" + bookId + " | Avail: " + availableCopies + "/" + totalCopies + "]";
    }
}