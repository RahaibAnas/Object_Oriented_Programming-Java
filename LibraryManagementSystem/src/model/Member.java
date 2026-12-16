package model;

import model.enums.MembershipStatus;
import util.DateUtil;
import util.ValidationUtil;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a registered library member.
 * Inherits common person attributes from Person base class.
 */
public class Member extends Person implements Searchable, CsvExportable {

    private static final long serialVersionUID = 1L;

    private String memberId;
    private LocalDate registrationDate;
    private MembershipStatus status;
    private int activeLoansCount;

    /**
     * Default constructor for serialization.
     */
    public Member() {
        super();
        this.memberId = "";
        this.registrationDate = DateUtil.today();
        this.status = MembershipStatus.ACTIVE;
        this.activeLoansCount = 0;
    }

    /**
     * Parameterized Constructor.
     */
    public Member(String memberId, String fullName, String email, String phoneNumber,
            String address, LocalDate registrationDate, MembershipStatus status) {
        super(fullName, email, phoneNumber, address);
        this.memberId = ValidationUtil.cleanString(memberId);
        this.registrationDate = (registrationDate != null) ? registrationDate : DateUtil.today();
        this.status = (status != null) ? status : MembershipStatus.ACTIVE;
        this.activeLoansCount = 0;
    }

    // --- Domain Rules ---

    /**
     * Checks if member can borrow another book based on account status and limit.
     *
     * @param maxBooksAllowed maximum books allowed by library settings
     * @return true if allowed to borrow
     */
    public boolean canBorrow(int maxBooksAllowed) {
        return isActive() && this.activeLoansCount < maxBooksAllowed;
    }

    public boolean isActive() {
        return this.status == MembershipStatus.ACTIVE;
    }

    public synchronized void incrementActiveLoans() {
        this.activeLoansCount++;
    }

    public synchronized void decrementActiveLoans() {
        if (this.activeLoansCount > 0) {
            this.activeLoansCount--;
        }
    }

    // --- Getters & Setters ---

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = ValidationUtil.cleanString(memberId);
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = (registrationDate != null) ? registrationDate : DateUtil.today();
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public void setStatus(MembershipStatus status) {
        this.status = (status != null) ? status : MembershipStatus.ACTIVE;
    }

    public int getActiveLoansCount() {
        return activeLoansCount;
    }

    public void setActiveLoansCount(int activeLoansCount) {
        this.activeLoansCount = Math.max(0, activeLoansCount);
    }

    // --- Interface Implementations ---

    @Override
    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return memberId.toLowerCase().contains(q) ||
                getFullName().toLowerCase().contains(q) ||
                getEmail().toLowerCase().contains(q) ||
                getPhoneNumber().toLowerCase().contains(q) ||
                getAddress().toLowerCase().contains(q) ||
                status.getDisplayName().toLowerCase().contains(q);
    }

    @Override
    public String getCsvHeader() {
        return "Member ID,Full Name,Email,Phone,Address,Registration Date,Status,Active Loans";
    }

    @Override
    public String toCsvRow() {
        return String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d",
                escapeCsv(memberId),
                escapeCsv(getFullName()),
                escapeCsv(getEmail()),
                escapeCsv(getPhoneNumber()),
                escapeCsv(getAddress()),
                DateUtil.formatDate(registrationDate),
                escapeCsv(status.getDisplayName()),
                activeLoansCount);
    }

    private String escapeCsv(String input) {
        return (input == null) ? "" : input.replace("\"", "\"\"");
    }

    // --- Identity & Equality ---

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Member))
            return false;
        Member member = (Member) o;
        return Objects.equals(memberId, member.memberId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId);
    }

    @Override
    public String toString() {
        return getFullName() + " (" + memberId + ") - " + status.getDisplayName();
    }
}