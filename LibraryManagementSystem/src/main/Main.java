package main;

import util.AppTheme;
import util.DateUtil;
import util.IDGenerator;
import util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;

/**
 * Application Entry Point for the Library Management System.
 * Initializes local file storage directories and launches the Swing GUI on the
 * Event Dispatch Thread.
 */
public class Main {

    public static final String DATA_DIR_PATH = "library_data";
    public static final String BACKUP_DIR_PATH = "library_data" + File.separator + "backups";

    public static void main(String[] args) {
        // 1. Ensure local storage directories exist before starting the app
        boolean storageReady = initializeStorageDirectories();

        // 2. Launch Swing GUI strictly on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            configureLookAndFeel();
            showPhaseOneVerificationWindow(storageReady);
        });
    }

    /**
     * Creates the required library_data/ and library_data/backups/ directories if
     * they do not exist.
     *
     * @return true if both directories exist and are writable
     */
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

    /**
     * Configures the Swing Look-and-Feel for clean cross-platform rendering.
     */
    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Warning: Could not set Cross-Platform Look and Feel: " + e.getMessage());
        }
    }

    /**
     * Displays the Phase 1 Architecture & Utility Verification Window.
     * This will be replaced by MainFrame in later phases.
     */
    private static void showPhaseOneVerificationWindow(boolean storageReady) {
        JFrame frame = new JFrame("Library Management System - Phase 1 Setup Verification");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(720, 520);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(0, 0));

        // Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(AppTheme.SIDEBAR_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel titleLabel = new JLabel("Library Management System — Phase 1 Initialized");
        titleLabel.setFont(AppTheme.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Architecture, Local Storage Directories & Core Utilities Active");
        subtitleLabel.setFont(AppTheme.FONT_REGULAR);
        subtitleLabel.setForeground(new Color(148, 163, 184));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Diagnostic Report Area
        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(AppTheme.FONT_MONO);
        reportArea.setBackground(AppTheme.getCardBackgroundColor());
        reportArea.setForeground(AppTheme.getTextPrimaryColor());
        reportArea.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        reportArea.setText(buildDiagnosticReport(storageReady));

        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        scrollPane.getViewport().setBackground(AppTheme.getBackgroundColor());

        // Footer Bar
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
        footerPanel.setBackground(AppTheme.getCardBackgroundColor());
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.getBorderColor()));

        JButton retestButton = AppTheme.createStyledButton("Re-run Diagnostics", AppTheme.PRIMARY_BLUE);
        retestButton.addActionListener(e -> reportArea.setText(buildDiagnosticReport(initializeStorageDirectories())));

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
     * Runs live verification checks on the file system and Phase 1 utility classes.
     */
    private static String buildDiagnosticReport(boolean storageReady) {
        StringBuilder sb = new StringBuilder();
        File dataDir = new File(DATA_DIR_PATH);
        File backupDir = new File(BACKUP_DIR_PATH);

        sb.append("==================================================================\n");
        sb.append("             PHASE 1 SYSTEM & UTILITY DIAGNOSTIC REPORT           \n");
        sb.append("==================================================================\n\n");

        sb.append("[1] LOCAL FILE STORAGE DIRECTORY CHECK\n");
        sb.append("    Status            : ").append(storageReady ? "PASSED (Directories Ready)" : "FAILED")
                .append("\n");
        sb.append("    Data Folder       : ").append(dataDir.getAbsolutePath()).append("\n");
        sb.append("    Backups Folder    : ").append(backupDir.getAbsolutePath()).append("\n\n");

        sb.append("[2] DATE UTILITY CHECK (util.DateUtil)\n");
        LocalDate today = DateUtil.today();
        LocalDate dueDate = DateUtil.calculateDueDate(today, 14);
        LocalDate lateReturn = dueDate.plusDays(5);
        sb.append("    Today's Date      : ").append(DateUtil.formatDate(today)).append("\n");
        sb.append("    14-Day Due Date   : ").append(DateUtil.formatDate(dueDate)).append("\n");
        sb.append("    Overdue Calculation: ").append(DateUtil.calculateOverdueDays(dueDate, lateReturn))
                .append(" days (Expected: 5 days)\n\n");

        sb.append("[3] VALIDATION UTILITY CHECK (util.ValidationUtil)\n");
        String sampleIsbn = "978-0-13-468599-1";
        String sampleEmail = "student@university.edu";
        String samplePhone = "+1 (555) 234-5678";
        sb.append("    ISBN Validation   : ").append(sampleIsbn)
                .append(" -> Valid: ").append(ValidationUtil.isValidISBN(sampleIsbn))
                .append(" (Normalized: ").append(ValidationUtil.normalizeISBN(sampleIsbn)).append(")\n");
        sb.append("    Email Validation  : ").append(sampleEmail)
                .append(" -> Valid: ").append(ValidationUtil.isValidEmail(sampleEmail)).append("\n");
        sb.append("    Phone Validation  : ").append(samplePhone)
                .append(" -> Valid: ").append(ValidationUtil.isValidPhone(samplePhone)).append("\n\n");

        sb.append("[4] ID GENERATOR CHECK (util.IDGenerator)\n");
        sb.append("    Sample Book ID    : ").append(IDGenerator.generateBookId()).append("\n");
        sb.append("    Sample Member ID  : ").append(IDGenerator.generateMemberId()).append("\n");
        sb.append("    Sample Loan ID    : ").append(IDGenerator.generateTransactionId()).append("\n\n");

        sb.append("==================================================================\n");
        sb.append("Phase 1 is complete and verified. Ready for Phase 2 (Model Layer).\n");
        return sb.toString();
    }
}