package edu.gui.records;

import javax.swing.*;

public class EditRecordsWindow {
    private JPanel panel1;
    private JTextField nameField;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JComboBox genderComboBox;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;
    private JButton exitButton;
    private JButton clearFormButton;
    private JButton updateRecordButton;
    private JButton deleteRecordButton;
    private JTextField searchField;
    private JButton searchButton;

    public EditRecordsWindow() {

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
        });

        searchButton.addActionListener(e -> {

        });

        updateRecordButton.addActionListener(e -> {

        });

        deleteRecordButton.addActionListener(e -> {
            // Implement delete functionality here
        });
    }

}
