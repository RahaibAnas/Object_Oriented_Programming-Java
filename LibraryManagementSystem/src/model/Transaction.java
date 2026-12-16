package model;

import model.enums.TransactionStatus;
import util.DateUtil;
import util.ValidationUtil;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a book borrowing / return transaction.
 */
public class Transaction implements Serializable, Searchable, CsvExportable {

    private static final long serialVersionUID = 1L;

    private String transactionId;
    private String bookId;
    private String bookTitle; // Cached to protect historical record if book is edited
    private String memberId;
    private String memberName; // Cached to protect historical record
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // Null until returned
    private double fineAmount;
    private TransactionStatus status;

    /**
     * Default constructor for serialization.
     */
    public Transaction() {
        this.transactionId = "";
        this.bookId = "";
        this.bookTitle = "";
        this.memberId = "";
        this.memberName = "";
        this.borrowDate = DateUtil.today();
        this.dueDate = DateUtil.calculateDueDate(this.borrowDate, 14);
        this.returnDate = null;
        this.fineAmount = 0.0;
        this.status = TransactionStatus.BORROWED;
    }

    /**
     * Parameterized Constructor for creating a new loan.
     */
    public Transaction(String transactionId, String bookId, String bookTitle,
            String memberId, String memberName, LocalDate borrowDate, int borrowingDays) {
        this.transactionId = ValidationUtil.cleanString(transactionId);
        this.bookId = ValidationUtil.cleanString(bookId);
        this.bookTitle = ValidationUtil.cleanString(bookTitle);
        this.memberId = ValidationUtil.cleanString(memberId);
        this.memberName = ValidationUtil.cleanString(memberName);
        this.borrowDate = (borrowDate != null) ? borrowDate : DateUtil.today();
        this.dueDate = DateUtil.calculateDueDate(this.borrowDate, borrowingDays > 0 ? borrowingDays : 14);
        this.returnDate = null;
        this.fineAmount = 0.0;
        this.status = TransactionStatus.BORROWED;
    }

    // --- Domain Rules ---

    /**
     * Marks the loan as returned and records calculated fines.
     *
     * @param actualReturnDate date returned
     * @param calculatedFine   overdue fine assessed
     */
    public void markAsReturned(LocalDate actualReturnDate, double calculatedFine) {
        this.returnDate = (actualReturnDate != null) ? actualReturnDate : DateUtil.today();
        this.fineAmount = Math.max(0.0, calculatedFine);
        this.status = TransactionStatus.RETURNED;
    }

    /**
     * Checks if this transaction is still actively borrowed.
     */
    public boolean isActiveLoan() {
        return this.returnDate == null && this.status != TransactionStatus.RETURNED;
    }

    /**
     * Computes whether this loan is currently overdue.
     */
    public boolean isCurrentlyOverdue() {
        if (!isActiveLoan()) {
            return false;
        }
        return DateUtil.isOverdue(this.dueDate, DateUtil.today());
    }

    /**
     * Calculates overdue days up to today (if still borrowed) or up to returnDate.
     */
    public long getOverdueDays() {
        return DateUtil.calculateOverdueDays(this.dueDate, this.returnDate);
    }

    // --- Getters & Setters ---

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = ValidationUtil.cleanString(transactionId);
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = ValidationUtil.cleanString(bookId);
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = ValidationUtil.cleanString(bookTitle);
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = ValidationUtil.cleanString(memberId);
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = ValidationUtil.cleanString(memberName);
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = (borrowDate != null) ? borrowDate : DateUtil.today();
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(double fineAmount) {
        this.fineAmount = Math.max(0.0, fineAmount);
    }

    public TransactionStatus getStatus() {
        // Dynamically reflect OVERDUE if still active and past due date
        if (isActiveLoan() && isCurrentlyOverdue()) {
            return TransactionStatus.OVERDUE;
        }
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = (status != null) ? status : TransactionStatus.BORROWED;
    }

    // --- Interface Implementations ---

    @Override
    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return transactionId.toLowerCase().contains(q) ||
                bookId.toLowerCase().contains(q) ||
                bookTitle.toLowerCase().contains(q) ||
                memberId.toLowerCase().contains(q) ||
                memberName.toLowerCase().contains(q) ||
                getStatus().getDisplayName().toLowerCase().contains(q);
    }

    @Override
    public String getCsvHeader() {
        return "Transaction ID,Book ID,Book Title,Member ID,Member Name,Borrow Date,Due Date,Return Date,Fine (Rs.),Status";
    }

    @Override
    public String toCsvRow() {
        return String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%.2f,\"%s\"",
                escapeCsv(transactionId),
                escapeCsv(bookId),
                escapeCsv(bookTitle),
                escapeCsv(memberId),
                escapeCsv(memberName),
                DateUtil.formatDate(borrowDate),
                DateUtil.formatDate(dueDate),
                DateUtil.formatDate(returnDate),
                fineAmount,
                escapeCsv(getStatus().getDisplayName()));
    }

    private String escapeCsv(String input) {
        return (input == null) ? "" : input.replace("\"", "\"\"");
    }

    // --- Identity & Equality ---

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Transaction))
            return false;
        Transaction that = (Transaction) o;
        return Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }

    @Override
    public String toString() {
        return "Loan [" + transactionId + "] " + bookTitle + " -> " + memberName + " (" + getStatus() + ")";
    }
}