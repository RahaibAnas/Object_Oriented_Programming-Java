package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import manager.LibraryManager;
import manager.ReportManager;
import model.Librarian;

/**
 * Main application window connecting all 4 GUI modules to CardLayout.
 */
public class Dashboard extends JFrame implements ActionListener {

    // Palette
    private static final Color PRIMARY_DARK = new Color(20, 33, 61);
    private static final Color SECONDARY = new Color(41, 84, 144);
    private static final Color BACKGROUND = new Color(240, 242, 245);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color ERROR = new Color(178, 34, 52);
    private static final Color MUTED_TEXT = new Color(95, 102, 112);

    // Card identifiers
    private static final String CARD_HOME = "CARD_HOME";
    private static final String CARD_BOOKS = "CARD_BOOKS";
    private static final String CARD_MEMBERS = "CARD_MEMBERS";
    private static final String CARD_ISSUE_RETURN = "CARD_ISSUE_RETURN";
    private static final String CARD_REPORTS = "CARD_REPORTS";

    private LibraryManager libraryManager;
    private Librarian librarian;
    private ReportManager reportManager;
    private String loggedInUsername;

    // Real Management Panels
    private BookPanel bookPanel;
    private MemberPanel memberPanel;
    private IssueReturnPanel issueReturnPanel;
    private ReportPanel reportPanel;

    private CardLayout cardLayout;
    private JPanel contentPanel;

    // Navigation buttons
    private JButton homeNavButton;
    private JButton booksNavButton;
    private JButton membersNavButton;
    private JButton issueReturnNavButton;
    private JButton reportsNavButton;
    private JButton headerLogoutButton;
    private JButton sidebarLogoutButton;
    private JButton refreshButton;

    private ArrayList<JButton> navButtons;

    // Header & Home statistics labels
    private JLabel currentModuleLabel;
    private JLabel totalBooksValue;
    private JLabel totalCopiesValue;
    private JLabel availableCopiesValue;
    private JLabel issuedCopiesValue;
    private JLabel totalMembersValue;
    private JLabel activeLoansValue;

    public Dashboard(LibraryManager libraryManager, Librarian librarian, String loggedInUsername) {
        if (libraryManager == null || librarian == null) {
            throw new IllegalArgumentException("Dashboard needs a LibraryManager and a Librarian.");
        }
        this.libraryManager = libraryManager;
        this.librarian = librarian;
        this.loggedInUsername = loggedInUsername;
        this.reportManager = new ReportManager(libraryManager);

        setTitle("Library Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        setContentPane(buildRootPanel());
        showCard(homeNavButton, CARD_HOME, "Dashboard Home");
        setVisible(true);
    }

    private JPanel buildRootPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);
        root.add(buildHeaderPanel(), BorderLayout.NORTH);
        root.add(buildSidebarPanel(), BorderLayout.WEST);
        root.add(buildContentPanel(), BorderLayout.CENTER);
        return root;
    }

    // ==================== HEADER ====================

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 3));
        titlePanel.setBackground(PRIMARY_DARK);

        JLabel appLabel = new JLabel("Library Management System");
        appLabel.setForeground(Color.WHITE);
        appLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));

        currentModuleLabel = new JLabel("Module: Dashboard Home");
        currentModuleLabel.setForeground(new Color(168, 189, 219));
        currentModuleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        titlePanel.add(appLabel);
        titlePanel.add(currentModuleLabel);
        header.add(titlePanel, BorderLayout.WEST);

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + librarian.getName() + "  (" + loggedInUsername + ")");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        header.add(welcomeLabel, BorderLayout.CENTER);

        headerLogoutButton = new JButton("Logout");
        headerLogoutButton.setBackground(ERROR);
        headerLogoutButton.setForeground(Color.WHITE);
        headerLogoutButton.setOpaque(true);
        headerLogoutButton.setFocusPainted(false);
        headerLogoutButton.setBorderPainted(false);
        headerLogoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        headerLogoutButton.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        headerLogoutButton.addActionListener(this);
        header.add(headerLogoutButton, BorderLayout.EAST);

        return header;
    }

    // ==================== SIDEBAR ====================

    private JPanel buildSidebarPanel() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(PRIMARY_DARK);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(12, 20, 40)));

        JPanel navPanel = new JPanel(new GridLayout(5, 1, 0, 4));
        navPanel.setBackground(PRIMARY_DARK);
        navPanel.setBorder(BorderFactory.createEmptyBorder(18, 10, 10, 10));

        homeNavButton = createSidebarButton("Dashboard Home");
        booksNavButton = createSidebarButton("Book Management");
        membersNavButton = createSidebarButton("Member Management");
        issueReturnNavButton = createSidebarButton("Issue / Return");
        reportsNavButton = createSidebarButton("Reports");

        navPanel.add(homeNavButton);
        navPanel.add(booksNavButton);
        navPanel.add(membersNavButton);
        navPanel.add(issueReturnNavButton);
        navPanel.add(reportsNavButton);

        navButtons = new ArrayList<JButton>();
        navButtons.add(homeNavButton);
        navButtons.add(booksNavButton);
        navButtons.add(membersNavButton);
        navButtons.add(issueReturnNavButton);
        navButtons.add(reportsNavButton);

        sidebarLogoutButton = createSidebarButton("Logout");
        sidebarLogoutButton.setBackground(ERROR);

        JPanel logoutPanel = new JPanel(new GridLayout(1, 1));
        logoutPanel.setBackground(PRIMARY_DARK);
        logoutPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 18, 10));
        logoutPanel.add(sidebarLogoutButton);

        sidebar.add(navPanel, BorderLayout.NORTH);
        sidebar.add(logoutPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBackground(PRIMARY_DARK);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        button.addActionListener(this);
        return button;
    }

    // ==================== CONTENT CARDS ====================

    private JPanel buildContentPanel() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BACKGROUND);

        // 1. Home statistics card
        contentPanel.add(buildHomePanel(), CARD_HOME);

        // 2. Connect REAL screens (sharing the single LibraryManager instance)
        bookPanel = new BookPanel(libraryManager);
        memberPanel = new MemberPanel(libraryManager);
        issueReturnPanel = new IssueReturnPanel(libraryManager);
        reportPanel = new ReportPanel(libraryManager, reportManager);

        contentPanel.add(bookPanel, CARD_BOOKS);
        contentPanel.add(memberPanel, CARD_MEMBERS);
        contentPanel.add(issueReturnPanel, CARD_ISSUE_RETURN);
        contentPanel.add(reportPanel, CARD_REPORTS);

        return contentPanel;
    }

    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Dashboard Home");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel("Live library statistics");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(MUTED_TEXT);

        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 15, 15));
        statsGrid.setOpaque(false);

        totalBooksValue = createStatCard(statsGrid, "Total Book Titles");
        totalCopiesValue = createStatCard(statsGrid, "Total Book Copies");
        availableCopiesValue = createStatCard(statsGrid, "Available Copies");
        issuedCopiesValue = createStatCard(statsGrid, "Issued Copies");
        totalMembersValue = createStatCard(statsGrid, "Total Members");
        activeLoansValue = createStatCard(statsGrid, "Active Loans");

        JPanel refreshPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        refreshPanel.setOpaque(false);

        refreshButton = new JButton("Refresh Statistics");
        refreshButton.setBackground(SECONDARY);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setOpaque(true);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorderPainted(false);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refreshButton.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        refreshButton.addActionListener(this);
        refreshPanel.add(refreshButton);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(statsGrid, BorderLayout.CENTER);
        panel.add(refreshPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel createStatCard(JPanel grid, String caption) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 224, 232)),
                BorderFactory.createEmptyBorder(18, 10, 18, 10)));

        JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(SECONDARY);

        JLabel captionLabel = new JLabel(caption, SwingConstants.CENTER);
        captionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        captionLabel.setForeground(MUTED_TEXT);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(captionLabel, BorderLayout.SOUTH);
        grid.add(card);

        return valueLabel;
    }

    // ==================== EVENTS ====================

    @Override
    public void actionPerformed(ActionEvent event) {
        Object source = event.getSource();

        if (source == homeNavButton) {
            showCard(homeNavButton, CARD_HOME, "Dashboard Home");
        } else if (source == booksNavButton) {
            showCard(booksNavButton, CARD_BOOKS, "Book Management");
        } else if (source == membersNavButton) {
            showCard(membersNavButton, CARD_MEMBERS, "Member Management");
        } else if (source == issueReturnNavButton) {
            showCard(issueReturnNavButton, CARD_ISSUE_RETURN, "Issue / Return");
        } else if (source == reportsNavButton) {
            showCard(reportsNavButton, CARD_REPORTS, "Reports");
        } else if (source == refreshButton) {
            refreshStats();
            JOptionPane.showMessageDialog(this,
                    "Statistics refreshed from the backend.",
                    "Refresh",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if (source == headerLogoutButton || source == sidebarLogoutButton) {
            handleLogout();
        }
    }

    private void showCard(JButton selectedButton, String cardId, String moduleName) {
        cardLayout.show(contentPanel, cardId);
        currentModuleLabel.setText("Module: " + moduleName);
        highlightSidebarButton(selectedButton);

        // Auto-refresh the active card with latest data
        if (CARD_HOME.equals(cardId)) {
            refreshStats();
        } else if (CARD_BOOKS.equals(cardId)) {
            bookPanel.refreshTable();
        } else if (CARD_MEMBERS.equals(cardId)) {
            memberPanel.refreshTable();
        } else if (CARD_ISSUE_RETURN.equals(cardId)) {
            issueReturnPanel.refreshLoanTables();
        } else if (CARD_REPORTS.equals(cardId)) {
            reportPanel.refreshReports();
        }
    }

    private void highlightSidebarButton(JButton selectedButton) {
        for (int i = 0; i < navButtons.size(); i++) {
            JButton button = navButtons.get(i);
            if (button == selectedButton) {
                button.setBackground(SECONDARY);
            } else {
                button.setBackground(PRIMARY_DARK);
            }
        }
    }

    private void refreshStats() {
        totalBooksValue.setText(String.valueOf(reportManager.getTotalBooks()));
        totalCopiesValue.setText(String.valueOf(reportManager.getTotalCopies()));
        availableCopiesValue.setText(String.valueOf(reportManager.getAvailableCopies()));
        issuedCopiesValue.setText(String.valueOf(reportManager.getIssuedCopies()));
        totalMembersValue.setText(String.valueOf(reportManager.getTotalMembers()));
        activeLoansValue.setText(String.valueOf(reportManager.getActiveLoans()));
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            new LoginFrame(libraryManager, librarian);
            dispose();
        }
    }
}