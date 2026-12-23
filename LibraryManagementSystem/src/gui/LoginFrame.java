package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import manager.LibraryManager;
import model.Librarian;

/**
 * The login window of the Library Management System.
 *
 * It receives the shared LibraryManager and the Librarian (whose fixed
 * sample credentials are admin / admin123) from Main. After a successful
 * login it opens the Dashboard with the SAME manager and closes itself.
 */
public class LoginFrame {

    // Colour palette (navy + blue + light gray, matches the Dashboard)
    private static final Color PRIMARY_DARK = new Color(20, 33, 61);
    private static final Color SECONDARY = new Color(41, 84, 144);
    private static final Color BACKGROUND = new Color(240, 242, 245);
    private static final Color MUTED_TEXT = new Color(95, 102, 112);

    private final JFrame frame;
    private final LibraryManager libraryManager;
    private final Librarian librarian;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton clearButton;

    public LoginFrame(LibraryManager libraryManager, Librarian librarian) {
        if (libraryManager == null || librarian == null) {
            throw new IllegalArgumentException("LoginFrame needs a LibraryManager and a Librarian.");
        }
        this.libraryManager = libraryManager;
        this.librarian = librarian;

        this.frame = new JFrame("Library Management System - Login");
        this.frame.setSize(440, 500);
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.frame.setResizable(false);
        this.frame.setLocationRelativeTo(null); // centre the window on the screen

        this.frame.setContentPane(buildRootPanel());
        this.frame.setVisible(true);
    }

    public JFrame getFrame() {
        return frame;
    }

    public void show() {
        frame.setVisible(true);
    }

    /** Root: header (navy) / form area (light gray) / footer. */
    private JPanel buildRootPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);
        root.add(buildHeaderPanel(), BorderLayout.NORTH);
        root.add(buildFormPanel(), BorderLayout.CENTER);
        root.add(buildFooterPanel(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(28, 20, 28, 20));

        JLabel titleLabel = new JLabel("Library Management System", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel subtitleLabel = new JLabel("Library Administration Portal", SwingConstants.CENTER);
        subtitleLabel.setForeground(new Color(168, 189, 219));
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        header.add(titleLabel);
        header.add(subtitleLabel);
        return header;
    }

    /** The white form "card" with username / password fields and buttons. */
    private JPanel buildFormPanel() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(BACKGROUND);
        area.setBorder(BorderFactory.createEmptyBorder(30, 45, 15, 45));

        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(214, 220, 229)),
                BorderFactory.createEmptyBorder(26, 26, 26, 26)));

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 12, 14));
        fieldsPanel.setBackground(Color.WHITE);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField = new JTextField(15);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        fieldsPanel.add(usernameLabel);
        fieldsPanel.add(usernameField);
        fieldsPanel.add(passwordLabel);
        fieldsPanel.add(passwordField);
        card.add(fieldsPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonPanel.setBackground(Color.WHITE);
        loginButton = createPrimaryButton("Login");
        clearButton = createSecondaryButton("Clear");
        loginButton.addActionListener(e -> handleLogin());
        clearButton.addActionListener(e -> handleClear());
        buttonPanel.add(loginButton);
        buttonPanel.add(clearButton);
        card.add(buttonPanel, BorderLayout.CENTER);

        area.add(card, BorderLayout.NORTH);
        return area;
    }

    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(BACKGROUND);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 10, 14, 10));
        JLabel footerLabel = new JLabel("Java Swing + Core Java  |  OOP Semester Project");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(MUTED_TEXT);
        footer.add(footerLabel);
        return footer;
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(SECONDARY);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(10, 28, 10, 28));
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(PRIMARY_DARK);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 205)),
                BorderFactory.createEmptyBorder(9, 28, 9, 28)));
        return button;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Please enter both username and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (librarian.authenticate(username, password)) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Login successful!\nWelcome, " + librarian.getName() + ".",
                    "Welcome",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // The SAME LibraryManager is handed over, so all data stays alive
            // in the Dashboard (and even after a logout).
            new Dashboard(libraryManager, librarian, username);
            frame.dispose(); // close the login window (Dashboard is already open)
        } else {
            JOptionPane.showMessageDialog(
                    frame,
                    "Invalid username or password. Please try again.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
            passwordField.setText("");
            usernameField.requestFocusInWindow();
        }
    }

    private void handleClear() {
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocusInWindow();
    }
}
