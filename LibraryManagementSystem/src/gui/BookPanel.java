package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import manager.LibraryManager;
import model.Book;

public class BookPanel {
    private static final Color PRIMARY_DARK = new Color(20, 33, 61);
    private static final Color SECONDARY = new Color(41, 84, 144);
    private static final Color BACKGROUND = new Color(240, 242, 245);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color ERROR = new Color(178, 34, 52);
    private static final Color MUTED_TEXT = new Color(95, 102, 112);
    private static final Color BORDER_COLOR = new Color(218, 224, 232);
    private static final String[] BOOK_COLUMNS = {
            "Book ID", "Title", "Author", "ISBN", "Total Copies", "Available Copies"
    };

    private final JPanel rootPanel;
    private final LibraryManager libraryManager;

    private JTextField bookIdField;
    private JTextField titleField;
    private JTextField authorField;
    private JTextField isbnField;
    private JTextField totalCopiesField;

    private JButton addBookButton;
    private JButton updateBookButton;
    private JButton deleteBookButton;
    private JButton clearFormButton;

    private JComboBox<String> searchByComboBox;
    private JTextField searchField;
    private JButton searchButton;
    private JButton refreshTableButton;

    private JTable bookTable;
    private DefaultTableModel bookTableModel;
    private Book selectedBook;

    public BookPanel(LibraryManager libraryManager) {
        if (libraryManager == null) {
            throw new IllegalArgumentException("BookPanel needs a LibraryManager.");
        }
        this.libraryManager = libraryManager;

        this.rootPanel = new JPanel(new BorderLayout(15, 15));
        this.rootPanel.setBackground(BACKGROUND);
        this.rootPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setOpaque(false);
        contentPanel.add(buildFormCard(), BorderLayout.NORTH);
        contentPanel.add(buildTableCard(), BorderLayout.CENTER);

        this.rootPanel.add(buildTitlePanel(), BorderLayout.NORTH);
        this.rootPanel.add(contentPanel, BorderLayout.CENTER);

        refreshTable();
    }

    public JPanel getPanel() {
        return rootPanel;
    }

    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 2));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("Book Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel("Add, update, delete and search library books");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(MUTED_TEXT);

        panel.add(titleLabel);
        panel.add(subtitleLabel);
        return panel;
    }

    private JPanel buildFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JPanel fieldsGrid = new JPanel(new GridLayout(2, 3, 14, 12));
        fieldsGrid.setOpaque(false);

        bookIdField = new JTextField();
        titleField = new JTextField();
        authorField = new JTextField();
        isbnField = new JTextField();
        totalCopiesField = new JTextField();

        fieldsGrid.add(createFieldPanel("Book ID", bookIdField));
        fieldsGrid.add(createFieldPanel("Title", titleField));
        fieldsGrid.add(createFieldPanel("Author", authorField));
        fieldsGrid.add(createFieldPanel("ISBN", isbnField));
        fieldsGrid.add(createFieldPanel("Total Copies", totalCopiesField));
        fieldsGrid.add(createHintLabel("Select a table row to load a book."));
        card.add(fieldsGrid, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonsPanel.setOpaque(false);

        addBookButton = createFilledButton("Add Book", SECONDARY);
        updateBookButton = createOutlineButton("Update Book");
        deleteBookButton = createFilledButton("Delete Book", ERROR);
        clearFormButton = createOutlineButton("Clear Form");

        addBookButton.addActionListener(e -> handleAddBook());
        updateBookButton.addActionListener(e -> handleUpdateBook());
        deleteBookButton.addActionListener(e -> handleDeleteBook());
        clearFormButton.addActionListener(e -> clearForm());

        buttonsPanel.add(addBookButton);
        buttonsPanel.add(updateBookButton);
        buttonsPanel.add(deleteBookButton);
        buttonsPanel.add(clearFormButton);
        card.add(buttonsPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);

        searchByComboBox = new JComboBox<>();
        searchByComboBox.addItem("By Book ID");
        searchByComboBox.addItem("By Title");
        searchByComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        searchButton = createFilledButton("Search", SECONDARY);
        refreshTableButton = createOutlineButton("Refresh Table");

        searchButton.addActionListener(e -> handleSearchBooks());
        refreshTableButton.addActionListener(e -> refreshTable());

        searchBar.add(searchByComboBox);
        searchBar.add(searchField);
        searchBar.add(searchButton);
        searchBar.add(refreshTableButton);
        card.add(searchBar, BorderLayout.NORTH);

        bookTableModel = new DefaultTableModel(BOOK_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookTable = new JTable(bookTableModel);
        bookTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bookTable.setRowHeight(26);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.getTableHeader().setReorderingAllowed(false);
        bookTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        bookTable.setFillsViewportHeight(true);
        setupColumnWidths();

        bookTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedBookIntoForm();
            }
        });

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private void setupColumnWidths() {
        bookTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        bookTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        bookTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        bookTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        bookTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        bookTable.getColumnModel().getColumn(5).setPreferredWidth(110);
    }

    private JPanel createFieldPanel(String labelText, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(MUTED_TEXT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JLabel createHintLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        label.setForeground(MUTED_TEXT);
        return label;
    }

    private JButton createFilledButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setBackground(background);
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
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        return button;
    }

    private void handleAddBook() {
        String bookId = bookIdField.getText().trim();
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String copiesText = totalCopiesField.getText().trim();

        if (bookId.isEmpty() || title.isEmpty() || author.isEmpty() || isbn.isEmpty() || copiesText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please fill in all fields to add a book.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int totalCopies;
        try {
            totalCopies = Integer.parseInt(copiesText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Total Copies must be a whole number (for example 5).",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Book book = new Book(bookId, title, author, isbn, totalCopies);
            libraryManager.addBook(book);
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Book '" + title + "' (" + bookId + ") was added successfully.",
                    "Book Added",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    ex.getMessage(),
                    "Cannot Add Book",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateBook() {
        if (selectedBook == null) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please select a book from the table first.",
                    "No Book Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String copiesText = totalCopiesField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() || copiesText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please fill in all fields to update a book.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int totalCopies;
        try {
            totalCopies = Integer.parseInt(copiesText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Total Copies must be a whole number (for example 5).",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Book updated = new Book(selectedBook.getItemId(), title, author, isbn, totalCopies);
            libraryManager.updateBook(selectedBook.getItemId(), updated);
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Book " + selectedBook.getItemId() + " was updated successfully.",
                    "Book Updated",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    ex.getMessage(),
                    "Cannot Update Book",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteBook() {
        if (selectedBook == null) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please select a book from the table first.",
                    "No Book Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                rootPanel,
                "Are you sure you want to delete '" + selectedBook.getTitle() + "' (" + selectedBook.getItemId() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                libraryManager.deleteBook(selectedBook.getItemId());
                JOptionPane.showMessageDialog(
                        rootPanel,
                        "Book '" + selectedBook.getTitle() + "' was deleted successfully.",
                        "Book Deleted",
                        JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (IllegalStateException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        rootPanel,
                        ex.getMessage(),
                        "Cannot Delete Book",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleSearchBooks() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Please enter a book ID or title to search for.",
                    "Empty Search",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Book> results = new ArrayList<>();
        String searchBy = (String) searchByComboBox.getSelectedItem();
        if ("By Book ID".equals(searchBy)) {
            Book found = libraryManager.searchBookById(query);
            if (found != null) {
                results.add(found);
            }
        } else {
            results = libraryManager.searchBooksByTitle(query);
        }

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "No books found matching '" + query + "'.",
                    "No Results",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } else {
            populateBookTable(results);
            clearForm();
        }
    }

    private void loadSelectedBookIntoForm() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow >= 0) {
            String bookId = (String) bookTable.getValueAt(selectedRow, 0);
            Book book = libraryManager.searchBookById(bookId);
            if (book != null) {
                selectedBook = book;
                bookIdField.setText(book.getItemId());
                titleField.setText(book.getTitle());
                authorField.setText(book.getAuthor());
                isbnField.setText(book.getIsbn());
                totalCopiesField.setText(String.valueOf(book.getTotalCopies()));
                bookIdField.setEditable(false);
            }
        }
    }

    private void populateBookTable(ArrayList<Book> books) {
        bookTableModel.setRowCount(0);
        for (Book book : books) {
            Object[] row = {
                    book.getItemId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    String.valueOf(book.getTotalCopies()),
                    String.valueOf(book.getAvailableCopies())
            };
            bookTableModel.addRow(row);
        }
    }

    public void refreshTable() {
        populateBookTable(libraryManager.getAllBooks());
        clearForm();
    }

    private void clearForm() {
        selectedBook = null;
        bookIdField.setText("");
        titleField.setText("");
        authorField.setText("");
        isbnField.setText("");
        totalCopiesField.setText("");
        bookIdField.setEditable(true);
        bookTable.clearSelection();
    }
}
