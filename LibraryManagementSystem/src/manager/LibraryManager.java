package manager;

import java.time.LocalDate;
import java.util.ArrayList;

import model.Book;
import model.Loan;
import model.Member;

/**
 * The central backend class of the Library Management System.
 *
 * It owns the three in-memory collections (books, members, loans) and is the
 * ONLY class allowed to add, update or remove records from them. The GUI will
 * talk to this class exclusively — it never touches the ArrayLists directly.
 */
public class LibraryManager {

    private ArrayList<Book> books;
    private ArrayList<Member> members;
    private ArrayList<Loan> loans;

    /** Source of unique loan IDs. Starts at 1 and grows with every issue. */
    private int nextLoanId;

    public LibraryManager() {
        this.books = new ArrayList<Book>();
        this.members = new ArrayList<Member>();
        this.loans = new ArrayList<Loan>();
        this.nextLoanId = 1;
    }

    // ==========================================================
    //  BOOK MANAGEMENT
    // ==========================================================

    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }
        if (searchBookById(book.getItemId()) != null) {
            throw new IllegalArgumentException("A book with ID '" + book.getItemId() + "' already exists.");
        }
        books.add(book);
    }

    public void updateBook(String bookId, Book updatedBook) {
        validateId(bookId, "Book ID");
        if (updatedBook == null) {
            throw new IllegalArgumentException("Updated book cannot be null.");
        }
        Book existing = searchBookById(bookId);
        if (existing == null) {
            throw new IllegalArgumentException("No book found with ID: " + bookId);
        }
        if (!updatedBook.getItemId().equalsIgnoreCase(bookId)) {
            throw new IllegalArgumentException("Book ID cannot be changed. Update must keep ID '" + bookId + "'.");
        }

        // We copy the new details onto the EXISTING Book object instead of
        // replacing it, so every Loan that references this book stays valid.
        //
        // setTotalCopies() is applied first because it is the only field with
        // a business rule (total cannot drop below issued copies). If it
        // fails, nothing else has been changed yet (no partial update).
        existing.setTotalCopies(updatedBook.getTotalCopies());
        existing.setTitle(updatedBook.getTitle());
        existing.setAuthor(updatedBook.getAuthor());
        existing.setIsbn(updatedBook.getIsbn());
    }

    public void deleteBook(String bookId) {
        validateId(bookId, "Book ID");
        Book book = searchBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("No book found with ID: " + bookId);
        }
        if (hasActiveLoansForBook(book)) {
            throw new IllegalStateException("Cannot delete '" + book.getTitle()
                    + "' because it still has active loans.");
        }
        books.remove(book);
    }

    public Book searchBookById(String bookId) {
        if (isBlank(bookId)) {
            return null;
        }
        String searchId = bookId.trim();
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getItemId().equalsIgnoreCase(searchId)) {
                return books.get(i);
            }
        }
        return null;
    }

    /** Case-insensitive partial match on the title. */
    public ArrayList<Book> searchBooksByTitle(String title) {
        ArrayList<Book> results = new ArrayList<Book>();
        if (isBlank(title)) {
            return results;
        }
        String keyword = title.trim().toLowerCase();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getTitle().toLowerCase().contains(keyword)) {
                results.add(book);
            }
        }
        return results;
    }

    public ArrayList<Book> getAllBooks() {
        // A copy of the list: callers can read and display it, but they cannot
        // add or remove records without going through this manager.
        return new ArrayList<Book>(books);
    }

    /** Books with at least one copy on the shelf. */
    public ArrayList<Book> getAvailableBooks() {
        ArrayList<Book> results = new ArrayList<Book>();
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getAvailableCopies() > 0) {
                results.add(books.get(i));
            }
        }
        return results;
    }

    // ==========================================================
    //  MEMBER MANAGEMENT
    // ==========================================================

    public void addMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
        }
        if (searchMemberById(member.getId()) != null) {
            throw new IllegalArgumentException("A member with ID '" + member.getId() + "' already exists.");
        }
        members.add(member);
    }

    public void updateMember(String memberId, Member updatedMember) {
        validateId(memberId, "Member ID");
        if (updatedMember == null) {
            throw new IllegalArgumentException("Updated member cannot be null.");
        }
        Member existing = searchMemberById(memberId);
        if (existing == null) {
            throw new IllegalArgumentException("No member found with ID: " + memberId);
        }
        if (!updatedMember.getId().equalsIgnoreCase(memberId)) {
            throw new IllegalArgumentException("Member ID cannot be changed. Update must keep ID '" + memberId + "'.");
        }

        // Copy onto the EXISTING object (same reason as updateBook):
        // active loans keep pointing to this same Member.
        // All values are already validated by the Member constructor.
        existing.setName(updatedMember.getName());
        existing.setContact(updatedMember.getContact());
        existing.setMembershipDate(updatedMember.getMembershipDate());
        existing.setActive(updatedMember.isActive());
    }

    public void deleteMember(String memberId) {
        validateId(memberId, "Member ID");
        Member member = searchMemberById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("No member found with ID: " + memberId);
        }
        if (hasActiveLoansForMember(member)) {
            throw new IllegalStateException("Cannot delete '" + member.getName()
                    + "' because the member still has active loans.");
        }
        members.remove(member);
    }

    public Member searchMemberById(String memberId) {
        if (isBlank(memberId)) {
            return null;
        }
        String searchId = memberId.trim();
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getId().equalsIgnoreCase(searchId)) {
                return members.get(i);
            }
        }
        return null;
    }

    /** Case-insensitive partial match on the name. */
    public ArrayList<Member> searchMembersByName(String name) {
        ArrayList<Member> results = new ArrayList<Member>();
        if (isBlank(name)) {
            return results;
        }
        String keyword = name.trim().toLowerCase();
        for (int i = 0; i < members.size(); i++) {
            Member member = members.get(i);
            if (member.getName().toLowerCase().contains(keyword)) {
                results.add(member);
            }
        }
        return results;
    }

    public ArrayList<Member> getAllMembers() {
        return new ArrayList<Member>(members);
    }

    // ==========================================================
    //  BOOK ISSUE MANAGEMENT
    // ==========================================================

    /**
     * Issues one copy of a book to a member.
     * All checks happen BEFORE anything is changed, so a failed issue never
     * leaves the collections or the inventory half-updated.
     * Returns the created Loan (useful for showing the due date in the GUI).
     */
    public Loan issueBook(String bookId, String memberId) {
        validateId(bookId, "Book ID");
        validateId(memberId, "Member ID");

        Book book = searchBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("No book found with ID: " + bookId);
        }
        Member member = searchMemberById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("No member found with ID: " + memberId);
        }
        if (!member.isActive()) {
            throw new IllegalStateException("Member '" + member.getName()
                    + "' is inactive and cannot borrow books.");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies of '" + book.getTitle()
                    + "' are currently available.");
        }

        // The Loan constructor sets issueDate = today and dueDate = issue + 14.
        Loan loan = new Loan(nextLoanId, book, member, LocalDate.now());
        book.issueCopy();          // available copies - 1
        loans.add(loan);
        nextLoanId++;              // IDs are never reused
        return loan;
    }

    /** Returns the loan, or null when the ID does not match anything. */
    public Loan searchLoanById(String loanId) {
        return findLoan(loanId);
    }

    public ArrayList<Loan> getAllLoans() {
        return new ArrayList<Loan>(loans);
    }

    /** Loans whose books are still with members. */
    public ArrayList<Loan> getActiveLoans() {
        ArrayList<Loan> results = new ArrayList<Loan>();
        for (int i = 0; i < loans.size(); i++) {
            if (loans.get(i).isActive()) {
                results.add(loans.get(i));
            }
        }
        return results;
    }

    // ==========================================================
    //  BOOK RETURN MANAGEMENT
    // ==========================================================

    /**
     * Returns a book and settles its fine.
     * Returns the calculated fine: 0.0 when returned on or before the due date.
     */
    public double returnBook(String loanId) {
        validateId(loanId, "Loan ID");
        Loan loan = findLoan(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("No loan found with ID: " + loanId);
        }
        if (loan.isReturned()) {
            throw new IllegalStateException("Loan #" + loan.getLoanId()
                    + " has already been returned.");
        }

        // Validate-then-act: both calls below are guaranteed to succeed now.
        loan.markAsReturned();          // returnDate = today, status = RETURNED
        loan.getBook().returnCopy();    // available copies + 1
        return loan.calculateFine();    // fine based on the actual return date
    }

    public ArrayList<Loan> getReturnedLoans() {
        ArrayList<Loan> results = new ArrayList<Loan>();
        for (int i = 0; i < loans.size(); i++) {
            if (loans.get(i).isReturned()) {
                results.add(loans.get(i));
            }
        }
        return results;
    }

    // ==========================================================
    //  PRIVATE HELPERS
    // ==========================================================

    /** True when any ACTIVE loan currently holds a copy of this book. */
    private boolean hasActiveLoansForBook(Book book) {
        for (int i = 0; i < loans.size(); i++) {
            Loan loan = loans.get(i);
            if (loan.isActive() && loan.getBook().getItemId().equalsIgnoreCase(book.getItemId())) {
                return true;
            }
        }
        return false;
    }

    /** True when the member currently holds any active loan. */
    private boolean hasActiveLoansForMember(Member member) {
        for (int i = 0; i < loans.size(); i++) {
            Loan loan = loans.get(i);
            if (loan.isActive() && loan.getMember().getId().equalsIgnoreCase(member.getId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds a loan by its String ID. Returns null when the text is blank,
     * is not a valid number, or matches no loan.
     */
    private Loan findLoan(String loanId) {
        if (isBlank(loanId)) {
            return null;
        }
        int parsedId;
        try {
            parsedId = Integer.parseInt(loanId.trim());
        } catch (NumberFormatException e) {
            return null;   // "not a loan ID" is treated as "not found"
        }
        for (int i = 0; i < loans.size(); i++) {
            if (loans.get(i).getLoanId() == parsedId) {
                return loans.get(i);
            }
        }
        return null;
    }

    /** True when the text is null or contains only whitespace. */
    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    /** Rejects null/empty IDs with a clear message. */
    private void validateId(String id, String fieldName) {
        if (isBlank(id)) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
}