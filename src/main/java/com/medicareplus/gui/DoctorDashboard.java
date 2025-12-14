package com.medicareplus.gui;

import com.medicareplus.dao.*;
import com.medicareplus.model.*;
import com.medicareplus.service.AppointmentService;
import com.medicareplus.service.NotificationService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DoctorDashboard extends JFrame {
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
    private JComboBox<Appointment.Status> statusCombo;
    private JTextArea notesArea;
    
    // Notification components
    private JTable notificationTable;
    private DefaultTableModel notificationTableModel;
    private JTextArea messageArea;
    
    public DoctorDashboard(User user, PatientDAO patientDAO, DoctorDAO doctorDAO,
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
        setTitle("Doctor Dashboard - MediCare Plus");
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }
    
    private void initializeComponents() {
        // Appointment Table
        String[] columns = {"Appointment ID", "Patient", "Date", "Time", "Status", "Reason", "Urgent"};
        appointmentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        appointmentTable = new JTable(appointmentTableModel);
        appointmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        appointmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedAppointment();
            }
        });
        
        // Status combo for updating appointment status
        statusCombo = new JComboBox<>(Appointment.Status.values());
        notesArea = new JTextArea(5, 30);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        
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
        
        // Message area for notifications
        messageArea = new JTextArea(8, 50);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setEditable(false);
        messageArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        
        loadAppointments();
        loadNotifications();
    }
    
    private void loadAppointments() {
        appointmentTableModel.setRowCount(0);
        if (currentUser.getAssociatedId() == null) return;
        
        List<Appointment> appointments = appointmentDAO.getAppointmentsByDoctor(
            currentUser.getAssociatedId());
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (Appointment apt : appointments) {
            Patient patient = patientDAO.getPatientById(apt.getPatientId());
            
            Object[] row = {
                apt.getAppointmentId(),
                patient != null ? patient.getFullName() : apt.getPatientId(),
                apt.getAppointmentDate().format(dateFormatter),
                apt.getAppointmentTime().format(timeFormatter),
                apt.getStatus(),
                apt.getReason() != null ? apt.getReason() : "",
                apt.isUrgent() ? "Yes" : "No"
            };
            appointmentTableModel.addRow(row);
        }
    }
    
    private void loadSelectedAppointment() {
        int selectedRow = appointmentTable.getSelectedRow();
        if (selectedRow < 0) {
            statusCombo.setSelectedIndex(0);
            notesArea.setText("");
            return;
        }
        
        if (currentUser.getAssociatedId() == null) return;
        
        List<Appointment> appointments = appointmentDAO.getAppointmentsByDoctor(
            currentUser.getAssociatedId());
        
        if (selectedRow < appointments.size()) {
            Appointment appointment = appointments.get(selectedRow);
            statusCombo.setSelectedItem(appointment.getStatus());
            notesArea.setText(appointment.getNotes() != null ? appointment.getNotes() : "");
        }
    }
    
    private void loadNotifications() {
        notificationTableModel.setRowCount(0);
        if (currentUser.getAssociatedId() == null) return;
        
        List<Notification> notifications = notificationDAO.getNotificationsByRecipient(
            currentUser.getAssociatedId(), Notification.RecipientType.DOCTOR);
        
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
            currentUser.getAssociatedId(), Notification.RecipientType.DOCTOR);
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
            currentUser.getAssociatedId(), Notification.RecipientType.DOCTOR);
        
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
        
        Doctor doctor = doctorDAO.getDoctorById(currentUser.getAssociatedId());
        String doctorName = doctor != null ? doctor.getFullName() : "Doctor";
        String specialty = doctor != null ? doctor.getSpecialty() : "";
        
        JLabel titleLabel = new JLabel("Doctor Dashboard - Dr. " + doctorName + 
                                       (specialty.isEmpty() ? "" : " (" + specialty + ")"));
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
            currentUser.getAssociatedId(), Notification.RecipientType.DOCTOR);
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
        JButton refreshButton = new JButton("Refresh");
        JButton updateStatusButton = new JButton("Update Status");
        
        refreshButton.addActionListener(e -> {
            loadAppointments();
        });
        updateStatusButton.addActionListener(e -> updateAppointmentStatus());
        
        topPanel.add(refreshButton);
        topPanel.add(updateStatusButton);
        
        // Center panel with table
        JScrollPane tableScrollPane = new JScrollPane(appointmentTable);
        
        // Right panel with status update form
        JPanel formPanel = createStatusUpdatePanel();
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, formPanel);
        splitPane.setDividerLocation(600);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createStatusUpdatePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        JLabel formTitle = new JLabel("Update Appointment Status");
        formTitle.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(formTitle, gbc);
        row++;
        
        // Status
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Status:*"), gbc);
        gbc.gridx = 1;
        panel.add(statusCombo, gbc);
        row++;
        
        // Notes
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        panel.add(new JScrollPane(notesArea), gbc);
        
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
    
    private void updateAppointmentStatus() {
        try {
            int selectedRow = appointmentTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select an appointment.", "Warning", 
                                            JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (currentUser.getAssociatedId() == null) return;
            
            List<Appointment> appointments = appointmentDAO.getAppointmentsByDoctor(
                currentUser.getAssociatedId());
            
            if (selectedRow >= appointments.size()) return;
            
            Appointment appointment = appointments.get(selectedRow);
            Appointment.Status newStatus = (Appointment.Status) statusCombo.getSelectedItem();
            
            // Update status
            if (appointmentService.updateAppointmentStatus(appointment.getAppointmentId(), newStatus)) {
                // Update notes if provided
                String notes = notesArea.getText().trim();
                if (!notes.isEmpty()) {
                    appointment.setNotes(notes);
                    appointmentDAO.updateAppointment(appointment);
                }
                
                JOptionPane.showMessageDialog(this, "Appointment status updated successfully!", "Success", 
                                            JOptionPane.INFORMATION_MESSAGE);
                loadAppointments();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update appointment status.", "Error", 
                                            JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating appointment: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void markAllNotificationsAsRead() {
        if (currentUser.getAssociatedId() == null) return;
        
        List<Notification> notifications = notificationDAO.getNotificationsByRecipient(
            currentUser.getAssociatedId(), Notification.RecipientType.DOCTOR);
        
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
}

