package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import manager.LibraryManager;
import model.Loan;

/**
 * Issue/Return screen.
 *
 * Uses composition around a root JPanel so it can be embedded inside
 * Dashboard via getPanel(). The GUI validates only whether required input
 * fields are empty; book availability, member status, loan existence, and
 * return rules are validated by LibraryManager and the model classes.
 */
public class IssueReturnPanel {

    private static final Color PRIMARY_DARK = new Color(20, 33, 61);
    private static final Color SECONDARY = new Color(41, 84, 144);
    private static final Color BACKGROUND = new Color(240, 242, 245);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color MUTED_TEXT = new Color(95, 102, 112);
    private static final Color BORDER_COLOR = new Color(218, 224, 232);

    private static final String[] ACTIVE_LOAN_COLUMNS = {
            "Loan ID", "Book ID", "Book Title", "Member ID",
            "Member Name", "Issue Date", "Due Date", "Status"
    };

    private static final String[] LOAN_HISTORY_COLUMNS = {
            "Loan ID", "Book Title", "Member Name", "Issue Date",
            "Due Date", "Return Date", "Status", "Fine (Rs.)"
    };

    private final JPanel rootPanel;
    private final LibraryManager libraryManager;

    private JTextField bookIdField;
    private JTextField memberIdField;
    private JTextField loanIdField;

    private JButton issueBookButton;
    private JButton returnBookButton;
    private JButton refreshButton;

    private JTable activeLoansTable;
    private JTable loanHistoryTable;
    private DefaultTableModel activeLoansTableModel;
    private DefaultTableModel loanHistoryTableModel;

    public IssueReturnPanel(LibraryManager libraryManager) {
        if (libraryManager == null) {
            throw new IllegalArgumentException(
                    "IssueReturnPanel needs a LibraryManager.");
        }
        this.libraryManager = libraryManager;

        this.rootPanel = new JPanel(new BorderLayout(12, 12));
        this.rootPanel.setBackground(BACKGROUND);
        this.rootPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        this.rootPanel.add(buildTitlePanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(buildTransactionPanel(), BorderLayout.NORTH);
        centerPanel.add(buildTablesPanel(), BorderLayout.CENTER);

        this.rootPanel.add(centerPanel, BorderLayout.CENTER);

        refreshLoanTables();
    }

    public JPanel getPanel() {
        return rootPanel;
    }

    // ==================== UI CONSTRUCTION ====================

    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Issue / Return Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel(
                "Issue books, process returns and view loan history");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(MUTED_TEXT);

        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        panel.add(textPanel, BorderLayout.WEST);

        refreshButton = createOutlineButton("Refresh Loans");
        refreshButton.addActionListener(e -> handleRefreshLoans());
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel buildTransactionPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setOpaque(false);
        panel.add(buildIssueCard());
        panel.add(buildReturnCard());
        return panel;
    }

    private JPanel buildIssueCard() {
        JPanel card = createCard();

        card.add(createSectionHeading("Issue Book"), BorderLayout.NORTH);

        bookIdField = new JTextField();
        memberIdField = new JTextField();

        JPanel formPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        formPanel.setOpaque(false);
        formPanel.add(createFieldPanel("Book ID", bookIdField));
        formPanel.add(createFieldPanel("Member ID", memberIdField));
        card.add(formPanel, BorderLayout.CENTER);

        issueBookButton = createFilledButton("Issue Book", SECONDARY);
        issueBookButton.addActionListener(e -> handleIssueBook());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(issueBookButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildReturnCard() {
        JPanel card = createCard();

        card.add(createSectionHeading("Return Book"), BorderLayout.NORTH);

        loanIdField = new JTextField();

        JPanel formPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        formPanel.setOpaque(false);
        formPanel.add(createFieldPanel("Loan ID", loanIdField));

        JLabel hintLabel = new JLabel(
                "Select an active loan below or type its Loan ID.");
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        hintLabel.setForeground(MUTED_TEXT);
        formPanel.add(hintLabel);

        card.add(formPanel, BorderLayout.CENTER);

        returnBookButton = createFilledButton(
                "Return Book", new Color(34, 139, 94));
        returnBookButton.addActionListener(e -> handleReturnBook());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(returnBookButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildTablesPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 12));
        panel.setOpaque(false);
        panel.add(buildActiveLoansCard());
        panel.add(buildLoanHistoryCard());
        return panel;
    }

    private JPanel buildActiveLoansCard() {
        JPanel card = createCard();
        card.add(createSectionHeading("Active Loans"), BorderLayout.NORTH);

        activeLoansTableModel = new DefaultTableModel(ACTIVE_LOAN_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activeLoansTable = new JTable(activeLoansTableModel);

        configureTable(activeLoansTable);
        setColumnWidths(activeLoansTable,
                new int[] { 70, 80, 170, 80, 140, 100, 100, 80 });

        // Selecting an active loan copies its ID into the return field.
        activeLoansTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int selectedRow = activeLoansTable.getSelectedRow();
                if (selectedRow >= 0) {
                    Object loanId = activeLoansTable.getValueAt(selectedRow, 0);
                    loanIdField.setText(String.valueOf(loanId));
                }
            }
        });

        card.add(new JScrollPane(activeLoansTable), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildLoanHistoryCard() {
        JPanel card = createCard();
        card.add(createSectionHeading("Loan History"), BorderLayout.NORTH);

        loanHistoryTableModel = new DefaultTableModel(LOAN_HISTORY_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        loanHistoryTable = new JTable(loanHistoryTableModel);

        configureTable(loanHistoryTable);
        setColumnWidths(loanHistoryTable,
                new int[] { 70, 170, 140, 100, 100, 100, 80, 90 });

        card.add(new JScrollPane(loanHistoryTable), BorderLayout.CENTER);
        return card;
    }

    private JPanel createCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        return card;
    }

    private JLabel createSectionHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(PRIMARY_DARK);
        return label;
    }

    private JPanel createFieldPanel(String labelText, JTextField textField) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(MUTED_TEXT);

        textField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panel.add(label, BorderLayout.NORTH);
        panel.add(textField, BorderLayout.CENTER);
        return panel;
    }

    private void configureTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));
    }

    private void setColumnWidths(JTable table, int[] widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private JButton createFilledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        return button;
    }

    private JButton createOutlineButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(CARD_WHITE);
        button.setForeground(PRIMARY_DARK);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 205)),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        return button;
    }

    // ==================== EVENT HANDLING ====================

    private void handleRefreshLoans() {
        refreshLoanTables();
        JOptionPane.showMessageDialog(
                rootPanel,
                "Active loans and loan history were refreshed.",
                "Loans Refreshed",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleIssueBook() {
        String bookId = bookIdField.getText().trim();
        String memberId = memberIdField.getText().trim();

        if (bookId.isEmpty() || memberId.isEmpty()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please enter both Book ID and Member ID.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // The backend performs all business validation.
            Loan loan = libraryManager.issueBook(bookId, memberId);

            bookIdField.setText("");
            memberIdField.setText("");
            refreshLoanTables();

            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Book issued successfully.\n"
                            + "Loan ID: " + loan.getLoanId() + "\n"
                            + "Book: " + loan.getBook().getTitle() + "\n"
                            + "Member: " + loan.getMember().getName() + "\n"
                            + "Issue Date: " + loan.getIssueDate() + "\n"
                            + "Due Date: " + loan.getDueDate(),
                    "Book Issued",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showBackendError("Cannot Issue Book", exception);
        }
    }

    private void handleReturnBook() {
        String loanId = loanIdField.getText().trim();

        if (loanId.isEmpty()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please enter or select a Loan ID.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // returnBook returns the calculated fine as a double.
            double fine = libraryManager.returnBook(loanId);

            loanIdField.setText("");
            refreshLoanTables();

            String fineMessage = fine > 0.0
                    ? "Overdue fine: Rs. " + formatFine(fine)
                    : "No overdue fine.";

            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Book returned successfully.\n" + fineMessage,
                    "Book Returned",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            // Includes an attempt to return an already returned loan.
            showBackendError("Cannot Return Book", exception);
        }
    }

    private void showBackendError(String title, Exception exception) {
        JOptionPane.showMessageDialog(
                rootPanel,
                exception.getMessage(),
                title,
                JOptionPane.ERROR_MESSAGE);
    }

    // ==================== TABLE LOADING ====================

    /**
     * Reloads both tables from the backend.
     * Public so Dashboard can refresh this card whenever it is opened.
     */
    public void refreshLoanTables() {
        activeLoansTable.clearSelection();
        populateActiveLoansTable(libraryManager.getActiveLoans());
        populateLoanHistoryTable(libraryManager.getAllLoans());
    }

    private void populateActiveLoansTable(ArrayList<Loan> activeLoans) {
        activeLoansTableModel.setRowCount(0);

        for (Loan loan : activeLoans) {
            Object[] row = {
                    loan.getLoanId(),
                    loan.getBook().getItemId(),
                    loan.getBook().getTitle(),
                    loan.getMember().getId(),
                    loan.getMember().getName(),
                    formatDate(loan.getIssueDate()),
                    formatDate(loan.getDueDate()),
                    loan.getStatus()
            };
            activeLoansTableModel.addRow(row);
        }
    }

    private void populateLoanHistoryTable(ArrayList<Loan> allLoans) {
        loanHistoryTableModel.setRowCount(0);

        for (Loan loan : allLoans) {
            Object[] row = {
                    loan.getLoanId(),
                    loan.getBook().getTitle(),
                    loan.getMember().getName(),
                    formatDate(loan.getIssueDate()),
                    formatDate(loan.getDueDate()),
                    formatDate(loan.getReturnDate()),
                    loan.getStatus(),
                    // For a returned loan this is the final fine.
                    // For an active loan it is the fine accumulated so far.
                    formatFine(loan.calculateFine())
            };
            loanHistoryTableModel.addRow(row);
        }
    }

    private String formatDate(LocalDate date) {
        return date == null ? "-" : date.toString();
    }

    private String formatFine(double fine) {
        return String.format("%.2f", fine);
    }
}
