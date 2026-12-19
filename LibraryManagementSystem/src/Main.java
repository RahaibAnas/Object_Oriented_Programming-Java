import java.time.LocalDate;
import javax.swing.SwingUtilities;

import gui.LoginFrame;
import manager.LibraryManager;
import model.Book;
import model.Librarian;
import model.Member;

/**
 * Application Entry Point for the Library Management System.
 *
 * Responsibilities:
 * 1. Creates the single shared LibraryManager instance.
 * 2. Pre-loads initial sample data for demonstration.
 * 3. Initializes default librarian credentials (admin / admin123).
 * 4. Launches the GUI safely on the Swing Event Dispatch Thread (EDT).
 */
public class Main {

    public static void main(String[] args) {

        // 1. Single LibraryManager instance for the entire application lifecycle
        final LibraryManager libraryManager = new LibraryManager();

        // 2. Pre-load initial sample records (Books, Members, and Loans)
        loadSampleData(libraryManager);

        // 3. Default Librarian account (username: admin, password: admin123)
        final Librarian librarian = new Librarian(
                "L001",
                "Sara Ahmed",
                "0321-9876543",
                "admin",
                "admin123");

        // 4. Start GUI on the Swing Event Dispatch Thread (EDT)
        // Using an anonymous Runnable class (no lambda expressions)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame(libraryManager, librarian);
            }
        });
    }

    /**
     * Pre-populates the library with diverse sample data so all
     * dashboard statistics, tables, and reports are immediately testable.
     */
    private static void loadSampleData(LibraryManager manager) {
        // --- Sample Books ---
        manager.addBook(new Book("B001", "Introduction to Java Programming", "Herbert Schildt", "978-0071809252", 5));
        manager.addBook(new Book("B002", "Clean Code: A Handbook of Agile Craftsmanship", "Robert C. Martin",
                "978-0132350884", 3));
        manager.addBook(new Book("B003", "Head First Design Patterns", "Eric Freeman", "978-0596007124", 2));
        manager.addBook(new Book("B004", "Effective Java", "Joshua Bloch", "978-0134685991", 4));

        // --- Sample Members ---
        manager.addMember(new Member("M001", "Ali Khan", "0300-1234567", LocalDate.now().minusDays(45)));
        manager.addMember(new Member("M002", "Sana Malik", "0321-9876543", LocalDate.now().minusDays(20)));
        manager.addMember(new Member("M003", "Bilal Ahmed", "0333-1122334", LocalDate.now().minusDays(10)));

        // --- Sample Loans (Demonstrating Active Loans) ---
        manager.issueBook("B001", "M001"); // Loan #1 (Active)
        manager.issueBook("B002", "M002"); // Loan #2 (Active)
    }
}