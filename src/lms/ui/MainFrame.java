package lms.ui;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.service.LibraryController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    private final LibraryController controller;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "Title", "Type", "Detail", "Status"}, 0);
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> typeCombo =
            new JComboBox<>(new String[] {"Book", "DVD", "Magazine"});
    private final JTextField idField = new JTextField(12);
    private final JTextField titleField = new JTextField(12);
    private final JTextField detailField = new JTextField(12);
    private final JButton addButton = new JButton("Add Item");

    private final JComboBox<String> memberBox = new JComboBox<>();
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");
    private final JLabel statusLabel = new JLabel(" Ready");

    public MainFrame(LibraryController libraryController) {
        super("Library Management System");
        this.controller = libraryController;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null);

        fillMemberBox();

        add(buildHeading(), BorderLayout.NORTH);
        add(buildFormArea(), BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);

        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());

        refreshTable();
    }

    private void fillMemberBox() {
        for (Member m : controller.getMembers()) {
            memberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
    }

    private JLabel buildHeading() {
        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
        heading.setBorder(new EmptyBorder(8, 0, 8, 0));
        return heading;
    }

    private JPanel buildFormArea() {
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 8));
        form.setBorder(BorderFactory.createTitledBorder("New item"));

        form.add(new JLabel("Type:"));
        form.add(typeCombo);
        form.add(new JLabel("ID:"));
        form.add(idField);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Detail:"));
        form.add(detailField);
        form.add(new JLabel());
        form.add(addButton);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(new EmptyBorder(0, 8, 8, 8));
        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel buildBottomBar() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(new JLabel("Member:"));
        actions.add(memberBox);
        actions.add(borrowButton);
        actions.add(returnButton);

        JPanel bar = new JPanel(new BorderLayout());
        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(actions, BorderLayout.EAST);
        return bar;
    }


    private void onAdd() {
        String title = titleField.getText().trim();   // save before the field is cleared
        try {
            controller.addItem((String) typeCombo.getSelectedItem(),
                    idField.getText().trim(),
                    title,
                    detailField.getText().trim());
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            refreshTable();
            statusLabel.setText(" Added " + title);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot add",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onBorrow() {
        String itemId = selectedItemId();
        if (itemId == null) return;

        String selectedMember = (String) memberBox.getSelectedItem();
        if (selectedMember == null) {
            JOptionPane.showMessageDialog(this, "There are no members.", "No member",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String memberId = selectedMember.split(" - ")[0];

        try {
            controller.borrow(itemId, memberId);
            statusLabel.setText(" " + itemId + " borrowed by " + memberId);
        } catch (ItemNotAvailableException | MemberNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot borrow",
                    JOptionPane.WARNING_MESSAGE);
            statusLabel.setText(" Cannot borrow: " + ex.getMessage());
        }
        refreshTable();
    }

    private void onReturn() {
        String itemId = selectedItemId();
        if (itemId == null) return;

        try {
            controller.giveBack(itemId);
            statusLabel.setText(" " + itemId + " returned");
        } catch (ItemNotAvailableException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot return",
                    JOptionPane.WARNING_MESSAGE);
            statusLabel.setText(" Cannot return: " + ex.getMessage());
        }
        refreshTable();
    }


    private String selectedItemId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item first.", "No selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : controller.getItems()) {
            String status = (item.getBorrower() == null)
                    ? "Available"
                    : "On loan: " + item.getBorrower().getName();
            tableModel.addRow(new Object[] {
                    item.getId(), item.getTitle(), item.getType(), item.getDetail(), status
            });
        }
    }
}