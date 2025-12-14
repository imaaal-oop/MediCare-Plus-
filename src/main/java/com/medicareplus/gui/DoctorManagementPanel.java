package com.medicareplus.gui;

import com.medicareplus.dao.DoctorDAO;
import com.medicareplus.dao.UserDAO;
import com.medicareplus.model.Doctor;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DoctorManagementPanel extends JPanel {
    private DoctorDAO doctorDAO;
    private UserDAO userDAO;
    private JTable doctorTable;
    private DefaultTableModel tableModel;
    private JTextField doctorIdField, firstNameField, lastNameField, specialtyField;
    private JTextField phoneField, emailField, branchField;
    private JSpinner startTimeSpinner, endTimeSpinner, durationSpinner;
    private JCheckBox mondayCheck, tuesdayCheck, wednesdayCheck, thursdayCheck, fridayCheck, saturdayCheck, sundayCheck;
    private JCheckBox availableCheck;
    
    public DoctorManagementPanel(DoctorDAO doctorDAO, UserDAO userDAO) {
        this.doctorDAO = doctorDAO;
        this.userDAO = userDAO;
        initializeComponents();
        layoutComponents();
        loadDoctors();
    }
    
    private void initializeComponents() {
        // Table
        String[] columns = {"Doctor ID", "Name", "Specialty", "Branch", "Phone", "Available"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        doctorTable = new JTable(tableModel);
        doctorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        doctorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedDoctor();
            }
        });
        
        // Form fields
        doctorIdField = new JTextField(15);
        doctorIdField.setEditable(false);
        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        specialtyField = new JTextField(15);
        phoneField = new JTextField(15);
        emailField = new JTextField(15);
        branchField = new JTextField(15);
        
        SpinnerDateModel startModel = new SpinnerDateModel();
        startTimeSpinner = new JSpinner(startModel);
        JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startTimeSpinner, "HH:mm");
        startTimeSpinner.setEditor(startEditor);
        
        SpinnerDateModel endModel = new SpinnerDateModel();
        endTimeSpinner = new JSpinner(endModel);
        JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endTimeSpinner, "HH:mm");
        endTimeSpinner.setEditor(endEditor);
        
        durationSpinner = new JSpinner(new SpinnerNumberModel(30, 15, 120, 15));
        
        mondayCheck = new JCheckBox("Monday");
        tuesdayCheck = new JCheckBox("Tuesday");
        wednesdayCheck = new JCheckBox("Wednesday");
        thursdayCheck = new JCheckBox("Thursday");
        fridayCheck = new JCheckBox("Friday");
        saturdayCheck = new JCheckBox("Saturday");
        sundayCheck = new JCheckBox("Sunday");
        
        availableCheck = new JCheckBox("Available");
        availableCheck.setSelected(true);
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Top panel with buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Doctor");
        JButton updateButton = new JButton("Update Doctor");
        JButton deleteButton = new JButton("Delete Doctor");
        JButton clearButton = new JButton("Clear Form");
        JButton refreshButton = new JButton("Refresh");
        
        addButton.addActionListener(e -> addDoctor());
        updateButton.addActionListener(e -> updateDoctor());
        deleteButton.addActionListener(e -> deleteDoctor());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadDoctors());
        
        topPanel.add(addButton);
        topPanel.add(updateButton);
        topPanel.add(deleteButton);
        topPanel.add(clearButton);
        topPanel.add(refreshButton);
        
        // Center panel with table
        JScrollPane tableScrollPane = new JScrollPane(doctorTable);
        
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
        
        // Doctor ID
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Doctor ID:"), gbc);
        gbc.gridx = 1;
        panel.add(doctorIdField, gbc);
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
        
        // Specialty
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Specialty:*"), gbc);
        gbc.gridx = 1;
        panel.add(specialtyField, gbc);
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
        
        // Branch
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Branch:*"), gbc);
        gbc.gridx = 1;
        panel.add(branchField, gbc);
        row++;
        
        // Start Time
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Start Time:"), gbc);
        gbc.gridx = 1;
        panel.add(startTimeSpinner, gbc);
        row++;
        
        // End Time
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("End Time:"), gbc);
        gbc.gridx = 1;
        panel.add(endTimeSpinner, gbc);
        row++;
        
        // Duration
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Consultation Duration (min):"), gbc);
        gbc.gridx = 1;
        panel.add(durationSpinner, gbc);
        row++;
        
        // Working Days
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Working Days:"), gbc);
        gbc.gridx = 1;
        JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        daysPanel.add(mondayCheck);
        daysPanel.add(tuesdayCheck);
        daysPanel.add(wednesdayCheck);
        daysPanel.add(thursdayCheck);
        daysPanel.add(fridayCheck);
        daysPanel.add(saturdayCheck);
        daysPanel.add(sundayCheck);
        panel.add(daysPanel, gbc);
        row++;
        
        // Available
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(availableCheck, gbc);
        
        return panel;
    }
    
    private void loadDoctors() {
        tableModel.setRowCount(0);
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        
        for (Doctor doctor : doctors) {
            Object[] row = {
                doctor.getDoctorId(),
                doctor.getFullName(),
                doctor.getSpecialty(),
                doctor.getBranch(),
                doctor.getPhoneNumber(),
                doctor.isAvailable() ? "Yes" : "No"
            };
            tableModel.addRow(row);
        }
    }
    
    private void loadSelectedDoctor() {
        int selectedRow = doctorTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String doctorId = (String) tableModel.getValueAt(selectedRow, 0);
        Doctor doctor = doctorDAO.getDoctorById(doctorId);
        
        if (doctor != null) {
            doctorIdField.setText(doctor.getDoctorId());
            firstNameField.setText(doctor.getFirstName());
            lastNameField.setText(doctor.getLastName());
            specialtyField.setText(doctor.getSpecialty());
            phoneField.setText(doctor.getPhoneNumber());
            emailField.setText(doctor.getEmail() != null ? doctor.getEmail() : "");
            branchField.setText(doctor.getBranch());
            
            if (doctor.getStartTime() != null) {
                java.util.Date startDate = java.sql.Time.valueOf(doctor.getStartTime());
                startTimeSpinner.setValue(startDate);
            }
            
            if (doctor.getEndTime() != null) {
                java.util.Date endDate = java.sql.Time.valueOf(doctor.getEndTime());
                endTimeSpinner.setValue(endDate);
            }
            
            durationSpinner.setValue(doctor.getConsultationDuration());
            availableCheck.setSelected(doctor.isAvailable());
            
            // Working days
            List<String> workingDays = doctor.getWorkingDays();
            mondayCheck.setSelected(workingDays.contains("MONDAY"));
            tuesdayCheck.setSelected(workingDays.contains("TUESDAY"));
            wednesdayCheck.setSelected(workingDays.contains("WEDNESDAY"));
            thursdayCheck.setSelected(workingDays.contains("THURSDAY"));
            fridayCheck.setSelected(workingDays.contains("FRIDAY"));
            saturdayCheck.setSelected(workingDays.contains("SATURDAY"));
            sundayCheck.setSelected(workingDays.contains("SUNDAY"));
        }
    }
    
    private void addDoctor() {
        try {
            if (!validateForm()) return;
            
            Doctor doctor = createDoctorFromForm();
            String doctorId = doctorDAO.addDoctor(doctor);
            doctor.setDoctorId(doctorId);
            
            // Automatically create user account if email is provided
            String email = doctor.getEmail();
            if (email != null && !email.trim().isEmpty()) {
                // Check if user already exists with this email
                if (userDAO.getUserByEmail(email) == null) {
                    // Prompt for password or use default
                    String password = JOptionPane.showInputDialog(this, 
                        "Enter password for doctor login (or leave empty for default 'doctor123'):", 
                        "Create Login Account", JOptionPane.QUESTION_MESSAGE);
                    
                    if (password == null) {
                        password = "doctor123"; // Default password
                    } else if (password.trim().isEmpty()) {
                        password = "doctor123"; // Default password
                    }
                    
                    userDAO.createUserForDoctor(doctorId, email, password);
                    JOptionPane.showMessageDialog(this, 
                        "Doctor added successfully!\nLogin Email: " + email + "\nPassword: " + password, 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Doctor added successfully!\nNote: Email already exists in system.", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Doctor added successfully!", "Success", 
                                            JOptionPane.INFORMATION_MESSAGE);
            }
            
            clearForm();
            loadDoctors();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding doctor: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateDoctor() {
        try {
            String doctorId = doctorIdField.getText().trim();
            if (doctorId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a doctor to update.", 
                                            "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (!validateForm()) return;
            
            Doctor doctor = createDoctorFromForm();
            doctor.setDoctorId(doctorId);
            
            if (doctorDAO.updateDoctor(doctor)) {
                JOptionPane.showMessageDialog(this, "Doctor updated successfully!", "Success", 
                                            JOptionPane.INFORMATION_MESSAGE);
                loadDoctors();
            } else {
                JOptionPane.showMessageDialog(this, "Doctor not found!", "Error", 
                                            JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating doctor: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteDoctor() {
        String doctorId = doctorIdField.getText().trim();
        if (doctorId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to delete.", 
                                        "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this doctor?", "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (doctorDAO.removeDoctor(doctorId)) {
                JOptionPane.showMessageDialog(this, "Doctor deleted successfully!", "Success", 
                                            JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadDoctors();
            } else {
                JOptionPane.showMessageDialog(this, "Doctor not found!", "Error", 
                                            JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private Doctor createDoctorFromForm() {
        Doctor doctor = new Doctor();
        doctor.setFirstName(firstNameField.getText().trim());
        doctor.setLastName(lastNameField.getText().trim());
        doctor.setSpecialty(specialtyField.getText().trim());
        doctor.setPhoneNumber(phoneField.getText().trim());
        doctor.setEmail(emailField.getText().trim());
        doctor.setBranch(branchField.getText().trim());
        doctor.setAvailable(availableCheck.isSelected());
        doctor.setConsultationDuration((Integer) durationSpinner.getValue());
        
        java.util.Date startDate = (java.util.Date) startTimeSpinner.getValue();
        if (startDate != null) {
            doctor.setStartTime(new java.sql.Time(startDate.getTime()).toLocalTime());
        }
        
        java.util.Date endDate = (java.util.Date) endTimeSpinner.getValue();
        if (endDate != null) {
            doctor.setEndTime(new java.sql.Time(endDate.getTime()).toLocalTime());
        }
        
        doctor.getWorkingDays().clear();
        if (mondayCheck.isSelected()) doctor.getWorkingDays().add("MONDAY");
        if (tuesdayCheck.isSelected()) doctor.getWorkingDays().add("TUESDAY");
        if (wednesdayCheck.isSelected()) doctor.getWorkingDays().add("WEDNESDAY");
        if (thursdayCheck.isSelected()) doctor.getWorkingDays().add("THURSDAY");
        if (fridayCheck.isSelected()) doctor.getWorkingDays().add("FRIDAY");
        if (saturdayCheck.isSelected()) doctor.getWorkingDays().add("SATURDAY");
        if (sundayCheck.isSelected()) doctor.getWorkingDays().add("SUNDAY");
        
        return doctor;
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
        if (specialtyField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Specialty is required!", "Validation Error", 
                                        JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (phoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone number is required!", "Validation Error", 
                                        JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (branchField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Branch is required!", "Validation Error", 
                                        JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        doctorIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        specialtyField.setText("");
        phoneField.setText("");
        emailField.setText("");
        branchField.setText("");
        startTimeSpinner.setValue(new java.util.Date());
        endTimeSpinner.setValue(new java.util.Date());
        durationSpinner.setValue(30);
        mondayCheck.setSelected(false);
        tuesdayCheck.setSelected(false);
        wednesdayCheck.setSelected(false);
        thursdayCheck.setSelected(false);
        fridayCheck.setSelected(false);
        saturdayCheck.setSelected(false);
        sundayCheck.setSelected(false);
        availableCheck.setSelected(true);
        doctorTable.clearSelection();
    }
}

