package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import manager.LibraryManager;
import manager.ReportManager;
import model.Book;

/**
 * Displays live library statistics and reports.
 *
 * This class stores no books, members or loans. Every refresh reads
 * current data from LibraryManager and ReportManager.
 */
public class ReportPanel extends JPanel implements ActionListener {

    private static final Color PRIMARY_DARK = new Color(20, 33, 61);
    private static final Color SECONDARY = new Color(41, 84, 144);
    private static final Color BACKGROUND = new Color(240, 242, 245);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color MUTED_TEXT = new Color(95, 102, 112);
    private static final Color BORDER_COLOR = new Color(218, 224, 232);

    private static final String[] AVAILABILITY_COLUMNS = {
            "Book ID", "Book Title", "Author",
            "Total Copies", "Available Copies"
    };

    private static final String[] ISSUED_BOOK_COLUMNS = {
            "Book ID", "Book Title", "Author",
            "Total Copies", "Available Copies", "Issued Copies"
    };

    private LibraryManager libraryManager;
    private ReportManager reportManager;

    private JLabel totalBookTitlesValue;
    private JLabel totalBookCopiesValue;
    private JLabel availableCopiesValue;
    private JLabel issuedCopiesValue;
    private JLabel totalMembersValue;
    private JLabel activeMembersValue;
    private JLabel inactiveMembersValue;
    private JLabel totalLoansValue;
    private JLabel activeLoansValue;
    private JLabel returnedLoansValue;
    private JLabel totalFinesValue;

    private JButton refreshReportsButton;

    private JTable availabilityTable;
    private JTable issuedBooksTable;
    private NonEditableTableModel availabilityTableModel;
    private NonEditableTableModel issuedBooksTableModel;

    public ReportPanel(LibraryManager libraryManager,
            ReportManager reportManager) {
        if (libraryManager == null || reportManager == null) {
            throw new IllegalArgumentException(
                    "ReportPanel needs a LibraryManager and a ReportManager.");
        }

        this.libraryManager = libraryManager;
        this.reportManager = reportManager;

        setLayout(new BorderLayout(12, 12));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildTitlePanel(), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(12, 12));
        contentPanel.setOpaque(false);
        contentPanel.add(buildSummaryPanel(), BorderLayout.NORTH);
        contentPanel.add(buildTablesPanel(), BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);

        refreshReports();
    }

    // ==================== UI CONSTRUCTION ====================

    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 2));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("Library Reports");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel(
                "Live statistics, book availability and issued books");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(MUTED_TEXT);

        panel.add(titleLabel);
        panel.add(subtitleLabel);
        return panel;
    }

    private JPanel buildSummaryPanel() {
        JPanel grid = new JPanel(new GridLayout(3, 4, 10, 10));
        grid.setOpaque(false);

        totalBookTitlesValue = createStatCard(grid, "Total Book Titles");
        totalBookCopiesValue = createStatCard(grid, "Total Book Copies");
        availableCopiesValue = createStatCard(grid, "Available Copies");
        issuedCopiesValue = createStatCard(grid, "Issued Copies");

        totalMembersValue = createStatCard(grid, "Total Members");
        activeMembersValue = createStatCard(grid, "Active Members");
        inactiveMembersValue = createStatCard(grid, "Inactive Members");
        totalLoansValue = createStatCard(grid, "Total Loans");

        activeLoansValue = createStatCard(grid, "Active Loans");
        returnedLoansValue = createStatCard(grid, "Returned Loans");
        totalFinesValue = createStatCard(grid, "Total Fines Collected");

        // Twelfth cell: refresh button card.
        grid.add(buildRefreshCard());

        return grid;
    }

    private JLabel createStatCard(JPanel grid, String caption) {
        JPanel card = createCard();

        JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(SECONDARY);

        JLabel captionLabel = new JLabel(caption, SwingConstants.CENTER);
        captionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        captionLabel.setForeground(MUTED_TEXT);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(captionLabel, BorderLayout.SOUTH);

        grid.add(card);
        return valueLabel;
    }

    private JPanel buildRefreshCard() {
        JPanel card = createCard();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);

        refreshReportsButton = createFilledButton("Refresh Reports", SECONDARY);
        buttonPanel.add(refreshReportsButton);

        card.add(buttonPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTablesPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setOpaque(false);
        panel.add(buildAvailabilityCard());
        panel.add(buildIssuedBooksCard());
        return panel;
    }

    private JPanel buildAvailabilityCard() {
        JPanel card = createCard();
        card.add(createSectionHeading("Book Availability Report"),
                BorderLayout.NORTH);

        availabilityTableModel = new NonEditableTableModel(AVAILABILITY_COLUMNS, 0);
        availabilityTable = new JTable(availabilityTableModel);

        configureTable(availabilityTable);
        setColumnWidths(availabilityTable,
                new int[] { 75, 170, 140, 90, 110 });

        card.add(new JScrollPane(availabilityTable), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildIssuedBooksCard() {
        JPanel card = createCard();
        card.add(createSectionHeading("Currently Issued Books"),
                BorderLayout.NORTH);

        issuedBooksTableModel = new NonEditableTableModel(ISSUED_BOOK_COLUMNS, 0);
        issuedBooksTable = new JTable(issuedBooksTableModel);

        configureTable(issuedBooksTable);
        setColumnWidths(issuedBooksTable,
                new int[] { 70, 150, 120, 80, 100, 90 });

        card.add(new JScrollPane(issuedBooksTable), BorderLayout.CENTER);
        return card;
    }

    private JPanel createCard() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        return card;
    }

    private JLabel createSectionHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(PRIMARY_DARK);
        return label;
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
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        button.addActionListener(this);
        return button;
    }

    // ==================== EVENT HANDLING ====================

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == refreshReportsButton) {
            refreshReports();

            // JOptionPane is imported at the top of this file.
            JOptionPane.showMessageDialog(this,
                    "All reports were refreshed from the backend.",
                    "Reports Refreshed",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ==================== DATA LOADING ====================

    /**
     * Reloads every statistic and table from the current backend data.
     * Public so Dashboard can refresh reports when this card is opened.
     */
    public void refreshReports() {
        totalBookTitlesValue.setText(
                String.valueOf(reportManager.getTotalBooks()));
        totalBookCopiesValue.setText(
                String.valueOf(reportManager.getTotalCopies()));
        availableCopiesValue.setText(
                String.valueOf(reportManager.getAvailableCopies()));
        issuedCopiesValue.setText(
                String.valueOf(reportManager.getIssuedCopies()));

        totalMembersValue.setText(
                String.valueOf(reportManager.getTotalMembers()));
        activeMembersValue.setText(
                String.valueOf(reportManager.getActiveMembers()));
        inactiveMembersValue.setText(
                String.valueOf(reportManager.getInactiveMembers()));

        totalLoansValue.setText(
                String.valueOf(reportManager.getTotalLoans()));
        activeLoansValue.setText(
                String.valueOf(reportManager.getActiveLoans()));
        returnedLoansValue.setText(
                String.valueOf(reportManager.getReturnedLoans()));

        totalFinesValue.setText(
                "Rs. " + formatFine(reportManager.calculateTotalFines()));

        // Show every title, including titles with zero available copies.
        populateAvailabilityTable(libraryManager.getAllBooks());

        // ReportManager returns only books with issued copies greater than zero.
        populateIssuedBooksTable(reportManager.getIssuedBooks());
    }

    private void populateAvailabilityTable(ArrayList<Book> books) {
        availabilityTableModel.setRowCount(0);

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);

            Object[] row = new Object[5];
            row[0] = book.getItemId();
            row[1] = book.getTitle();
            row[2] = book.getAuthor();
            row[3] = Integer.valueOf(book.getTotalCopies());
            row[4] = Integer.valueOf(book.getAvailableCopies());

            availabilityTableModel.addRow(row);
        }
    }

    private void populateIssuedBooksTable(ArrayList<Book> books) {
        issuedBooksTableModel.setRowCount(0);

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);

            Object[] row = new Object[6];
            row[0] = book.getItemId();
            row[1] = book.getTitle();
            row[2] = book.getAuthor();
            row[3] = Integer.valueOf(book.getTotalCopies());
            row[4] = Integer.valueOf(book.getAvailableCopies());
            row[5] = Integer.valueOf(book.getIssuedCopies());

            issuedBooksTableModel.addRow(row);
        }
    }

    private String formatFine(double fine) {
        return String.format("%.2f", fine);
    }

    /** Prevents users from editing report table cells directly. */
    private class NonEditableTableModel extends DefaultTableModel {

        public NonEditableTableModel(Object[] columnNames, int rowCount) {
            super(columnNames, rowCount);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }
}