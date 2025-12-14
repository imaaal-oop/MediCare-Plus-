package com.medicareplus.gui;

import com.medicareplus.dao.NotificationDAO;
import com.medicareplus.dao.PatientDAO;
import com.medicareplus.dao.DoctorDAO;
import com.medicareplus.model.Notification;
import com.medicareplus.model.Patient;
import com.medicareplus.model.Doctor;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationsPanel extends JPanel {
    private NotificationDAO notificationDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private JTable notificationTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterTypeCombo;
    private JTextField searchField;
    private JTextArea messageArea;
    private List<Notification> allNotifications;
    
    public NotificationsPanel(NotificationDAO notificationDAO, PatientDAO patientDAO, DoctorDAO doctorDAO) {
        this.notificationDAO = notificationDAO;
        this.patientDAO = patientDAO;
        this.doctorDAO = doctorDAO;
        initializeComponents();
        layoutComponents();
        loadAllNotifications();
    }
    
    private void initializeComponents() {
        // Table with better columns for admin view
        String[] columns = {"Date & Time", "Recipient", "Recipient Type", "Type", "Message", "Read"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        notificationTable = new JTable(tableModel);
        notificationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        notificationTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedNotification();
            }
        });
        
        // Set column widths
        notificationTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        notificationTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        notificationTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        notificationTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        notificationTable.getColumnModel().getColumn(4).setPreferredWidth(300);
        notificationTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        
        filterTypeCombo = new JComboBox<>(new String[]{"All", "PATIENT", "DOCTOR"});
        searchField = new JTextField(20);
        messageArea = new JTextArea(8, 50);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setEditable(false);
        messageArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Top panel with filters and buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Filter by Type:"));
        topPanel.add(filterTypeCombo);
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        
        JButton loadAllButton = new JButton("Load All Notifications");
        JButton refreshButton = new JButton("Refresh");
        JButton markReadButton = new JButton("Mark as Read");
        JButton markAllReadButton = new JButton("Mark All as Read");
        JButton clearFilterButton = new JButton("Clear Filter");
        
        loadAllButton.addActionListener(e -> loadAllNotifications());
        refreshButton.addActionListener(e -> loadAllNotifications());
        markReadButton.addActionListener(e -> markAsRead());
        markAllReadButton.addActionListener(e -> markAllAsRead());
        clearFilterButton.addActionListener(e -> {
            filterTypeCombo.setSelectedIndex(0);
            searchField.setText("");
            loadAllNotifications();
        });
        
        searchField.addActionListener(e -> filterNotifications());
        filterTypeCombo.addActionListener(e -> filterNotifications());
        
        topPanel.add(loadAllButton);
        topPanel.add(refreshButton);
        topPanel.add(markReadButton);
        topPanel.add(markAllReadButton);
        topPanel.add(clearFilterButton);
        
        // Center panel with table
        JScrollPane tableScrollPane = new JScrollPane(notificationTable);
        
        // Bottom panel with full message
        JPanel messagePanel = new JPanel(new BorderLayout());
        JLabel messageLabel = new JLabel("Full Message:");
        messageLabel.setFont(new Font("Arial", Font.BOLD, 12));
        messagePanel.add(messageLabel, BorderLayout.NORTH);
        messagePanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScrollPane, messagePanel);
        splitPane.setDividerLocation(400);
        
        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }
    
    private void loadAllNotifications() {
        // Load all notifications from database
        allNotifications = getAllNotificationsFromDatabase();
        displayNotifications(allNotifications);
    }
    
    private List<Notification> getAllNotificationsFromDatabase() {
        // Get all notifications directly from database
        return notificationDAO.getAllNotifications();
    }
    
    private void displayNotifications(List<Notification> notifications) {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        for (Notification notification : notifications) {
            // Get recipient name
            String recipientName = notification.getRecipientId();
            if (notification.getRecipientType() == Notification.RecipientType.PATIENT) {
                Patient patient = patientDAO.getPatientById(notification.getRecipientId());
                if (patient != null) {
                    recipientName = patient.getFullName() + " (" + notification.getRecipientId() + ")";
                }
            } else if (notification.getRecipientType() == Notification.RecipientType.DOCTOR) {
                Doctor doctor = doctorDAO.getDoctorById(notification.getRecipientId());
                if (doctor != null) {
                    recipientName = doctor.getFullName() + " (" + notification.getRecipientId() + ")";
                }
            }
            
            Object[] row = {
                notification.getCreatedAt().format(formatter),
                recipientName,
                notification.getRecipientType().toString(),
                notification.getType().toString().replace("_", " "),
                notification.getMessage().length() > 80 ? 
                    notification.getMessage().substring(0, 80) + "..." : notification.getMessage(),
                notification.isRead() ? "Yes" : "No"
            };
            tableModel.addRow(row);
        }
        
        // Show summary
        long unreadCount = notifications.stream()
            .filter(n -> !n.isRead())
            .count();
        
        if (unreadCount > 0) {
            // Update tab title if possible (would need reference to tabbed pane)
        }
    }
    
    private void filterNotifications() {
        if (allNotifications == null) {
            loadAllNotifications();
            return;
        }
        
        String filterType = (String) filterTypeCombo.getSelectedItem();
        String searchTerm = searchField.getText().trim().toLowerCase();
        
        List<Notification> filtered = new java.util.ArrayList<>();
        
        for (Notification notification : allNotifications) {
            // Filter by type
            if (!"All".equals(filterType)) {
                if (!notification.getRecipientType().toString().equals(filterType)) {
                    continue;
                }
            }
            
            // Filter by search term
            if (!searchTerm.isEmpty()) {
                boolean matches = 
                    notification.getMessage().toLowerCase().contains(searchTerm) ||
                    notification.getRecipientId().toLowerCase().contains(searchTerm) ||
                    notification.getType().toString().toLowerCase().contains(searchTerm);
                
                if (!matches) {
                    // Check recipient name
                    if (notification.getRecipientType() == Notification.RecipientType.PATIENT) {
                        Patient patient = patientDAO.getPatientById(notification.getRecipientId());
                        if (patient != null && patient.getFullName().toLowerCase().contains(searchTerm)) {
                            matches = true;
                        }
                    } else {
                        Doctor doctor = doctorDAO.getDoctorById(notification.getRecipientId());
                        if (doctor != null && doctor.getFullName().toLowerCase().contains(searchTerm)) {
                            matches = true;
                        }
                    }
                    
                    if (!matches) continue;
                }
            }
            
            filtered.add(notification);
        }
        
        displayNotifications(filtered);
    }
    
    private void loadSelectedNotification() {
        int selectedRow = notificationTable.getSelectedRow();
        if (selectedRow < 0) {
            messageArea.setText("");
            return;
        }
        
        // Get the notification from filtered list
        String filterType = (String) filterTypeCombo.getSelectedItem();
        String searchTerm = searchField.getText().trim().toLowerCase();
        
        List<Notification> currentList = allNotifications;
        if (!"All".equals(filterType) || !searchTerm.isEmpty()) {
            currentList = new java.util.ArrayList<>();
            for (Notification notification : allNotifications) {
                if (!"All".equals(filterType) && 
                    !notification.getRecipientType().toString().equals(filterType)) {
                    continue;
                }
                if (!searchTerm.isEmpty() && 
                    !notification.getMessage().toLowerCase().contains(searchTerm) &&
                    !notification.getRecipientId().toLowerCase().contains(searchTerm)) {
                    continue;
                }
                currentList.add(notification);
            }
        }
        
        if (selectedRow < currentList.size()) {
            Notification notification = currentList.get(selectedRow);
            messageArea.setText(notification.getMessage());
        }
    }
    
    private void markAsRead() {
        int selectedRow = notificationTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a notification.", "Warning", 
                                        JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get notification ID from the filtered list
        String filterType = (String) filterTypeCombo.getSelectedItem();
        String searchTerm = searchField.getText().trim().toLowerCase();
        
        List<Notification> currentList = allNotifications;
        if (!"All".equals(filterType) || !searchTerm.isEmpty()) {
            currentList = new java.util.ArrayList<>();
            for (Notification notification : allNotifications) {
                if (!"All".equals(filterType) && 
                    !notification.getRecipientType().toString().equals(filterType)) {
                    continue;
                }
                if (!searchTerm.isEmpty() && 
                    !notification.getMessage().toLowerCase().contains(searchTerm) &&
                    !notification.getRecipientId().toLowerCase().contains(searchTerm)) {
                    continue;
                }
                currentList.add(notification);
            }
        }
        
        if (selectedRow < currentList.size()) {
            Notification notification = currentList.get(selectedRow);
            notificationDAO.markAsRead(notification.getNotificationId());
            JOptionPane.showMessageDialog(this, "Notification marked as read.", "Success", 
                                        JOptionPane.INFORMATION_MESSAGE);
            loadAllNotifications();
        }
    }
    
    private void markAllAsRead() {
        if (allNotifications == null || allNotifications.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No notifications to mark as read.", "Info", 
                                        JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int markedCount = 0;
        for (Notification notification : allNotifications) {
            if (!notification.isRead()) {
                notificationDAO.markAsRead(notification.getNotificationId());
                markedCount++;
            }
        }
        
        if (markedCount > 0) {
            JOptionPane.showMessageDialog(this, 
                String.format("Marked %d notification(s) as read.", markedCount),
                "Success", JOptionPane.INFORMATION_MESSAGE);
            loadAllNotifications();
        } else {
            JOptionPane.showMessageDialog(this, 
                "All notifications are already read.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
