package com.medicareplus.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

import com.medicareplus.dao.AppointmentDAO;
import com.medicareplus.dao.DoctorDAO;
import com.medicareplus.dao.NotificationDAO;
import com.medicareplus.dao.PatientDAO;
import com.medicareplus.model.Appointment;
import com.medicareplus.model.Doctor;
import com.medicareplus.model.Notification;
import com.medicareplus.model.Patient;
import com.medicareplus.model.User;
import com.medicareplus.service.AppointmentService;
import com.medicareplus.service.NotificationService;

public class PatientDashboard extends JFrame {
    private User currentUser;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private AppointmentDAO appointmentDAO;
    private NotificationDAO notificationDAO;
    private AppointmentService appointmentService;
    private NotificationService notificationService;
    private LoginPanel loginPanel;
    
    private JTabbedPane tabbedPane;
    private JTable appointmentTable;
    private DefaultTableModel appointmentTableModel;
    private JComboBox<String> doctorCombo;
    private JSpinner dateSpinner, timeSpinner;
    private JTextField reasonField;
    private JCheckBox urgentCheck;
    
    // Notification components
    private JTable notificationTable;
    private DefaultTableModel notificationTableModel;
    private JTextArea messageArea;
    
    public PatientDashboard(User user, PatientDAO patientDAO, DoctorDAO doctorDAO,
                           AppointmentDAO appointmentDAO, NotificationDAO notificationDAO,
                           LoginPanel loginPanel) {
        this.currentUser = user;
        this.patientDAO = patientDAO;
        this.doctorDAO = doctorDAO;
        this.appointmentDAO = appointmentDAO;
        this.notificationDAO = notificationDAO;
        this.loginPanel = loginPanel;
        
        this.notificationService = new NotificationService(notificationDAO, patientDAO, 
                                                          doctorDAO, appointmentDAO);
        this.appointmentService = new AppointmentService(appointmentDAO, doctorDAO, 
                                                        patientDAO, notificationService);
        
        initializeComponents();
        layoutComponents();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Patient Dashboard - MediCare Plus");
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }
    
    private void initializeComponents() {
        // Appointment Table
        String[] columns = {"Appointment ID", "Doctor", "Date", "Time", "Status", "Reason"};
        appointmentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        appointmentTable = new JTable(appointmentTableModel);
        appointmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Notification Table
        String[] notificationColumns = {"Date", "Type", "Message", "Read"};
        notificationTableModel = new DefaultTableModel(notificationColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        notificationTable = new JTable(notificationTableModel);
        notificationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        notificationTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedNotificationMessage();
            }
        });
        
        // Form components
        doctorCombo = new JComboBox<>();
        doctorCombo.addItem("-- Select Doctor --");
        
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
        
        // Message area for notifications
        messageArea = new JTextArea(8, 50);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setEditable(false);
        messageArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        
        loadDoctors();
        loadAppointments();
        loadNotifications();
    }
    
    private void loadDoctors() {
        doctorCombo.removeAllItems();
        doctorCombo.addItem("-- Select Doctor --");
        for (Doctor doctor : doctorDAO.getAllDoctors()) {
            if (doctor.isAvailable()) {
                doctorCombo.addItem(doctor.getDoctorId() + " - " + doctor.getFullName() + 
                                   " (" + doctor.getSpecialty() + ")");
            }
        }
    }
    
    private void loadAppointments() {
        appointmentTableModel.setRowCount(0);
        if (currentUser.getAssociatedId() == null) return;
        
        List<Appointment> appointments = appointmentDAO.getAppointmentsByPatient(
            currentUser.getAssociatedId());
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (Appointment apt : appointments) {
            Doctor doctor = doctorDAO.getDoctorById(apt.getDoctorId());
            
            Object[] row = {
                apt.getAppointmentId(),
                doctor != null ? doctor.getFullName() : apt.getDoctorId(),
                apt.getAppointmentDate().format(dateFormatter),
                apt.getAppointmentTime().format(timeFormatter),
                apt.getStatus(),
                apt.getReason() != null ? apt.getReason() : ""
            };
            appointmentTableModel.addRow(row);
        }
    }
    
    private void loadNotifications() {
        notificationTableModel.setRowCount(0);
        if (currentUser.getAssociatedId() == null) return;
        
        List<Notification> notifications = notificationDAO.getNotificationsByRecipient(
            currentUser.getAssociatedId(), Notification.RecipientType.PATIENT);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        for (Notification notification : notifications) {
            Object[] row = {
                notification.getCreatedAt().format(formatter),
                notification.getType().toString().replace("_", " "),
                notification.getMessage().length() > 60 ? 
                    notification.getMessage().substring(0, 60) + "..." : notification.getMessage(),
                notification.isRead() ? "Yes" : "No"
            };
            notificationTableModel.addRow(row);
        }
        
        // Show unread count in tab title
        int unreadCount = notificationDAO.getUnreadCount(
            currentUser.getAssociatedId(), Notification.RecipientType.PATIENT);
        if (tabbedPane != null && tabbedPane.getTabCount() > 1) {
            String tabTitle = unreadCount > 0 ? 
                String.format("Notifications (%d)", unreadCount) : "Notifications";
            tabbedPane.setTitleAt(1, tabTitle);
        }
    }
    
    private void loadSelectedNotificationMessage() {
        int selectedRow = notificationTable.getSelectedRow();
        if (selectedRow < 0) {
            messageArea.setText("");
            return;
        }
        
        if (currentUser.getAssociatedId() == null) return;
        
        List<Notification> notifications = notificationDAO.getNotificationsByRecipient(
            currentUser.getAssociatedId(), Notification.RecipientType.PATIENT);
        
        if (selectedRow < notifications.size()) {
            Notification notification = notifications.get(selectedRow);
            messageArea.setText(notification.getMessage());
            
            // Mark as read when viewed
            if (!notification.isRead()) {
                notificationDAO.markAsRead(notification.getNotificationId());
                loadNotifications(); // Refresh to update read status
            }
        }
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setPreferredSize(new Dimension(0, 60));
        
        Patient patient = patientDAO.getPatientById(currentUser.getAssociatedId());
        String patientName = patient != null ? patient.getFullName() : "Patient";
        
        JLabel titleLabel = new JLabel("Patient Dashboard - " + patientName);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            this.setVisible(false);
            loginPanel.returnToLogin();
        });
        headerPanel.add(logoutButton, BorderLayout.EAST);
        
        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        
        // Appointments Tab
        JPanel appointmentsPanel = createAppointmentsPanel();
        tabbedPane.addTab("Appointments", appointmentsPanel);
        
        // Notifications Tab
        JPanel notificationsPanel = createNotificationsPanel();
        int unreadCount = notificationDAO.getUnreadCount(
            currentUser.getAssociatedId(), Notification.RecipientType.PATIENT);
        String notificationsTabTitle = unreadCount > 0 ? 
            String.format("Notifications (%d)", unreadCount) : "Notifications";
        tabbedPane.addTab(notificationsTabTitle, notificationsPanel);
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Top panel with buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton scheduleButton = new JButton("Schedule Appointment");
        JButton refreshButton = new JButton("Refresh");
        
        scheduleButton.addActionListener(e -> scheduleAppointment());
        refreshButton.addActionListener(e -> {
            loadAppointments();
            loadDoctors();
        });
        
        topPanel.add(scheduleButton);
        topPanel.add(refreshButton);
        
        // Center panel with table
        JScrollPane tableScrollPane = new JScrollPane(appointmentTable);
        
        // Right panel with form
        JPanel formPanel = createFormPanel();
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, formPanel);
        splitPane.setDividerLocation(600);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createNotificationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Top panel with refresh button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh Notifications");
        JButton markAllReadButton = new JButton("Mark All as Read");
        
        refreshButton.addActionListener(e -> loadNotifications());
        markAllReadButton.addActionListener(e -> markAllNotificationsAsRead());
        
        topPanel.add(refreshButton);
        topPanel.add(markAllReadButton);
        
        // Center panel with notification table
        JScrollPane tableScrollPane = new JScrollPane(notificationTable);
        
        // Bottom panel with full message
        JPanel messagePanel = new JPanel(new BorderLayout());
        JLabel messageLabel = new JLabel("Full Message:");
        messageLabel.setFont(new Font("Arial", Font.BOLD, 12));
        messagePanel.add(messageLabel, BorderLayout.NORTH);
        messagePanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScrollPane, messagePanel);
        splitPane.setDividerLocation(300);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void markAllNotificationsAsRead() {
        if (currentUser.getAssociatedId() == null) return;
        
        List<Notification> notifications = notificationDAO.getNotificationsByRecipient(
            currentUser.getAssociatedId(), Notification.RecipientType.PATIENT);
        
        int markedCount = 0;
        for (Notification notification : notifications) {
            if (!notification.isRead()) {
                notificationDAO.markAsRead(notification.getNotificationId());
                markedCount++;
            }
        }
        
        if (markedCount > 0) {
            JOptionPane.showMessageDialog(this, 
                String.format("Marked %d notification(s) as read.", markedCount),
                "Success", JOptionPane.INFORMATION_MESSAGE);
            loadNotifications();
        } else {
            JOptionPane.showMessageDialog(this, 
                "All notifications are already read.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        JLabel formTitle = new JLabel("Schedule New Appointment");
        formTitle.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(formTitle, gbc);
        row++;
        
        // Doctor
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Doctor:*"), gbc);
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
        
        return panel;
    }
    
    private void scheduleAppointment() {
        try {
            if (currentUser.getAssociatedId() == null) {
                JOptionPane.showMessageDialog(this, "Patient ID not found.", "Error", 
                                            JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (doctorCombo.getSelectedIndex() <= 0) {
                JOptionPane.showMessageDialog(this, "Please select a doctor.", "Validation Error", 
                                            JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String doctorId = extractId((String) doctorCombo.getSelectedItem());
            
            java.util.Date date = (java.util.Date) dateSpinner.getValue();
            LocalDate appointmentDate = new java.sql.Date(date.getTime()).toLocalDate();
            
            java.util.Date time = (java.util.Date) timeSpinner.getValue();
            LocalTime appointmentTime = new java.sql.Time(time.getTime()).toLocalTime();
            
            String reason = reasonField.getText().trim();
            boolean isUrgent = urgentCheck.isSelected();
            
            String appointmentId = appointmentService.scheduleAppointment(
                currentUser.getAssociatedId(), doctorId, appointmentDate, 
                appointmentTime, reason, isUrgent);
            
            JOptionPane.showMessageDialog(this, 
                "Appointment scheduled successfully! ID: " + appointmentId, 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadAppointments();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error scheduling appointment: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String extractId(String item) {
        if (item == null || item.startsWith("--")) return null;
        int dashIndex = item.indexOf(" - ");
        return dashIndex > 0 ? item.substring(0, dashIndex) : item;
    }
    
    private void clearForm() {
        doctorCombo.setSelectedIndex(0);
        dateSpinner.setValue(new java.util.Date());
        timeSpinner.setValue(new java.util.Date());
        reasonField.setText("");
        urgentCheck.setSelected(false);
    }
}

