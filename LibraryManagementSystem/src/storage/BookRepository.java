package storage;

import model.Book;
import model.enums.BookCategory;
import util.IDGenerator;
import util.ValidationUtil;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for managing persistent Book records in library_data/books.dat.
 */
public class BookRepository implements IRepository<Book, String> {

    public static final String FILE_NAME = "books.dat";

    // In-memory cache: BookID -> Book
    private final Map<String, Book> cache = new ConcurrentHashMap<>();

    public BookRepository() {
        reload();
    }

    @Override
    public synchronized void reload() {
        cache.clear();
        List<Book> loaded = FileStorage.readList(FILE_NAME);
        for (Book book : loaded) {
            if (book != null && !ValidationUtil.isNullOrBlank(book.getBookId())) {
                cache.put(book.getBookId(), book);
                // Synchronize ID counter with existing book ID
                IDGenerator.syncBookId(book.getBookId());
            }
        }
    }

    private synchronized boolean flushToDisk() {
        return FileStorage.writeList(FILE_NAME, new ArrayList<>(cache.values()));
    }

    @Override
    public synchronized boolean save(Book book) {
        if (book == null || ValidationUtil.isNullOrBlank(book.getBookId())) {
            return false;
        }
        cache.put(book.getBookId(), book);
        return flushToDisk();
    }

    @Override
    public Optional<Book> findById(String bookId) {
        if (ValidationUtil.isNullOrBlank(bookId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(cache.get(bookId.trim()));
    }

    @Override
    public List<Book> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(cache.values()));
    }

    @Override
    public synchronized boolean update(Book book) {
        if (book == null || !cache.containsKey(book.getBookId())) {
            return false;
        }
        cache.put(book.getBookId(), book);
        return flushToDisk();
    }

    @Override
    public synchronized boolean deleteById(String bookId) {
        if (ValidationUtil.isNullOrBlank(bookId) || !cache.containsKey(bookId.trim())) {
            return false;
        }
        cache.remove(bookId.trim());
        return flushToDisk();
    }

    @Override
    public boolean existsById(String bookId) {
        return !ValidationUtil.isNullOrBlank(bookId) && cache.containsKey(bookId.trim());
    }

    @Override
    public int count() {
        return cache.size();
    }

    // --- Specialized Book Domain Queries ---

    /**
     * Finds a book by normalized ISBN (case-insensitive and hyphen-agnostic).
     */
    public Optional<Book> findByIsbn(String isbn) {
        if (ValidationUtil.isNullOrBlank(isbn)) {
            return Optional.empty();
        }
        String normalized = ValidationUtil.normalizeISBN(isbn);
        return cache.values().stream()
                .filter(b -> ValidationUtil.normalizeISBN(b.getIsbn()).equalsIgnoreCase(normalized))
                .findFirst();
    }

    /**
     * Checks if an ISBN is already registered by another book.
     */
    public boolean isIsbnDuplicate(String isbn, String excludeBookId) {
        if (ValidationUtil.isNullOrBlank(isbn)) {
            return false;
        }
        String normalized = ValidationUtil.normalizeISBN(isbn);
        return cache.values().stream()
                .filter(b -> !b.getBookId().equalsIgnoreCase(excludeBookId))
                .anyMatch(b -> ValidationUtil.normalizeISBN(b.getIsbn()).equalsIgnoreCase(normalized));
    }

    public List<Book> findByAuthor(String authorQuery) {
        if (ValidationUtil.isNullOrBlank(authorQuery)) {
            return Collections.emptyList();
        }
        String q = authorQuery.trim().toLowerCase();
        return cache.values().stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public List<Book> findByCategory(BookCategory category) {
        if (category == null) {
            return findAll();
        }
        return cache.values().stream()
                .filter(b -> b.getCategory() == category)
                .collect(Collectors.toList());
    }

    public List<Book> findAvailableBooks() {
        return cache.values().stream()
                .filter(Book::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Book> findBorrowedBooks() {
        return cache.values().stream()
                .filter(b -> b.getBorrowedCopies() > 0)
                .collect(Collectors.toList());
    }
}