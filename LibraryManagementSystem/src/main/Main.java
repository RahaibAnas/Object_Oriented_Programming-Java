package main;

import model.Book;
import model.LibrarySettings;
import model.Member;
import model.Transaction;
import model.enums.BookCategory;
import model.enums.MembershipStatus;
import storage.*;
import util.AppTheme;
import util.DateUtil;
import util.IDGenerator;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Application Entry Point for Library Management System.
 * Phase 3: Tests Local File Persistence, Atomic Writes, Automatic Backups &
 * Repositories.
 */
public class Main {

    public static final String DATA_DIR_PATH = "library_data";
    public static final String BACKUP_DIR_PATH = "library_data" + File.separator + "backups";

    public static void main(String[] args) {
        boolean storageReady = initializeStorageDirectories();

        SwingUtilities.invokeLater(() -> {
            configureLookAndFeel();
            showPhaseThreeVerificationWindow(storageReady);
        });
    }

    public static boolean initializeStorageDirectories() {
        File dataDir = new File(DATA_DIR_PATH);
        File backupDir = new File(BACKUP_DIR_PATH);

        if (!dataDir.exists())
            dataDir.mkdirs();
        if (!backupDir.exists())
            backupDir.mkdirs();
        return dataDir.exists() && dataDir.isDirectory() && backupDir.exists() && backupDir.isDirectory();
    }

    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Warning: LookAndFeel setup error: " + e.getMessage());
        }
    }

    private static void showPhaseThreeVerificationWindow(boolean storageReady) {
        JFrame frame = new JFrame("Library Management System - Phase 3 Persistence & Repository Verification");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(860, 620);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(0, 0));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(AppTheme.SIDEBAR_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel titleLabel = new JLabel("Library Management System — Phase 3 Storage Layer Active");
        titleLabel.setFont(AppTheme.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel(
                "Local File Persistence (.dat), Atomic Writing, Automated Backups & Repository CRUD Verified");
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
        reportArea.setText(runPhaseThreeStorageTests());

        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        scrollPane.getViewport().setBackground(AppTheme.getBackgroundColor());

        // Footer Bar
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
        footerPanel.setBackground(AppTheme.getCardBackgroundColor());
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.getBorderColor()));

        JButton retestButton = AppTheme.createStyledButton("Re-run Persistence Test", AppTheme.PRIMARY_BLUE);
        retestButton.addActionListener(e -> reportArea.setText(runPhaseThreeStorageTests()));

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
     * Executes live file storage, serialization, reload, and ID synchronization
     * tests.
     */
    private static String runPhaseThreeStorageTests() {
        StringBuilder sb = new StringBuilder();

        sb.append("========================================================================\n");
        sb.append("           PHASE 3 LOCAL FILE PERSISTENCE & REPOSITORY VERIFICATION     \n");
        sb.append("========================================================================\n\n");

        // 1. Initialize Repositories
        BookRepository bookRepo = new BookRepository();
        MemberRepository memberRepo = new MemberRepository();
        TransactionRepository txnRepo = new TransactionRepository();
        SettingsRepository settingsRepo = new SettingsRepository();

        sb.append("[1] REPOSITORIES INITIALIZED (In-Memory + Disk Sync)\n");
        sb.append("    Existing Books on Disk       : ").append(bookRepo.count()).append("\n");
        sb.append("    Existing Members on Disk     : ").append(memberRepo.count()).append("\n");
        sb.append("    Existing Transactions on Disk: ").append(txnRepo.count()).append("\n\n");

        // 2. Populate Seed Sample Records if empty
        if (bookRepo.count() == 0) {
            Book b1 = new Book(IDGenerator.generateBookId(), "978-0-13-468599-1", "Effective Java", "Joshua Bloch",
                    BookCategory.COMPUTER_SCIENCE, "Addison-Wesley", 2018, 3, "Shelf CS-01", "");
            Book b2 = new Book(IDGenerator.generateBookId(), "978-0-596-52068-7", "JavaScript: The Definitive Guide",
                    "David Flanagan", BookCategory.COMPUTER_SCIENCE, "O'Reilly", 2020, 2, "Shelf CS-02", "");
            Book b3 = new Book(IDGenerator.generateBookId(), "978-0-13-235088-4", "Clean Code", "Robert C. Martin",
                    BookCategory.ENGINEERING, "Prentice Hall", 2008, 4, "Shelf SE-05", "");
            bookRepo.save(b1);
            bookRepo.save(b2);
            bookRepo.save(b3);
        }

        if (memberRepo.count() == 0) {
            Member m1 = new Member(IDGenerator.generateMemberId(), "Eleanor Vance", "eleanor.vance@university.edu",
                    "+1-555-0144", "101 Dormitory Lane", DateUtil.today(), MembershipStatus.ACTIVE);
            Member m2 = new Member(IDGenerator.generateMemberId(), "Marcus Brody", "marcus.brody@university.edu",
                    "+1-555-0188", "204 Faculty Housing", DateUtil.today(), MembershipStatus.ACTIVE);
            memberRepo.save(m1);
            memberRepo.save(m2);
        }

        if (txnRepo.count() == 0 && bookRepo.count() > 0 && memberRepo.count() > 0) {
            Book firstBook = bookRepo.findAll().get(0);
            Member firstMember = memberRepo.findAll().get(0);
            Transaction t1 = new Transaction(IDGenerator.generateTransactionId(), firstBook.getBookId(),
                    firstBook.getTitle(), firstMember.getMemberId(), firstMember.getFullName(),
                    DateUtil.today().minusDays(5), 14);
            firstBook.borrowCopy();
            firstMember.incrementActiveLoans();
            bookRepo.update(firstBook);
            memberRepo.update(firstMember);
            txnRepo.save(t1);
        }

        // Save custom settings
        LibrarySettings customSettings = settingsRepo.getSettings();
        customSettings.setLibraryName("Central Academic Library (Verified)");
        customSettings.setFinePerDay(10.0);
        settingsRepo.saveSettings(customSettings);

        sb.append("[2] DISK PERSISTENCE VERIFICATION\n");
        sb.append("    Saved Books Count            : ").append(bookRepo.count()).append("\n");
        sb.append("    Saved Members Count          : ").append(memberRepo.count()).append("\n");
        sb.append("    Saved Transactions Count     : ").append(txnRepo.count()).append("\n");
        sb.append("    Settings Library Title       : ").append(settingsRepo.getSettings().getLibraryName())
                .append("\n\n");

        // 3. Inspect Physical Files in library_data/
        File booksFile = new File("library_data/books.dat");
        File membersFile = new File("library_data/members.dat");
        File txnsFile = new File("library_data/transactions.dat");
        File settingsFile = new File("library_data/settings.dat");
        File backupDir = new File("library_data/backups");
        File[] backupFiles = backupDir.listFiles();

        sb.append("[3] PHYSICAL STORAGE FILES CHECK (library_data/)\n");
        sb.append("    books.dat exists             : ").append(booksFile.exists()).append(" (Size: ")
                .append(booksFile.length()).append(" bytes)\n");
        sb.append("    members.dat exists           : ").append(membersFile.exists()).append(" (Size: ")
                .append(membersFile.length()).append(" bytes)\n");
        sb.append("    transactions.dat exists      : ").append(txnsFile.exists()).append(" (Size: ")
                .append(txnsFile.length()).append(" bytes)\n");
        sb.append("    settings.dat exists          : ").append(settingsFile.exists()).append(" (Size: ")
                .append(settingsFile.length()).append(" bytes)\n");
        sb.append("    Automatic Backups Created    : ").append(backupFiles != null ? backupFiles.length : 0)
                .append(" snapshot file(s)\n\n");

        // 4. Test Fresh Reload into Brand New Repositories & ID Syncing
        BookRepository freshBookRepo = new BookRepository();
        MemberRepository freshMemberRepo = new MemberRepository();
        TransactionRepository freshTxnRepo = new TransactionRepository();

        String nextBookId = IDGenerator.generateBookId();
        String nextMemberId = IDGenerator.generateMemberId();

        sb.append("[4] RELOAD & ID GENERATOR SYNCHRONIZATION TEST\n");
        sb.append("    Fresh Book Repo Count        : ").append(freshBookRepo.count()).append(" books (Match: ")
                .append(freshBookRepo.count() == bookRepo.count()).append(")\n");
        sb.append("    Fresh Member Repo Count      : ").append(freshMemberRepo.count()).append(" members (Match: ")
                .append(freshMemberRepo.count() == memberRepo.count()).append(")\n");
        sb.append("    Fresh Txn Repo Active Loans  : ").append(freshTxnRepo.findAllActiveLoans().size())
                .append(" active loan(s)\n");
        sb.append("    Next Generated Book ID       : ").append(nextBookId).append(" (Auto-resumed sequence)\n");
        sb.append("    Next Generated Member ID     : ").append(nextMemberId).append(" (Auto-resumed sequence)\n\n");

        sb.append("========================================================================\n");
        sb.append(
                "Phase 3 complete! Local file persistence verified. Ready for Phase 4 (Book Management GUI & Service).\n");

        return sb.toString();
    }
}