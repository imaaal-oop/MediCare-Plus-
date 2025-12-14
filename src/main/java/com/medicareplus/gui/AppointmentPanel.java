package com.medicareplus.gui;

import com.medicareplus.dao.*;
import com.medicareplus.model.*;
import com.medicareplus.service.AppointmentService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AppointmentPanel extends JPanel {
    private AppointmentService appointmentService;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private AppointmentDAO appointmentDAO;
    
    private JTable appointmentTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> patientCombo, doctorCombo;
    private JSpinner dateSpinner, timeSpinner;
    private JTextField reasonField;
    private JCheckBox urgentCheck;
    private JComboBox<Appointment.Status> statusCombo;
    
    public AppointmentPanel(AppointmentService appointmentService, PatientDAO patientDAO,
                           DoctorDAO doctorDAO, AppointmentDAO appointmentDAO) {
        this.appointmentService = appointmentService;
        this.patientDAO = patientDAO;
        this.doctorDAO = doctorDAO;
        this.appointmentDAO = appointmentDAO;
        initializeComponents();
        layoutComponents();
        loadAppointments();
    }
    
    private void initializeComponents() {
        // Table
        String[] columns = {"Appointment ID", "Patient", "Doctor", "Date", "Time", "Status", "Urgent"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        appointmentTable = new JTable(tableModel);
        appointmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Form components
        patientCombo = new JComboBox<>();
        doctorCombo = new JComboBox<>();
        
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        
        SpinnerDateModel timeModel = new SpinnerDateModel();
        timeSpinner = new JSpinner(timeModel);
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(timeSpinner, "HH:mm");
        timeSpinner.setEditor(timeEditor);
        
        reasonField = new JTextField(20);
        urgentCheck = new JCheckBox("Urgent");
        statusCombo = new JComboBox<>(Appointment.Status.values());
        
        loadComboBoxes();
    }
    
    private void loadComboBoxes() {
        patientCombo.removeAllItems();
        patientCombo.addItem("-- Select Patient --");
        for (Patient patient : patientDAO.getAllPatients()) {
            patientCombo.addItem(patient.getPatientId() + " - " + patient.getFullName());
        }
        
        doctorCombo.removeAllItems();
        doctorCombo.addItem("-- Select Doctor --");
        for (Doctor doctor : doctorDAO.getAllDoctors()) {
            doctorCombo.addItem(doctor.getDoctorId() + " - " + doctor.getFullName());
        }
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Top panel with buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton scheduleButton = new JButton("Schedule Appointment");
        JButton assignButton = new JButton("Auto Assign Doctor");
        JButton updateStatusButton = new JButton("Update Status");
        JButton rescheduleButton = new JButton("Reschedule");
        JButton refreshButton = new JButton("Refresh");
        
        scheduleButton.addActionListener(e -> scheduleAppointment());
        assignButton.addActionListener(e -> autoAssignDoctor());
        updateStatusButton.addActionListener(e -> updateStatus());
        rescheduleButton.addActionListener(e -> rescheduleAppointment());
        refreshButton.addActionListener(e -> {
            loadAppointments();
            loadComboBoxes();
        });
        
        topPanel.add(scheduleButton);
        topPanel.add(assignButton);
        topPanel.add(updateStatusButton);
        topPanel.add(rescheduleButton);
        topPanel.add(refreshButton);
        
        // Center panel with table
        JScrollPane tableScrollPane = new JScrollPane(appointmentTable);
        
        // Right panel with form
        JPanel formPanel = createFormPanel();
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, formPanel);
        splitPane.setDividerLocation(600);
        
        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Patient
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Patient:*"), gbc);
        gbc.gridx = 1;
        panel.add(patientCombo, gbc);
        row++;
        
        // Doctor
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Doctor:"), gbc);
        gbc.gridx = 1;
        panel.add(doctorCombo, gbc);
        row++;
        
        // Date
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Date:*"), gbc);
        gbc.gridx = 1;
        panel.add(dateSpinner, gbc);
        row++;
        
        // Time
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Time:*"), gbc);
        gbc.gridx = 1;
        panel.add(timeSpinner, gbc);
        row++;
        
        // Reason
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Reason:"), gbc);
        gbc.gridx = 1;
        panel.add(reasonField, gbc);
        row++;
        
        // Urgent
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(urgentCheck, gbc);
        row++;
        
        // Status (for update)
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        panel.add(statusCombo, gbc);
        
        return panel;
    }
    
    private void loadAppointments() {
        tableModel.setRowCount(0);
        List<Appointment> appointments = appointmentDAO.getAllAppointments();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (Appointment apt : appointments) {
            Patient patient = patientDAO.getPatientById(apt.getPatientId());
            Doctor doctor = doctorDAO.getDoctorById(apt.getDoctorId());
            
            Object[] row = {
                apt.getAppointmentId(),
                patient != null ? patient.getFullName() : apt.getPatientId(),
                doctor != null ? doctor.getFullName() : apt.getDoctorId(),
                apt.getAppointmentDate().format(dateFormatter),
                apt.getAppointmentTime().format(timeFormatter),
                apt.getStatus(),
                apt.isUrgent() ? "Yes" : "No"
            };
            tableModel.addRow(row);
        }
    }
    
    private void scheduleAppointment() {
        try {
            if (patientCombo.getSelectedIndex() <= 0) {
                JOptionPane.showMessageDialog(this, "Please select a patient.", "Validation Error", 
                                            JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (doctorCombo.getSelectedIndex() <= 0) {
                JOptionPane.showMessageDialog(this, "Please select a doctor.", "Validation Error", 
                                            JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String patientId = extractId((String) patientCombo.getSelectedItem());
            String doctorId = extractId((String) doctorCombo.getSelectedItem());
            
            java.util.Date date = (java.util.Date) dateSpinner.getValue();
            LocalDate appointmentDate = new java.sql.Date(date.getTime()).toLocalDate();
            
            java.util.Date time = (java.util.Date) timeSpinner.getValue();
            LocalTime appointmentTime = new java.sql.Time(time.getTime()).toLocalTime();
            
            String reason = reasonField.getText().trim();
            boolean isUrgent = urgentCheck.isSelected();
            
            String appointmentId = appointmentService.scheduleAppointment(
                patientId, doctorId, appointmentDate, appointmentTime, reason, isUrgent);
            
            JOptionPane.showMessageDialog(this, "Appointment scheduled successfully! ID: " + appointmentId, 
                                        "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadAppointments();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error scheduling appointment: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void autoAssignDoctor() {
        try {
            if (patientCombo.getSelectedIndex() <= 0) {
                JOptionPane.showMessageDialog(this, "Please select a patient.", "Validation Error", 
                                            JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String specialty = JOptionPane.showInputDialog(this, "Enter required specialty:");
            if (specialty == null || specialty.trim().isEmpty()) {
                return;
            }
            
            String patientId = extractId((String) patientCombo.getSelectedItem());
            
            java.util.Date date = (java.util.Date) dateSpinner.getValue();
            LocalDate appointmentDate = new java.sql.Date(date.getTime()).toLocalDate();
            
            java.util.Date time = (java.util.Date) timeSpinner.getValue();
            LocalTime appointmentTime = new java.sql.Time(time.getTime()).toLocalTime();
            
            String reason = reasonField.getText().trim();
            boolean isUrgent = urgentCheck.isSelected();
            
            String appointmentId = appointmentService.assignDoctorToPatient(
                patientId, specialty, appointmentDate, appointmentTime, reason, isUrgent);
            
            JOptionPane.showMessageDialog(this, 
                "Doctor assigned and appointment scheduled! ID: " + appointmentId, 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadAppointments();
            loadComboBoxes();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error assigning doctor: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateStatus() {
        try {
            int selectedRow = appointmentTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select an appointment.", "Warning", 
                                            JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String appointmentId = (String) tableModel.getValueAt(selectedRow, 0);
            Appointment.Status newStatus = (Appointment.Status) statusCombo.getSelectedItem();
            
            if (appointmentService.updateAppointmentStatus(appointmentId, newStatus)) {
                JOptionPane.showMessageDialog(this, "Status updated successfully!", "Success", 
                                            JOptionPane.INFORMATION_MESSAGE);
                loadAppointments();
            } else {
                JOptionPane.showMessageDialog(this, "Appointment not found!", "Error", 
                                            JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating status: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void rescheduleAppointment() {
        try {
            int selectedRow = appointmentTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select an appointment.", "Warning", 
                                            JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String appointmentId = (String) tableModel.getValueAt(selectedRow, 0);
            
            java.util.Date date = (java.util.Date) dateSpinner.getValue();
            LocalDate newDate = new java.sql.Date(date.getTime()).toLocalDate();
            
            java.util.Date time = (java.util.Date) timeSpinner.getValue();
            LocalTime newTime = new java.sql.Time(time.getTime()).toLocalTime();
            
            if (appointmentService.rescheduleAppointment(appointmentId, newDate, newTime)) {
                JOptionPane.showMessageDialog(this, "Appointment rescheduled successfully!", "Success", 
                                            JOptionPane.INFORMATION_MESSAGE);
                loadAppointments();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to reschedule. Time slot may not be available.", "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error rescheduling: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String extractId(String item) {
        if (item == null || item.startsWith("--")) return null;
        int dashIndex = item.indexOf(" - ");
        return dashIndex > 0 ? item.substring(0, dashIndex) : item;
    }
    
    private void clearForm() {
        patientCombo.setSelectedIndex(0);
        doctorCombo.setSelectedIndex(0);
        dateSpinner.setValue(new java.util.Date());
        timeSpinner.setValue(new java.util.Date());
        reasonField.setText("");
        urgentCheck.setSelected(false);
        statusCombo.setSelectedIndex(0);
        appointmentTable.clearSelection();
    }
}

