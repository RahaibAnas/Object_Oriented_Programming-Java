package util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe utility for generating unique, human-readable IDs for
 * Books, Members, and Transactions.
 */
public final class IDGenerator {

    public static final String BOOK_PREFIX = "BK-";
    public static final String MEMBER_PREFIX = "MEM-";
    public static final String TRANSACTION_PREFIX = "TXN-";

    private static final int INITIAL_BOOK_SEQ = 1000;
    private static final int INITIAL_MEMBER_SEQ = 1000;
    private static final int INITIAL_TRANSACTION_SEQ = 10000;

    private static final AtomicInteger bookCounter = new AtomicInteger(INITIAL_BOOK_SEQ);
    private static final AtomicInteger memberCounter = new AtomicInteger(INITIAL_MEMBER_SEQ);
    private static final AtomicInteger transactionCounter = new AtomicInteger(INITIAL_TRANSACTION_SEQ);

    private IDGenerator() {
        throw new UnsupportedOperationException("IDGenerator is a utility class and cannot be instantiated.");
    }

    /**
     * Generates the next unique Book ID (e.g., "BK-1001").
     *
     * @return formatted Book ID
     */
    public static String generateBookId() {
        return BOOK_PREFIX + bookCounter.incrementAndGet();
    }

    /**
     * Generates the next unique Member ID (e.g., "MEM-1001").
     *
     * @return formatted Member ID
     */
    public static String generateMemberId() {
        return MEMBER_PREFIX + memberCounter.incrementAndGet();
    }

    /**
     * Generates the next unique Transaction ID (e.g., "TXN-10001").
     *
     * @return formatted Transaction ID
     */
    public static String generateTransactionId() {
        return TRANSACTION_PREFIX + transactionCounter.incrementAndGet();
    }

    /**
     * Synchronizes the Book ID counter with an existing Book ID loaded from file
     * storage
     * so duplicate IDs are never generated after restarting the application.
     *
     * @param existingId existing Book ID (e.g., "BK-1042")
     */
    public static void syncBookId(String existingId) {
        int extracted = extractNumericPart(existingId, BOOK_PREFIX);
        bookCounter.updateAndGet(current -> Math.max(current, extracted));
    }

    /**
     * Synchronizes the Member ID counter with an existing Member ID loaded from
     * file storage.
     *
     * @param existingId existing Member ID (e.g., "MEM-1015")
     */
    public static void syncMemberId(String existingId) {
        int extracted = extractNumericPart(existingId, MEMBER_PREFIX);
        memberCounter.updateAndGet(current -> Math.max(current, extracted));
    }

    /**
     * Synchronizes the Transaction ID counter with an existing Transaction ID
     * loaded from storage.
     *
     * @param existingId existing Transaction ID (e.g., "TXN-10089")
     */
    public static void syncTransactionId(String existingId) {
        int extracted = extractNumericPart(existingId, TRANSACTION_PREFIX);
        transactionCounter.updateAndGet(current -> Math.max(current, extracted));
    }

    /**
     * Extracts the numeric suffix from an ID string.
     */
    private static int extractNumericPart(String id, String prefix) {
        if (id == null || !id.startsWith(prefix)) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(prefix.length()).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}