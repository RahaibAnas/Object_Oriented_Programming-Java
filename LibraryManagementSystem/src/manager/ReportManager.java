package manager;

import java.util.ArrayList;

import model.Book;
import model.Loan;
import model.Member;

/**
 * Produces statistics and reports for the library.
 *
 * DESIGN RULE: this class stores NO data of its own. Every method reads
 * live data from the LibraryManager it was given, so reports are always
 * up to date and no duplicate collections ever exist.
 */
public class ReportManager {

    private LibraryManager libraryManager;

    public ReportManager(LibraryManager libraryManager) {
        if (libraryManager == null) {
            throw new IllegalArgumentException("ReportManager needs a LibraryManager to report on.");
        }
        this.libraryManager = libraryManager;
    }

    // ================= BOOK STATISTICS =================

    /** Number of distinct book titles in the library. */
    public int getTotalBooks() {
        return libraryManager.getAllBooks().size();
    }

    /** Sum of totalCopies over all books (physical copies owned). */
    public int getTotalCopies() {
        int totalCopies = 0;
        ArrayList<Book> allBooks = libraryManager.getAllBooks();
        for (int i = 0; i < allBooks.size(); i++) {
            totalCopies = totalCopies + allBooks.get(i).getTotalCopies();
        }
        return totalCopies;
    }

    /** Sum of availableCopies over all books (copies on the shelf). */
    public int getAvailableCopies() {
        int availableCopies = 0;
        ArrayList<Book> allBooks = libraryManager.getAllBooks();
        for (int i = 0; i < allBooks.size(); i++) {
            availableCopies = availableCopies + allBooks.get(i).getAvailableCopies();
        }
        return availableCopies;
    }

    /** Sum of issued copies (total - available) over all books. */
    public int getIssuedCopies() {
        int issuedCopies = 0;
        ArrayList<Book> allBooks = libraryManager.getAllBooks();
        for (int i = 0; i < allBooks.size(); i++) {
            issuedCopies = issuedCopies + allBooks.get(i).getIssuedCopies();
        }
        return issuedCopies;
    }

    // ================= MEMBER STATISTICS =================

    public int getTotalMembers() {
        return libraryManager.getAllMembers().size();
    }

    public int getActiveMembers() {
        int count = 0;
        ArrayList<Member> allMembers = libraryManager.getAllMembers();
        for (int i = 0; i < allMembers.size(); i++) {
            if (allMembers.get(i).isActive()) {
                count++;
            }
        }
        return count;
    }

    public int getInactiveMembers() {
        int count = 0;
        ArrayList<Member> allMembers = libraryManager.getAllMembers();
        for (int i = 0; i < allMembers.size(); i++) {
            if (!allMembers.get(i).isActive()) {
                count++;
            }
        }
        return count;
    }

    // ================= LOAN STATISTICS =================

    public int getTotalLoans() {
        return libraryManager.getAllLoans().size();
    }

    /** How many books are currently with members. */
    public int getActiveLoans() {
        int count = 0;
        ArrayList<Loan> allLoans = libraryManager.getAllLoans();
        for (int i = 0; i < allLoans.size(); i++) {
            if (allLoans.get(i).isActive()) {
                count++;
            }
        }
        return count;
    }

    /** How many loans have been fully returned. */
    public int getReturnedLoans() {
        int count = 0;
        ArrayList<Loan> allLoans = libraryManager.getAllLoans();
        for (int i = 0; i < allLoans.size(); i++) {
            if (allLoans.get(i).isReturned()) {
                count++;
            }
        }
        return count;
    }

    // ================= FINE STATISTICS =================

    /**
     * Total money collected in fines.
     * Counts RETURNED loans only, so the number is final and stable
     * (an active loan's fine still grows day by day and is not money in hand).
     */
    public double calculateTotalFines() {
        double totalFines = 0.0;
        ArrayList<Loan> allLoans = libraryManager.getAllLoans();
        for (int i = 0; i < allLoans.size(); i++) {
            Loan loan = allLoans.get(i);
            if (loan.isReturned()) {
                totalFines = totalFines + loan.calculateFine();
            }
        }
        return totalFines;
    }

    // ================= BOOK LISTS FOR REPORTS =================

    /** Books that have at least one copy on the shelf. */
    public ArrayList<Book> getAvailableBooks() {
        return libraryManager.getAvailableBooks();
    }

    /** Books that have at least one copy with members right now. */
    public ArrayList<Book> getIssuedBooks() {
        ArrayList<Book> issuedBooks = new ArrayList<Book>();
        ArrayList<Book> allBooks = libraryManager.getAllBooks();
        for (int i = 0; i < allBooks.size(); i++) {
            Book book = allBooks.get(i);
            if (book.getIssuedCopies() > 0) {
                issuedBooks.add(book);
            }
        }
        return issuedBooks;
    }
}