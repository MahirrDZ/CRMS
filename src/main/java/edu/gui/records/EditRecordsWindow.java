package edu.gui.records;
import edu.model.CriminalRecord;
import edu.services.CriminalRecordService;
import javax.swing.*;
import java.util.Optional;

public class EditRecordsWindow {
    public JPanel panel1;
    private JTextField nameField;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JComboBox<String> genderComboBox;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;
    private JButton exitButton;
    private JButton clearFormButton;
    private JButton updateRecordButton;
    private JButton deleteRecordButton;
    private JTextField searchField;
    private JButton searchButton;
    private final CriminalRecordService criminalRecordService = new CriminalRecordService();
    private CriminalRecord foundRecord;

    public EditRecordsWindow() {
        String[] genderOptions = {"Male", "Female", "Other", "Unknown"};
        genderComboBox.setModel(new DefaultComboBoxModel<>(genderOptions));

        exitButton.addActionListener(e -> {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(panel1);
            frame.dispose();
        });

        clearFormButton.addActionListener(e -> {
            nameField.setText("");
            crimeField.setText("");
            sentenceField.setText("");
            genderComboBox.setSelectedIndex(0);
            nationalityField.setText("");
            bailStatusField.setText("");
            jailTermField.setText("");
            searchField.setText("");
            foundRecord = null;
        });

        searchButton.addActionListener(e -> {
            String searchQuery = searchField.getText().trim();
            if (searchQuery.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Please enter a search query.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }


            Optional<CriminalRecord> record = criminalRecordService.findRecordByAppId(searchQuery);


            if (record.isPresent()) {
                foundRecord = record.get();

               nameField.setText(foundRecord.getName());
               crimeField.setText(foundRecord.getCrime());
               sentenceField.setText(String.valueOf(foundRecord.getSentenceYears()));
               genderComboBox.setSelectedItem(foundRecord.getGender());
               nationalityField.setText(foundRecord.getNationality());
               bailStatusField.setText(foundRecord.getBailStatus());
               jailTermField.setText(foundRecord.getJailTerm());
            } else {
                clearFormButton.doClick();
                JOptionPane.showMessageDialog(panel1, "Record not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        });

        updateRecordButton.addActionListener(e -> {

            if (foundRecord == null) {
                JOptionPane.showMessageDialog(panel1, "Please search for a record first.");
                return;
            }

            int sentence;

            try {
                sentence = Integer.parseInt(sentenceField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel1, "Please enter a valid sentence.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (nameField.getText().trim().isEmpty() ||
                    crimeField.getText().trim().isEmpty() ||
                    sentence <= 0 ||
                    nationalityField.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(panel1, "Please fill in all required fields.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean updated = criminalRecordService.updateRecord(
                    foundRecord.getId(),
                    nameField.getText().trim(),
                    crimeField.getText().trim(),
                    sentence,
                    genderComboBox.getSelectedItem().toString(),
                    nationalityField.getText().trim(),
                    bailStatusField.getText().trim(),
                    jailTermField.getText().trim()
            );

            if (updated) {
                JOptionPane.showMessageDialog(panel1, "Record updated successfully.");
            } else {
                JOptionPane.showMessageDialog(panel1, "Failed to update record.");
            }
        });


        deleteRecordButton.addActionListener(e -> {
            if (foundRecord == null) {
                JOptionPane.showMessageDialog(panel1, "Please search for a record first.");
                return;
            }

            int result = JOptionPane.showConfirmDialog(panel1, "Are you sure you want to delete this record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                if (criminalRecordService.deleteRecord(foundRecord.getId())) {
                    JOptionPane.showMessageDialog(panel1, "Record deleted successfully.");
                    clearFormButton.doClick();
                } else {
                    JOptionPane.showMessageDialog(panel1, "Failed to delete record.");
                }
            }
        });
    }

}
