package edu.gui.admin;

import edu.model.User;
import edu.services.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.util.List;

public class AssignRoleWindow extends JFrame {
    private JPanel mainPanel;
    private JTextField usernameField;
    private JComboBox<String> roleComboBox;
    private JCheckBox activeCheckBox;
    private JButton updateButton;
    private JTable userTable;

    private final UserService userService = new UserService();
    private final String loggedInUsername;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Username", "Role", "Active Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 2 ? Boolean.class : String.class;
        }
    };

    public AssignRoleWindow() {
        this("admin");
    }

    public AssignRoleWindow(String loggedInUsername) {
        this.loggedInUsername = loggedInUsername;
        setTitle("Assign Roles & Activate Users");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(mainPanel);
        setMinimumSize(new Dimension(600, 350));
        setSize(720, 490);
        setLocationRelativeTo(null);

        usernameField.setEditable(false);
        roleComboBox.setModel(new DefaultComboBoxModel<>(new String[]{
                "Admin", "Detective", "Policeman", "Public"}));
        userTable.setModel(model);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.setAutoCreateRowSorter(true);
        userTable.setRowHeight(26);
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });
        updateButton.addActionListener(e -> updateUser());
        loadUsers();
    }

    private void loadUsers() {
        try {
            List<User> users = userService.getAllUsers();
            userTable.clearSelection();
            userTable.getSelectionModel().setAnchorSelectionIndex(-1);
            userTable.getSelectionModel().setLeadSelectionIndex(-1);
            model.setRowCount(0);
            for (User user : users) {
                model.addRow(new Object[]{user.getUsername(), user.getRole(), user.isActive()});
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not load users. Check MongoDB.");
        }
        fillForm();
    }

    private void fillForm() {
        int row = userTable.getSelectedRow();
        usernameField.setText(row < 0 ? "" : (String) userTable.getValueAt(row, 0));
        roleComboBox.setSelectedItem(row < 0 ? null : userTable.getValueAt(row, 1));
        activeCheckBox.setSelected(row >= 0 && Boolean.TRUE.equals(userTable.getValueAt(row, 2)));
        boolean editable = row >= 0 && !loggedInUsername.equalsIgnoreCase(usernameField.getText());
        roleComboBox.setEnabled(editable);
        activeCheckBox.setEnabled(editable);
        updateButton.setEnabled(editable);
        updateButton.setToolTipText(row >= 0 && !editable ? "You cannot change your own account." : null);
    }

    private void updateUser() {
        if (!updateButton.isEnabled() || userTable.getSelectedRow() < 0) return;
        String role = (String) roleComboBox.getSelectedItem();
        if (role == null) {
            JOptionPane.showMessageDialog(this, "Select a role.");
            return;
        }
        try {
            if (!userService.updateUserRoleAndStatus(usernameField.getText(), role, activeCheckBox.isSelected())) {
                JOptionPane.showMessageDialog(this, "User no longer exists.");
            }
            loadUsers();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not update user. Check MongoDB.");
        }
    }
}
