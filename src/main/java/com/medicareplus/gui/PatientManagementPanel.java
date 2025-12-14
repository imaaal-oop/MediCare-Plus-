package com.medicareplus.gui;

import com.medicareplus.dao.PatientDAO;
import com.medicareplus.dao.UserDAO;
import com.medicareplus.model.Patient;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PatientManagementPanel extends JPanel {
    private PatientDAO patientDAO;
    private UserDAO userDAO;
    private JTable patientTable;
    private DefaultTableModel tableModel;
    private JTextField patientIdField, firstNameField, lastNameField, phoneField, emailField, addressField;
    private JTextField emergencyContactField, emergencyPhoneField;
    private JComboBox<String> genderCombo;
    private JSpinner dateOfBirthSpinner;
    private JTextArea medicalHistoryArea, allergiesArea;
    
    public PatientManagementPanel(PatientDAO patientDAO, UserDAO userDAO) {
        this.patientDAO = patientDAO;
        this.userDAO = userDAO;
        initializeComponents();
        layoutComponents();
        loadPatients();
    }
    
    private void initializeComponents() {
        // Table
        String[] columns = {"Patient ID", "First Name", "Last Name", "Date of Birth", "Gender", "Phone", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        patientTable = new JTable(tableModel);
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        patientTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedPatient();
            }
        });
        
        // Form fields
        patientIdField = new JTextField(15);
        patientIdField.setEditable(false);
        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        phoneField = new JTextField(15);
        emailField = new JTextField(15);
        addressField = new JTextField(15);
        emergencyContactField = new JTextField(15);
        emergencyPhoneField = new JTextField(15);
        
        genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateOfBirthSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateOfBirthSpinner, "yyyy-MM-dd");
        dateOfBirthSpinner.setEditor(editor);
        
        medicalHistoryArea = new JTextArea(3, 20);
        medicalHistoryArea.setLineWrap(true);
        allergiesArea = new JTextArea(3, 20);
        allergiesArea.setLineWrap(true);
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Top panel with buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Patient");
        JButton updateButton = new JButton("Update Patient");
        JButton deleteButton = new JButton("Delete Patient");
        JButton clearButton = new JButton("Clear Form");
        JButton refreshButton = new JButton("Refresh");
        
        addButton.addActionListener(e -> addPatient());
        updateButton.addActionListener(e -> updatePatient());
        deleteButton.addActionListener(e -> deletePatient());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadPatients());
        
        topPanel.add(addButton);
        topPanel.add(updateButton);
        topPanel.add(deleteButton);
        topPanel.add(clearButton);
        topPanel.add(refreshButton);
        
        // Center panel with table
        JScrollPane tableScrollPane = new JScrollPane(patientTable);
        
        // Right panel with form
        JPanel formPanel = createFormPanel();
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, formPanel);
        splitPane.setDividerLocation(500);
        
        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Patient ID
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Patient ID:"), gbc);
        gbc.gridx = 1;
        panel.add(patientIdField, gbc);
        row++;
        
        // First Name
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("First Name:*"), gbc);
        gbc.gridx = 1;
        panel.add(firstNameField, gbc);
        row++;
        
        // Last Name
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Last Name:*"), gbc);
        gbc.gridx = 1;
        panel.add(lastNameField, gbc);
        row++;
        
        // Date of Birth
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Date of Birth:*"), gbc);
        gbc.gridx = 1;
        panel.add(dateOfBirthSpinner, gbc);
        row++;
        
        // Gender
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Gender:*"), gbc);
        gbc.gridx = 1;
        panel.add(genderCombo, gbc);
        row++;
        
        // Phone
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Phone:*"), gbc);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);
        row++;
        
        // Email
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        panel.add(emailField, gbc);
        row++;
        
        // Address
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        panel.add(addressField, gbc);
        row++;
        
        // Emergency Contact
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Emergency Contact:"), gbc);
        gbc.gridx = 1;
        panel.add(emergencyContactField, gbc);
        row++;
        
        // Emergency Phone
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Emergency Phone:"), gbc);
        gbc.gridx = 1;
        panel.add(emergencyPhoneField, gbc);
        row++;
        
        // Medical History
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Medical History:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(new JScrollPane(medicalHistoryArea), gbc);
        row++;
        
        // Allergies
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Allergies:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(allergiesArea), gbc);
        
        return panel;
    }
    
    private void loadPatients() {
        tableModel.setRowCount(0);
        List<Patient> patients = patientDAO.getAllPatients();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        for (Patient patient : patients) {
            Object[] row = {
                patient.getPatientId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getDateOfBirth() != null ? patient.getDateOfBirth().format(formatter) : "",
                patient.getGender(),
                patient.getPhoneNumber(),
                patient.getEmail()
            };
            tableModel.addRow(row);
        }
    }
    
    private void loadSelectedPatient() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String patientId = (String) tableModel.getValueAt(selectedRow, 0);
        Patient patient = patientDAO.getPatientById(patientId);
        
        if (patient != null) {
            patientIdField.setText(patient.getPatientId());
            firstNameField.setText(patient.getFirstName());
            lastNameField.setText(patient.getLastName());
            phoneField.setText(patient.getPhoneNumber());
            emailField.setText(patient.getEmail() != null ? patient.getEmail() : "");
            addressField.setText(patient.getAddress() != null ? patient.getAddress() : "");
            emergencyContactField.setText(patient.getEmergencyContact() != null ? patient.getEmergencyContact() : "");
            emergencyPhoneField.setText(patient.getEmergencyPhone() != null ? patient.getEmergencyPhone() : "");
            genderCombo.setSelectedItem(patient.getGender());
            
            if (patient.getDateOfBirth() != null) {
                dateOfBirthSpinner.setValue(java.sql.Date.valueOf(patient.getDateOfBirth()));
            }
            
            medicalHistoryArea.setText(String.join("\n", patient.getMedicalHistory()));
            allergiesArea.setText(String.join("\n", patient.getAllergies()));
        }
    }
    
    private void addPatient() {
        try {
            if (!validateForm()) return;
            
            // Test database connection first
            if (!com.medicareplus.config.DatabaseConfig.testConnection()) {
                JOptionPane.showMessageDialog(this, 
                    "Cannot connect to database!\n\n" +
                    "Please check:\n" +
                    "1. MySQL is running in XAMPP\n" +
                    "2. Database 'medicareplus' exists\n" +
                    "3. MySQL connector JAR is in classpath\n\n" +
                    "Check console for detailed error messages.",
                    "Database Connection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Patient patient = createPatientFromForm();
            String patientId = patientDAO.addPatient(patient);
            patient.setPatientId(patientId);
            
            // Automatically create user account if email is provided
            String email = patient.getEmail();
            if (email != null && !email.trim().isEmpty()) {
                // Check if user already exists with this email
                if (userDAO.getUserByEmail(email) == null) {
                    // Prompt for password or use default
                    String password = JOptionPane.showInputDialog(this, 
                        "Enter password for patient login (or leave empty for default 'patient123'):", 
                        "Create Login Account", JOptionPane.QUESTION_MESSAGE);
                    
                    if (password == null) {
                        password = "patient123"; // Default password
                    } else if (password.trim().isEmpty()) {
                        password = "patient123"; // Default password
                    }
                    
                    userDAO.createUserForPatient(patientId, email, password);
                    JOptionPane.showMessageDialog(this, 
                        "Patient added successfully!\nLogin Email: " + email + "\nPassword: " + password, 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Patient added successfully!\nNote: Email already exists in system.", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Patient added successfully!", "Success", 
                                            JOptionPane.INFORMATION_MESSAGE);
            }
            
            clearForm();
            loadPatients();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding patient: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updatePatient() {
        try {
            String patientId = patientIdField.getText().trim();
            if (patientId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a patient to update.", 
                                            "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (!validateForm()) return;
            
            Patient patient = createPatientFromForm();
            patient.setPatientId(patientId);
            
            if (patientDAO.updatePatient(patient)) {
                JOptionPane.showMessageDialog(this, "Patient updated successfully!", "Success", 
                                            JOptionPane.INFORMATION_MESSAGE);
                loadPatients();
            } else {
                JOptionPane.showMessageDialog(this, "Patient not found!", "Error", 
                                            JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating patient: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deletePatient() {
        String patientId = patientIdField.getText().trim();
        if (patientId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a patient to delete.", 
                                        "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this patient?", "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (patientDAO.removePatient(patientId)) {
                JOptionPane.showMessageDialog(this, "Patient deleted successfully!", "Success", 
                                            JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadPatients();
            } else {
                JOptionPane.showMessageDialog(this, "Patient not found!", "Error", 
                                            JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private Patient createPatientFromForm() {
        Patient patient = new Patient();
        patient.setFirstName(firstNameField.getText().trim());
        patient.setLastName(lastNameField.getText().trim());
        patient.setPhoneNumber(phoneField.getText().trim());
        patient.setEmail(emailField.getText().trim());
        patient.setAddress(addressField.getText().trim());
        patient.setEmergencyContact(emergencyContactField.getText().trim());
        patient.setEmergencyPhone(emergencyPhoneField.getText().trim());
        patient.setGender((String) genderCombo.getSelectedItem());
        
        java.util.Date date = (java.util.Date) dateOfBirthSpinner.getValue();
        if (date != null) {
            patient.setDateOfBirth(new java.sql.Date(date.getTime()).toLocalDate());
        }
        
        String history = medicalHistoryArea.getText().trim();
        if (!history.isEmpty()) {
            patient.getMedicalHistory().clear();
            for (String line : history.split("\n")) {
                if (!line.trim().isEmpty()) {
                    patient.getMedicalHistory().add(line.trim());
                }
            }
        }
        
        String allergies = allergiesArea.getText().trim();
        if (!allergies.isEmpty()) {
            patient.getAllergies().clear();
            for (String line : allergies.split("\n")) {
                if (!line.trim().isEmpty()) {
                    patient.getAllergies().add(line.trim());
                }
            }
        }
        
        return patient;
    }
    
    private boolean validateForm() {
        if (firstNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "First name is required!", "Validation Error", 
                                        JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (lastNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Last name is required!", "Validation Error", 
                                        JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (phoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone number is required!", "Validation Error", 
                                        JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        patientIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
        emergencyContactField.setText("");
        emergencyPhoneField.setText("");
        genderCombo.setSelectedIndex(0);
        dateOfBirthSpinner.setValue(new java.util.Date());
        medicalHistoryArea.setText("");
        allergiesArea.setText("");
        patientTable.clearSelection();
    }
}

