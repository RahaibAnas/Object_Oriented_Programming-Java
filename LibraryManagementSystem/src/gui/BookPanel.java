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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import manager.LibraryManager;
import model.Book;

/**
 * The Book Management screen of the Library Management System.
 *
 * Extends JPanel so it can be displayed as a card inside the Dashboard's
 * CardLayout. All add / update / delete / search operations are performed
 * through the shared LibraryManager - this panel never touches the
 * backend ArrayLists itself.
 */
public class BookPanel extends JPanel implements ActionListener {

    // Colour palette (identical to the Dashboard for a consistent look)
    private static final Color PRIMARY_DARK = new Color(20, 33, 61);
    private static final Color SECONDARY = new Color(41, 84, 144);
    private static final Color BACKGROUND = new Color(240, 242, 245);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color ERROR = new Color(178, 34, 52);
    private static final Color MUTED_TEXT = new Color(95, 102, 112);
    private static final Color BORDER_COLOR = new Color(218, 224, 232);

    private static final String[] BOOK_COLUMNS = { "Book ID", "Title", "Author", "ISBN", "Total Copies",
            "Available Copies" };

    private LibraryManager libraryManager;

    // Form components
    private JTextField bookIdField;
    private JTextField titleField;
    private JTextField authorField;
    private JTextField isbnField;
    private JTextField totalCopiesField;

    // Action buttons
    private JButton addBookButton;
    private JButton updateBookButton;
    private JButton deleteBookButton;
    private JButton clearFormButton;

    // Search components
    private JComboBox<String> searchByComboBox;
    private JTextField searchField;
    private JButton searchButton;
    private JButton refreshTableButton;

    // Table components
    private JTable bookTable;
    private NonEditableTableModel bookTableModel;

    /**
     * The book loaded from the selected table row (null while adding a new book).
     */
    private Book selectedBook;

    public BookPanel(LibraryManager libraryManager) {
        if (libraryManager == null) {
            throw new IllegalArgumentException("BookPanel needs a LibraryManager.");
        }
        this.libraryManager = libraryManager;

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setOpaque(false);
        contentPanel.add(buildFormCard(), BorderLayout.NORTH);
        contentPanel.add(buildTableCard(), BorderLayout.CENTER);

        add(buildTitlePanel(), BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        refreshTable(); // show current backend data (zeros / empty on first run)
    }

    // ===================== BUILDING THE UI =====================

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

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        addBookButton = createFilledButton("Add Book", SECONDARY);
        updateBookButton = createOutlineButton("Update Book");
        deleteBookButton = createFilledButton("Delete Book", ERROR);
        clearFormButton = createOutlineButton("Clear Form");
        buttonPanel.add(addBookButton);
        buttonPanel.add(updateBookButton);
        buttonPanel.add(deleteBookButton);
        buttonPanel.add(clearFormButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);

        searchByComboBox = new JComboBox<String>();
        searchByComboBox.addItem("By Book ID");
        searchByComboBox.addItem("By Title");
        searchByComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        searchButton = createFilledButton("Search", SECONDARY);
        refreshTableButton = createOutlineButton("Refresh Table");

        searchPanel.add(searchByComboBox);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshTableButton);
        card.add(searchPanel, BorderLayout.NORTH);

        bookTableModel = new NonEditableTableModel(BOOK_COLUMNS, 0);
        bookTable = new JTable(bookTableModel);
        bookTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bookTable.setRowHeight(26);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.getTableHeader().setReorderingAllowed(false);
        bookTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        bookTable.setFillsViewportHeight(true);
        setupColumnWidths();

        // Selecting a row loads the book into the form automatically.
        // This is a standard Swing selection listener (buttons still use
        // ActionListener) written as an anonymous inner class - no lambdas.
        bookTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    loadSelectedBookIntoForm();
                }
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

    /** A small panel with a muted label above an input field. */
    private JPanel createFieldPanel(String labelText, JTextField textField) {
        JPanel fieldPanel = new JPanel(new BorderLayout(0, 4));
        fieldPanel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(MUTED_TEXT);

        textField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        fieldPanel.add(label, BorderLayout.NORTH);
        fieldPanel.add(textField, BorderLayout.CENTER);
        return fieldPanel;
    }

    private JLabel createHintLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        label.setForeground(MUTED_TEXT);
        return label;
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
        button.addActionListener(this);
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
        button.addActionListener(this);
        return button;
    }

    // ===================== EVENT HANDLING =====================

    @Override
    public void actionPerformed(ActionEvent event) {
        Object source = event.getSource();
        if (source == addBookButton) {
            handleAddBook();
        } else if (source == updateBookButton) {
            handleUpdateBook();
        } else if (source == deleteBookButton) {
            handleDeleteBook();
        } else if (source == clearFormButton) {
            clearForm();
        } else if (source == searchButton) {
            handleSearchBooks();
        } else if (source == refreshTableButton) {
            refreshTable();
        }
    }

    private void handleAddBook() {
        String bookId = bookIdField.getText().trim();
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String totalCopiesText = totalCopiesField.getText().trim();

        if (bookId.isEmpty() || title.isEmpty() || author.isEmpty()
                || isbn.isEmpty() || totalCopiesText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields to add a book.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int totalCopies;
        try {
            totalCopies = Integer.parseInt(totalCopiesText);
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this,
                    "Total Copies must be a whole number (for example 5).",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // The Book constructor and addBook enforce the business rules
            // (positive copies, unique ID) and throw with clear messages.
            Book newBook = new Book(bookId, title, author, isbn, totalCopies);
            libraryManager.addBook(newBook);

            JOptionPane.showMessageDialog(this,
                    "Book '" + title + "' (" + bookId + ") was added successfully.",
                    "Book Added",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this,
                    exception.getMessage(),
                    "Cannot Add Book",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateBook() {
        if (selectedBook == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book from the table first.",
                    "No Book Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String totalCopiesText = totalCopiesField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() || totalCopiesText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields to update a book.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int totalCopies;
        try {
            totalCopies = Integer.parseInt(totalCopiesText);
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this,
                    "Total Copies must be a whole number (for example 5).",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // updateBook copies the new details onto the EXISTING Book object
            // (the ID stays the same) and keeps the inventory consistent.
            Book updatedBook = new Book(selectedBook.getItemId(), title, author, isbn, totalCopies);
            libraryManager.updateBook(selectedBook.getItemId(), updatedBook);

            JOptionPane.showMessageDialog(this,
                    "Book " + selectedBook.getItemId() + " was updated successfully.",
                    "Book Updated",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (IllegalArgumentException exception) {
            // Covers: unknown book, invalid values, total copies below issued copies
            JOptionPane.showMessageDialog(this,
                    exception.getMessage(),
                    "Cannot Update Book",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteBook() {
        if (selectedBook == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book from the table first.",
                    "No Book Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + selectedBook.getTitle()
                        + "' (" + selectedBook.getItemId() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            libraryManager.deleteBook(selectedBook.getItemId());
            JOptionPane.showMessageDialog(this,
                    "Book '" + selectedBook.getTitle() + "' was deleted successfully.",
                    "Book Deleted",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (IllegalStateException exception) {
            // Business rule: a book with active loans cannot be deleted.
            JOptionPane.showMessageDialog(this,
                    exception.getMessage(),
                    "Cannot Delete Book",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this,
                    exception.getMessage(),
                    "Cannot Delete Book",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSearchBooks() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a book ID or title to search for.",
                    "Empty Search",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Temporary local list used only to fill the table - it is never
        // stored, so no duplicate of the backend collection exists.
        ArrayList<Book> results = new ArrayList<Book>();
        String searchBy = (String) searchByComboBox.getSelectedItem();
        if ("By Book ID".equals(searchBy)) {
            Book book = libraryManager.searchBookById(keyword);
            if (book != null) {
                results.add(book);
            }
        } else {
            results = libraryManager.searchBooksByTitle(keyword);
        }

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No books found matching '" + keyword + "'.",
                    "No Results",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable(); // bring the full list back so the table is never blank
        } else {
            populateBookTable(results);
            clearForm();
        }
    }

    // ===================== TABLE AND FORM HELPERS =====================

    /** Loads the book from the selected table row into the form. */
    private void loadSelectedBookIntoForm() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            return; // no row selected (e.g. right after a table refresh)
        }

        String bookId = (String) bookTable.getValueAt(selectedRow, 0);
        Book book = libraryManager.searchBookById(bookId);
        if (book == null) {
            return; // safety check: the row no longer matches backend data
        }

        selectedBook = book;
        bookIdField.setText(book.getItemId());
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        isbnField.setText(book.getIsbn());
        totalCopiesField.setText(String.valueOf(book.getTotalCopies()));
        bookIdField.setEditable(false); // IDs identify records and cannot change
    }

    /** Fills the table. setRowCount(0) clears old rows, preventing duplicates. */
    private void populateBookTable(ArrayList<Book> bookList) {
        bookTableModel.setRowCount(0);
        for (int i = 0; i < bookList.size(); i++) {
            Book book = bookList.get(i);
            Object[] row = new Object[6];
            row[0] = book.getItemId();
            row[1] = book.getTitle();
            row[2] = book.getAuthor();
            row[3] = book.getIsbn();
            row[4] = String.valueOf(book.getTotalCopies());
            row[5] = String.valueOf(book.getAvailableCopies());
            bookTableModel.addRow(row);
        }
    }

    /**
     * Reloads all books from the backend and resets the form. Public so the
     * Dashboard can refresh this panel whenever the module is opened.
     */
    public void refreshTable() {
        populateBookTable(libraryManager.getAllBooks());
        clearForm();
    }

    /** Resets the form back to "add mode". */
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

    /**
     * Table model whose cells can never be edited by the user.
     * All changes must go through the form buttons and the backend.
     */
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