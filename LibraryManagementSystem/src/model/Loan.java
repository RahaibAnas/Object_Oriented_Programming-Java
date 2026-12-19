package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A loan records that ONE member borrowed ONE copy of ONE book.
 * Implements FineCalculable to calculate overdue fines.
 */
public class Loan implements FineCalculable {

    /** Fixed borrowing duration for every loan (business rule). */
    public static final int LOAN_DURATION_DAYS = 14;

    /** Fixed fine for every overdue day (business rule). */
    public static final double FINE_PER_DAY = 10.0;

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_RETURNED = "RETURNED";

    private int loanId;
    private Book book;
    private Member member;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;   // stays null until the book is returned
    private String status;

    public Loan(int loanId, Book book, Member member, LocalDate issueDate) {
        if (loanId <= 0) {
            throw new IllegalArgumentException("Loan ID must be positive.");
        }
        if (book == null) {
            throw new IllegalArgumentException("A loan must have a book.");
        }
        if (member == null) {
            throw new IllegalArgumentException("A loan must have a member.");
        }
        if (!member.isActive()) {
            throw new IllegalStateException("Inactive members cannot borrow books.");
        }
        if (issueDate == null) {
            throw new IllegalArgumentException("Issue date cannot be null.");
        }
        this.loanId = loanId;
        this.book = book;
        this.member = member;
        this.issueDate = issueDate;
        this.dueDate = issueDate.plusDays(LOAN_DURATION_DAYS);   // issue date + 14
        this.returnDate = null;
        this.status = STATUS_ACTIVE;
    }

    public int getLoanId() {
        return loanId;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Allows the librarian to extend the due date (loan renewal).
     */
    public void setDueDate(LocalDate newDueDate) {
        if (newDueDate == null) {
            throw new IllegalArgumentException("Due date cannot be null.");
        }
        if (newDueDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("Due date cannot be before the issue date.");
        }
        this.dueDate = newDueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }

    /** True while the book is still with the member. */
    public boolean isActive() {
        return STATUS_ACTIVE.equals(status);
    }

    public boolean isReturned() {
        return STATUS_RETURNED.equals(status);
    }

    /**
     * Marks this loan as returned today.
     */
    public void markAsReturned() {
        markAsReturned(LocalDate.now());
    }

    /**
     * Marks this loan as returned on a specific date.
     * Overloaded version — useful for recording a return that
     * happened earlier, and for testing fine calculations.
     */
    public void markAsReturned(LocalDate actualReturnDate) {
        if (isReturned()) {
            throw new IllegalStateException("This loan has already been returned.");
        }
        if (actualReturnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null.");
        }
        if (actualReturnDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("Return date cannot be before the issue date.");
        }
        this.returnDate = actualReturnDate;
        this.status = STATUS_RETURNED;
    }

    /**
     * Fine = overdue days x Rs. 10.
     * A returned loan uses its actual return date.
     * An active loan uses today's date (the fine accumulated so far).
     * Returns 0.0 when the book is not overdue.
     */
    @Override
    public double calculateFine() {
        LocalDate referenceDate = returnDate;
        if (referenceDate == null) {
            referenceDate = LocalDate.now();   // book still with the member
        }
        long overdueDays = ChronoUnit.DAYS.between(dueDate, referenceDate);
        if (overdueDays <= 0) {
            return 0.0;   // returned on or before the due date
        }
        return overdueDays * FINE_PER_DAY;
    }

    @Override
    public String toString() {
        return "Loan #" + loanId + " | " + member.getName() + " -> '"
                + book.getTitle() + "' | Issued: " + issueDate
                + " | Due: " + dueDate
                + " | " + status;
    }
}