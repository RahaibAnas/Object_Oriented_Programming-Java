package model;

import java.time.LocalDate;

/**
 * A library member. Inherits id, name and contact from Person
 * and adds membership details and an active/inactive status.
 */
public class Member extends Person {

    private LocalDate membershipDate;
    private boolean active;

    public Member(String id, String name, String contact, LocalDate membershipDate) {
        super(id, name, contact);
        setMembershipDate(membershipDate);
        this.active = true;   // a new member always starts as active
    }

    public LocalDate getMembershipDate() {
        return membershipDate;
    }

    public void setMembershipDate(LocalDate membershipDate) {
        if (membershipDate == null) {
            throw new IllegalArgumentException("Membership date cannot be null.");
        }
        if (membershipDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Membership date cannot be in the future.");
        }
        this.membershipDate = membershipDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /** Reactivates the membership so the member can borrow again. */
    public void activate() {
        this.active = true;
    }

    /** Blocks the member from borrowing new books. */
    public void deactivate() {
        this.active = false;
    }

    @Override
    public String getPersonType() {
        return "Member";
    }

    @Override
    public String toString() {
        return getId() + " | " + getName() + " | " + getContact()
                + " | Joined: " + membershipDate
                + " | " + (active ? "ACTIVE" : "INACTIVE");
    }
}