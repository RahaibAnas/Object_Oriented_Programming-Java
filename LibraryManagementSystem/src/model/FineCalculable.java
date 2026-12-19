package model;

/**
 * Contract for anything that can calculate an overdue fine.
 * Library rule: Fine = overdue days x Rs. 10.
 * Currently implemented by Loan.
 */
public interface FineCalculable {

    /**
     * Calculates the fine in rupees.
     * Must return 0.0 when nothing is overdue.
     */
    double calculateFine();
}