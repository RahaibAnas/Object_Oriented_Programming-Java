package main;

import model.Book;
import model.LibrarySettings;
import model.Member;
import model.Person;
import model.Searchable;
import model.Transaction;
import model.enums.BookCategory;
import model.enums.MembershipStatus;
import util.AppTheme;
import util.DateUtil;
import util.IDGenerator;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Application Entry Point for Library Management System.
 * Phase 2: Demonstrates OOP Models, Inheritance, Abstraction, and Invariant
 * Verification.
 */
public class Main {

    public static final String DATA_DIR_PATH = "library_data";
    public static final String BACKUP_DIR_PATH = "library_data" + File.separator + "backups";

    public static void main(String[] args) {
        boolean storageReady = initializeStorageDirectories();

        SwingUtilities.invokeLater(() -> {
            configureLookAndFeel();
            showPhaseTwoVerificationWindow(storageReady);
        });
    }

    public static boolean initializeStorageDirectories() {
        File dataDir = new File(DATA_DIR_PATH);
        File backupDir = new File(BACKUP_DIR_PATH);

        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }
        return dataDir.exists() && dataDir.isDirectory() && backupDir.exists() && backupDir.isDirectory();
    }

    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Warning: LookAndFeel setup error: " + e.getMessage());
        }
    }

    private static void showPhaseTwoVerificationWindow(boolean storageReady) {
        JFrame frame = new JFrame("Library Management System - Phase 2 Model & OOP Verification");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(820, 600);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(0, 0));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(AppTheme.SIDEBAR_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel titleLabel = new JLabel("Library Management System — Phase 2 Models Initialized");
        titleLabel.setFont(AppTheme.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel(
                "OOP Architecture: Inheritance, Encapsulation, Polymorphism & Business Invariants Verified");
        subtitleLabel.setFont(AppTheme.FONT_REGULAR);
        subtitleLabel.setForeground(new Color(148, 163, 184));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Report Area
        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(AppTheme.FONT_MONO);
        reportArea.setBackground(AppTheme.getCardBackgroundColor());
        reportArea.setForeground(AppTheme.getTextPrimaryColor());
        reportArea.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        reportArea.setText(buildPhaseTwoOopReport(storageReady));

        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        scrollPane.getViewport().setBackground(AppTheme.getBackgroundColor());

        // Footer Bar
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
        footerPanel.setBackground(AppTheme.getCardBackgroundColor());
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.getBorderColor()));

        JButton retestButton = AppTheme.createStyledButton("Re-run OOP Tests", AppTheme.PRIMARY_BLUE);
        retestButton.addActionListener(e -> reportArea.setText(buildPhaseTwoOopReport(initializeStorageDirectories())));

        JButton exitButton = AppTheme.createStyledButton("Close Verification", AppTheme.DANGER_RED);
        exitButton.addActionListener(e -> System.exit(0));

        footerPanel.add(retestButton);
        footerPanel.add(exitButton);

        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(footerPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    /**
     * Executes live OOP checks across Book, Member, Transaction, and
     * LibrarySettings models.
     */
    private static String buildPhaseTwoOopReport(boolean storageReady) {
        StringBuilder sb = new StringBuilder();

        sb.append("========================================================================\n");
        sb.append("           PHASE 2 DOMAIN MODEL & OOP ARCHITECTURE VERIFICATION         \n");
        sb.append("========================================================================\n\n");

        // 1. INHERITANCE TEST (Person -> Member)
        Member sampleMember = new Member(
                IDGenerator.generateMemberId(),
                "Alice Johnson",
                "alice.johnson@university.edu",
                "+1-555-0199",
                "42 Campus Drive, West Hall",
                DateUtil.today(),
                MembershipStatus.ACTIVE);
        boolean isPersonInstance = sampleMember instanceof Person;

        sb.append("[1] INHERITANCE TEST (Member extends Person)\n");
        sb.append("    Member ID         : ").append(sampleMember.getMemberId()).append("\n");
        sb.append("    Inherited Name    : ").append(sampleMember.getFullName()).append("\n");
        sb.append("    Inherited Email   : ").append(sampleMember.getEmail()).append("\n");
        sb.append("    instanceof Person : ").append(isPersonInstance ? "PASSED (true)" : "FAILED (false)")
                .append("\n\n");

        // 2. ENCAPSULATION & INVARIANT TEST (Book Stock)
        Book sampleBook = new Book(
                IDGenerator.generateBookId(),
                "978-0-13-468599-1",
                "Effective Java (3rd Edition)",
                "Joshua Bloch",
                BookCategory.COMPUTER_SCIENCE,
                "Addison-Wesley",
                2018,
                2, // Total copies = 2
                "Shelf CS-104",
                "");

        sb.append("[2] ENCAPSULATION & INVARIANT TEST (Book Stock Invariants)\n");
        sb.append("    Initial State     : ").append(sampleBook.getAvailableCopies()).append(" / ")
                .append(sampleBook.getTotalCopies()).append(" available\n");
        boolean checkout1 = sampleBook.borrowCopy();
        boolean checkout2 = sampleBook.borrowCopy();
        boolean checkout3 = sampleBook.borrowCopy(); // Should be rejected (0 available)
        sb.append("    Borrow Copy 1     : ")
                .append(checkout1 ? "Success (Avail: " + sampleBook.getAvailableCopies() + ")" : "Failed").append("\n");
        sb.append("    Borrow Copy 2     : ")
                .append(checkout2 ? "Success (Avail: " + sampleBook.getAvailableCopies() + ")" : "Failed").append("\n");
        sb.append("    Borrow Copy 3 (0) : ")
                .append(!checkout3 ? "Blocked Successfully (Available cannot be negative)" : "FAILED").append("\n");
        sampleBook.returnCopy();
        sb.append("    Return Copy 1     : Avail restored to ").append(sampleBook.getAvailableCopies()).append("\n\n");

        // 3. TRANSACTION TEST (Loan, Due Date, and Fines)
        Transaction sampleTxn = new Transaction(
                IDGenerator.generateTransactionId(),
                sampleBook.getBookId(),
                sampleBook.getTitle(),
                sampleMember.getMemberId(),
                sampleMember.getFullName(),
                DateUtil.today().minusDays(20), // Borrowed 20 days ago
                14 // 14 days loan period -> 6 days overdue
        );
        long overdueDays = sampleTxn.getOverdueDays();
        LibrarySettings settings = new LibrarySettings();
        double fine = overdueDays * settings.getFinePerDay();
        sampleTxn.markAsReturned(DateUtil.today(), fine);

        sb.append("[3] TRANSACTION & BUSINESS LOGIC TEST\n");
        sb.append("    Transaction ID    : ").append(sampleTxn.getTransactionId()).append("\n");
        sb.append("    Book Loaned       : ").append(sampleTxn.getBookTitle()).append("\n");
        sb.append("    Borrower          : ").append(sampleTxn.getMemberName()).append("\n");
        sb.append("    Borrow Date       : ").append(DateUtil.formatDate(sampleTxn.getBorrowDate())).append("\n");
        sb.append("    Due Date          : ").append(DateUtil.formatDate(sampleTxn.getDueDate())).append("\n");
        sb.append("    Return Date       : ").append(DateUtil.formatDate(sampleTxn.getReturnDate())).append("\n");
        sb.append("    Overdue Days      : ").append(overdueDays).append(" days\n");
        sb.append("    Fine Calculated   : Rs. ").append(sampleTxn.getFineAmount()).append(" (Rate: Rs.")
                .append(settings.getFinePerDay()).append("/day)\n");
        sb.append("    Final Status      : ").append(sampleTxn.getStatus().getDisplayName()).append("\n\n");

        // 4. POLYMORPHISM & INTERFACE TEST (Searchable & CsvExportable)
        List<Searchable> searchables = new ArrayList<>();
        searchables.add(sampleBook);
        searchables.add(sampleMember);
        searchables.add(sampleTxn);

        sb.append("[4] POLYMORPHISM TEST (Universal Searchable Interface)\n");
        String testQuery = "Joshua";
        for (Searchable item : searchables) {
            sb.append("    Query '").append(testQuery).append("' in [").append(item.getClass().getSimpleName())
                    .append("]: ")
                    .append(item.matchesQuery(testQuery) ? "MATCH FOUND" : "NO MATCH").append("\n");
        }
        sb.append("\n[5] CSV EXPORT CONTRACT TEST\n");
        sb.append("    Book CSV Header   : ").append(sampleBook.getCsvHeader()).append("\n");
        sb.append("    Book CSV Row      : ").append(sampleBook.toCsvRow()).append("\n\n");

        sb.append("========================================================================\n");
        sb.append("Phase 2 Domain Models complete & verified. Ready for Phase 3 (File Repositories).\n");

        return sb.toString();
    }
}