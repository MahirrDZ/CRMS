package edu.gui.crimes;

import edu.model.Crime;
import edu.model.CrimeType;
import edu.services.CrimeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.util.List;
import java.util.Objects;

public class CrimeWindow extends JFrame {
    private JPanel mainPanel;
    private JTextField crimeIdField, titleField, locationField, dateField, xCoordField, yCoordField;
    private JComboBox<CrimeType> typeComboBox;
    private JComboBox<String> statusComboBox;
    private JButton addButton, updateButton, deleteButton, clearButton, exitButton;
    private JTable crimeTable;

    private final CrimeService crimeService = new CrimeService();
    private final String userRole;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Crime ID", "Title", "Type", "Location", "Date", "Status", "X-Coord", "Y-Coord"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            if (column >= 6) return Integer.class;
            return column == 2 ? CrimeType.class : String.class;
        }
    };

    public CrimeWindow(String userRole) {
        this.userRole = userRole;
        setTitle("Crime Records");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(mainPanel);
        setMinimumSize(new Dimension(870, 480));
        setSize(1040, 620);
        setLocationRelativeTo(null);

        typeComboBox.setModel(new DefaultComboBoxModel<>(CrimeType.values()));
        statusComboBox.setModel(new DefaultComboBoxModel<>(new String[]{
                "Reported", "Under Investigation", "Solved", "Unsolved", "Closed"}));
        crimeTable.setModel(model);
        crimeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        crimeTable.setAutoCreateRowSorter(true);
        crimeTable.setRowHeight(26);
        crimeTable.getColumnModel().getColumn(5).setPreferredWidth(160);
        crimeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });
        addButton.addActionListener(e -> saveCrime(false));
        updateButton.addActionListener(e -> saveCrime(true));
        deleteButton.addActionListener(e -> deleteCrime());
        clearButton.addActionListener(e -> clearFields());
        exitButton.addActionListener(e -> dispose());
        applyRolePermissions();
        loadCrimes();
    }

    private void applyRolePermissions() {
        boolean allowed = "Admin".equalsIgnoreCase(userRole)
                || "Detective".equalsIgnoreCase(userRole)
                || "Policeman".equalsIgnoreCase(userRole);
        addButton.setEnabled(allowed);
        updateButton.setEnabled(allowed);
        deleteButton.setEnabled(allowed);
        typeComboBox.setEnabled(allowed);
        statusComboBox.setEnabled(allowed);
        for (JTextField field : new JTextField[]{crimeIdField, titleField, locationField,
                dateField, xCoordField, yCoordField}) {
            field.setEditable(allowed);
        }
    }

    private void loadCrimes() {
        try {
            List<Crime> crimes = crimeService.getAllCrimes();
            clearFields();
            model.setRowCount(0);
            for (Crime c : crimes) {
                model.addRow(new Object[]{c.getCrimeId(), c.getTitle(), c.getType(), c.getLocation(),
                        c.getDate(), c.getStatus(), c.getXCoordinate(), c.getYCoordinate()});
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not load crimes. Check MongoDB.");
        }
    }

    private void fillForm() {
        int row = crimeTable.getSelectedRow();
        crimeIdField.setEditable(row < 0 && addButton.isEnabled());
        crimeIdField.setText(value(row, 0));
        titleField.setText(value(row, 1));
        typeComboBox.setSelectedItem(row < 0 ? typeComboBox.getItemAt(0) : crimeTable.getValueAt(row, 2));
        locationField.setText(value(row, 3));
        dateField.setText(value(row, 4));
        statusComboBox.setSelectedItem(row < 0 ? statusComboBox.getItemAt(0) : crimeTable.getValueAt(row, 5));
        xCoordField.setText(value(row, 6));
        yCoordField.setText(value(row, 7));
    }

    private String value(int row, int column) {
        return row < 0 ? "" : Objects.toString(crimeTable.getValueAt(row, column), "");
    }

    private void clearFields() {
        crimeTable.clearSelection();
        crimeTable.getSelectionModel().setAnchorSelectionIndex(-1);
        crimeTable.getSelectionModel().setLeadSelectionIndex(-1);
        fillForm();
    }

    private Integer readCoordinate(JTextField field) {
        String text = field.getText().trim();
        return text.isEmpty() ? null : Integer.valueOf(text);
    }

    private void saveCrime(boolean update) {
        int row = crimeTable.getSelectedRow();
        if (update && row < 0) {
            JOptionPane.showMessageDialog(this, "Select a crime to update.");
            return;
        }
        if (!update && row >= 0) {
            JOptionPane.showMessageDialog(this, "Click Clear Fields before adding a new crime.");
            return;
        }
        String id = update ? value(row, 0) : crimeIdField.getText().trim();
        String title = titleField.getText().trim();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();
        CrimeType type = (CrimeType) typeComboBox.getSelectedItem();
        String status = (String) statusComboBox.getSelectedItem();
        if (id.isBlank() || title.isEmpty() || location.isEmpty() || date.isEmpty() || type == null || status == null) {
            JOptionPane.showMessageDialog(this, "Complete all fields except optional coordinates.");
            return;
        }
        try {
            Integer x = readCoordinate(xCoordField);
            Integer y = readCoordinate(yCoordField);
            if (update) {
                if (!crimeService.updateCrime(id, title, type, location, date, status, x, y)) {
                    JOptionPane.showMessageDialog(this, "Crime no longer exists.");
                }
            } else {
                if (crimeService.getCrimeByAppId(id).isPresent()) {
                    JOptionPane.showMessageDialog(this, "Crime ID already exists.");
                    return;
                }
                crimeService.addCrime(id, title, type, location, date, status, x, y);
            }
            loadCrimes();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter whole numbers for coordinates or leave them blank.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not save crime. Check MongoDB.");
        }
    }

    private void deleteCrime() {
        int row = crimeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a crime to delete.");
            return;
        }
        String id = value(row, 0);
        int answer = JOptionPane.showConfirmDialog(this, "Delete crime " + id + "?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            if (!crimeService.deleteCrimeByAppId(id)) {
                JOptionPane.showMessageDialog(this, "Crime no longer exists.");
            }
            loadCrimes();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not delete crime. Check MongoDB.");
        }
    }
}
