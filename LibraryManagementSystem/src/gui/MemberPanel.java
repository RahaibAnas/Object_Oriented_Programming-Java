package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import model.Member;

/**
 * The Member Management screen of the Library Management System.
 *
 * Extends JPanel so it can be displayed as a card inside the Dashboard's
 * CardLayout. All operations go through the shared LibraryManager.
 *
 * Membership date is set automatically (today) by the Member constructor,
 * so the user is never asked to enter it.
 */
public class MemberPanel extends JPanel implements ActionListener {

    // Colour palette (identical to the Dashboard for a consistent look)
    private static final Color PRIMARY_DARK = new Color(20, 33, 61);
    private static final Color SECONDARY = new Color(41, 84, 144);
    private static final Color BACKGROUND = new Color(240, 242, 245);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color ERROR = new Color(178, 34, 52);
    private static final Color MUTED_TEXT = new Color(95, 102, 112);
    private static final Color BORDER_COLOR = new Color(218, 224, 232);

    private static final String[] MEMBER_COLUMNS = { "Member ID", "Name", "Contact", "Membership Date", "Status" };

    private LibraryManager libraryManager;

    // Form components
    private JTextField memberIdField;
    private JTextField memberNameField;
    private JTextField contactField;
    private JCheckBox activeCheckBox;

    // Action buttons
    private JButton addMemberButton;
    private JButton updateMemberButton;
    private JButton deleteMemberButton;
    private JButton clearFormButton;

    // Search components
    private JComboBox<String> searchByComboBox;
    private JTextField searchField;
    private JButton searchButton;
    private JButton refreshTableButton;

    // Table components
    private JTable memberTable;
    private NonEditableTableModel memberTableModel;

    /** The member loaded from the selected table row (null while adding). */
    private Member selectedMember;

    public MemberPanel(LibraryManager libraryManager) {
        if (libraryManager == null) {
            throw new IllegalArgumentException("MemberPanel needs a LibraryManager.");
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

        refreshTable();
    }

    // ===================== BUILDING THE UI =====================

    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 2));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("Member Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel("Register, update, delete and search library members");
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

        memberIdField = new JTextField();
        memberNameField = new JTextField();
        contactField = new JTextField();

        // Checkbox cell: label above, "Active member" checkbox below.
        activeCheckBox = new JCheckBox("Active member");
        activeCheckBox.setOpaque(false);
        activeCheckBox.setSelected(true); // new members start active (model rule)
        activeCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        activeCheckBox.setForeground(PRIMARY_DARK);

        JPanel statusPanel = new JPanel(new BorderLayout(0, 4));
        statusPanel.setOpaque(false);
        JLabel statusLabel = new JLabel("Membership Status");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(MUTED_TEXT);
        statusPanel.add(statusLabel, BorderLayout.NORTH);
        statusPanel.add(activeCheckBox, BorderLayout.CENTER);

        fieldsGrid.add(createFieldPanel("Member ID", memberIdField));
        fieldsGrid.add(createFieldPanel("Member Name", memberNameField));
        fieldsGrid.add(createFieldPanel("Contact Number", contactField));
        fieldsGrid.add(statusPanel);
        fieldsGrid.add(createHintLabel("Membership date is set automatically."));
        fieldsGrid.add(createHintLabel("Select a table row to load a member."));

        card.add(fieldsGrid, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        addMemberButton = createFilledButton("Add Member", SECONDARY);
        updateMemberButton = createOutlineButton("Update Member");
        deleteMemberButton = createFilledButton("Delete Member", ERROR);
        clearFormButton = createOutlineButton("Clear Form");
        buttonPanel.add(addMemberButton);
        buttonPanel.add(updateMemberButton);
        buttonPanel.add(deleteMemberButton);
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
        searchByComboBox.addItem("By Member ID");
        searchByComboBox.addItem("By Name");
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

        memberTableModel = new NonEditableTableModel(MEMBER_COLUMNS, 0);
        memberTable = new JTable(memberTableModel);
        memberTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        memberTable.setRowHeight(26);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberTable.getTableHeader().setReorderingAllowed(false);
        memberTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        memberTable.setFillsViewportHeight(true);
        setupColumnWidths();

        // Selecting a row loads the member into the form automatically
        // (standard Swing selection listener, anonymous class - no lambdas).
        memberTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    loadSelectedMemberIntoForm();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(memberTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private void setupColumnWidths() {
        memberTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        memberTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        memberTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        memberTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        memberTable.getColumnModel().getColumn(4).setPreferredWidth(90);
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
        if (source == addMemberButton) {
            handleAddMember();
        } else if (source == updateMemberButton) {
            handleUpdateMember();
        } else if (source == deleteMemberButton) {
            handleDeleteMember();
        } else if (source == clearFormButton) {
            clearForm();
        } else if (source == searchButton) {
            handleSearchMembers();
        } else if (source == refreshTableButton) {
            refreshTable();
        }
    }

    private void handleAddMember() {
        String memberId = memberIdField.getText().trim();
        String memberName = memberNameField.getText().trim();
        String contact = contactField.getText().trim();

        if (memberId.isEmpty() || memberName.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields to add a member.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // The Member constructor automatically sets the membership date
            // to today and starts the member as active. If the librarian
            // unchecked the box, we deactivate this brand-new local object
            // BEFORE it is stored (this does not touch any backend list).
            Member newMember = new Member(memberId, memberName, contact, LocalDate.now());
            if (!activeCheckBox.isSelected()) {
                newMember.deactivate();
            }
            libraryManager.addMember(newMember);

            JOptionPane.showMessageDialog(this,
                    "Member '" + memberName + "' (" + memberId + ") was added successfully.",
                    "Member Added",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (IllegalArgumentException exception) {
            // Covers: empty/invalid values (constructor) and duplicate ID (addMember)
            JOptionPane.showMessageDialog(this,
                    exception.getMessage(),
                    "Cannot Add Member",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateMember() {
        if (selectedMember == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a member from the table first.",
                    "No Member Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String memberName = memberNameField.getText().trim();
        String contact = contactField.getText().trim();

        if (memberName.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields to update a member.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // The updated member keeps the SAME ID and the SAME original
            // membership date; only name, contact and status can change.
            Member updatedMember = new Member(selectedMember.getId(), memberName, contact,
                    selectedMember.getMembershipDate());
            if (activeCheckBox.isSelected()) {
                updatedMember.activate();
            } else {
                updatedMember.deactivate();
            }
            libraryManager.updateMember(selectedMember.getId(), updatedMember);

            JOptionPane.showMessageDialog(this,
                    "Member " + selectedMember.getId() + " was updated successfully.",
                    "Member Updated",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this,
                    exception.getMessage(),
                    "Cannot Update Member",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteMember() {
        if (selectedMember == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a member from the table first.",
                    "No Member Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + selectedMember.getName()
                        + "' (" + selectedMember.getId() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            libraryManager.deleteMember(selectedMember.getId());
            JOptionPane.showMessageDialog(this,
                    "Member '" + selectedMember.getName() + "' was deleted successfully.",
                    "Member Deleted",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } catch (IllegalStateException exception) {
            // Business rule: a member with active loans cannot be deleted.
            JOptionPane.showMessageDialog(this,
                    exception.getMessage(),
                    "Cannot Delete Member",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this,
                    exception.getMessage(),
                    "Cannot Delete Member",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSearchMembers() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a member ID or name to search for.",
                    "Empty Search",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Temporary local list used only to fill the table - it is never
        // stored, so no duplicate of the backend collection exists.
        ArrayList<Member> results = new ArrayList<Member>();
        String searchBy = (String) searchByComboBox.getSelectedItem();
        if ("By Member ID".equals(searchBy)) {
            Member member = libraryManager.searchMemberById(keyword);
            if (member != null) {
                results.add(member);
            }
        } else {
            results = libraryManager.searchMembersByName(keyword);
        }

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No members found matching '" + keyword + "'.",
                    "No Results",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshTable(); // bring the full list back so the table is never blank
        } else {
            populateMemberTable(results);
            clearForm();
        }
    }

    // ===================== TABLE AND FORM HELPERS =====================

    /** Loads the member from the selected table row into the form. */
    private void loadSelectedMemberIntoForm() {
        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow < 0) {
            return; // no row selected (e.g. right after a table refresh)
        }

        String memberId = (String) memberTable.getValueAt(selectedRow, 0);
        Member member = libraryManager.searchMemberById(memberId);
        if (member == null) {
            return; // safety check: the row no longer matches backend data
        }

        selectedMember = member;
        memberIdField.setText(member.getId());
        memberNameField.setText(member.getName());
        contactField.setText(member.getContact());
        activeCheckBox.setSelected(member.isActive());
        memberIdField.setEditable(false); // IDs identify records and cannot change
    }

    /** Fills the table. setRowCount(0) clears old rows, preventing duplicates. */
    private void populateMemberTable(ArrayList<Member> memberList) {
        memberTableModel.setRowCount(0);
        for (int i = 0; i < memberList.size(); i++) {
            Member member = memberList.get(i);
            Object[] row = new Object[5];
            row[0] = member.getId();
            row[1] = member.getName();
            row[2] = member.getContact();
            row[3] = member.getMembershipDate().toString();
            row[4] = member.isActive() ? "Active" : "Inactive";
            memberTableModel.addRow(row);
        }
    }

    /**
     * Reloads all members from the backend and resets the form. Public so
     * the Dashboard can refresh this panel whenever the module is opened.
     */
    public void refreshTable() {
        populateMemberTable(libraryManager.getAllMembers());
        clearForm();
    }

    /** Resets the form back to "add mode". */
    private void clearForm() {
        selectedMember = null;
        memberIdField.setText("");
        memberNameField.setText("");
        contactField.setText("");
        activeCheckBox.setSelected(true);
        memberIdField.setEditable(true);
        memberTable.clearSelection();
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