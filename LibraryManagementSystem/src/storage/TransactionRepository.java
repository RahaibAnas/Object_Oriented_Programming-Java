package storage;

import model.Transaction;
import util.IDGenerator;
import util.ValidationUtil;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for managing persistent Transaction records in
 * library_data/transactions.dat.
 */
public class TransactionRepository implements IRepository<Transaction, String> {

    public static final String FILE_NAME = "transactions.dat";

    private final Map<String, Transaction> cache = new ConcurrentHashMap<>();

    public TransactionRepository() {
        reload();
    }

    @Override
    public synchronized void reload() {
        cache.clear();
        List<Transaction> loaded = FileStorage.readList(FILE_NAME);
        for (Transaction txn : loaded) {
            if (txn != null && !ValidationUtil.isNullOrBlank(txn.getTransactionId())) {
                cache.put(txn.getTransactionId(), txn);
                IDGenerator.syncTransactionId(txn.getTransactionId());
            }
        }
    }

    private synchronized boolean flushToDisk() {
        return FileStorage.writeList(FILE_NAME, new ArrayList<>(cache.values()));
    }

    @Override
    public synchronized boolean save(Transaction txn) {
        if (txn == null || ValidationUtil.isNullOrBlank(txn.getTransactionId())) {
            return false;
        }
        cache.put(txn.getTransactionId(), txn);
        return flushToDisk();
    }

    @Override
    public Optional<Transaction> findById(String txnId) {
        if (ValidationUtil.isNullOrBlank(txnId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(cache.get(txnId.trim()));
    }

    @Override
    public List<Transaction> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(cache.values()));
    }

    @Override
    public synchronized boolean update(Transaction txn) {
        if (txn == null || !cache.containsKey(txn.getTransactionId())) {
            return false;
        }
        cache.put(txn.getTransactionId(), txn);
        return flushToDisk();
    }

    @Override
    public synchronized boolean deleteById(String txnId) {
        if (ValidationUtil.isNullOrBlank(txnId) || !cache.containsKey(txnId.trim())) {
            return false;
        }
        cache.remove(txnId.trim());
        return flushToDisk();
    }

    @Override
    public boolean existsById(String txnId) {
        return !ValidationUtil.isNullOrBlank(txnId) && cache.containsKey(txnId.trim());
    }

    @Override
    public int count() {
        return cache.size();
    }

    // --- Specialized Loan Queries ---

    /**
     * Checks if a member already has an active (unreturned) loan for a specific
     * book.
     */
    public Optional<Transaction> findActiveLoanByBookAndMember(String bookId, String memberId) {
        if (ValidationUtil.isNullOrBlank(bookId) || ValidationUtil.isNullOrBlank(memberId)) {
            return Optional.empty();
        }
        return cache.values().stream()
                .filter(Transaction::isActiveLoan)
                .filter(t -> t.getBookId().equalsIgnoreCase(bookId.trim()) &&
                        t.getMemberId().equalsIgnoreCase(memberId.trim()))
                .findFirst();
    }

    public List<Transaction> findAllActiveLoans() {
        return cache.values().stream()
                .filter(Transaction::isActiveLoan)
                .collect(Collectors.toList());
    }

    public List<Transaction> findAllOverdueLoans() {
        return cache.values().stream()
                .filter(Transaction::isCurrentlyOverdue)
                .collect(Collectors.toList());
    }

    public List<Transaction> findLoansByMemberId(String memberId) {
        if (ValidationUtil.isNullOrBlank(memberId)) {
            return Collections.emptyList();
        }
        return cache.values().stream()
                .filter(t -> t.getMemberId().equalsIgnoreCase(memberId.trim()))
                .sorted((a, b) -> b.getBorrowDate().compareTo(a.getBorrowDate()))
                .collect(Collectors.toList());
    }

    public List<Transaction> findLoansByBookId(String bookId) {
        if (ValidationUtil.isNullOrBlank(bookId)) {
            return Collections.emptyList();
        }
        return cache.values().stream()
                .filter(t -> t.getBookId().equalsIgnoreCase(bookId.trim()))
                .sorted((a, b) -> b.getBorrowDate().compareTo(a.getBorrowDate()))
                .collect(Collectors.toList());
    }

    public double getTotalFinesCollected() {
        return cache.values().stream()
                .mapToDouble(Transaction::getFineAmount)
                .sum();
    }
}