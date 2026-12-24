package edu.gui.records;
import edu.model.CriminalRecord;
import edu.services.CriminalRecordService;
import javax.swing.*;

public class AddCriminalWindow {
    public JPanel panel1;
    private JTextField nameField;
    private JComboBox<String> genderComboBox;
    private JButton exitButton;
    private JButton clearButton;
    private JButton addRecordButton;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;
    private final CriminalRecordService criminalRecordService = new CriminalRecordService();
    public AddCriminalWindow() {

        String genderOptions[] = {"Male", "Female", "Other", "Unknown"};
        genderComboBox.setModel(new DefaultComboBoxModel<>(genderOptions));

        genderComboBox.setSelectedIndex(0);

        exitButton.addActionListener(e -> {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(panel1);
            frame.dispose();
        });

        clearButton.addActionListener(e -> {
            nameField.setText("");
            crimeField.setText("");
            sentenceField.setText("");
            genderComboBox.setSelectedIndex(0);
            nationalityField.setText("");
            bailStatusField.setText("");
            jailTermField.setText("");
        });

        addRecordButton.addActionListener(e -> {
           addCriminalRecord();
        });

    }

    public void addCriminalRecord(){
        String name = nameField.getText().trim();
        String gender = genderComboBox.getSelectedItem().toString();
        String crime = crimeField.getText().trim();
        int sentence=0;
        String nationality = nationalityField.getText().trim();
        String bailStatus = bailStatusField.getText().trim();
        String jailTerm = jailTermField.getText().trim();

        try {
            sentence = Integer.parseInt(sentenceField.getText().trim());
        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(panel1, "Please enter a valid sentence.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (name.isEmpty() || crime.isEmpty() || sentence <=  0 || nationality.isEmpty()) {
            JOptionPane.showMessageDialog(panel1, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        CriminalRecord addedRecord=criminalRecordService.addRecord(name, crime, sentence, gender, nationality, bailStatus, jailTerm);

        JOptionPane.showMessageDialog(panel1, "Criminal record added successfully! ID: " + addedRecord.getRecordId(), "Success", JOptionPane.INFORMATION_MESSAGE);
        clearButton.doClick();
    }

}
