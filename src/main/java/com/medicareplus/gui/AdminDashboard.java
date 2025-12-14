package com.medicareplus.gui;

import com.medicareplus.dao.*;
import com.medicareplus.service.AppointmentService;
import com.medicareplus.service.NotificationService;
import com.medicareplus.service.ReportService;
import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private AppointmentDAO appointmentDAO;
    private NotificationDAO notificationDAO;
    private UserDAO userDAO;
    private AppointmentService appointmentService;
    private NotificationService notificationService;
    private ReportService reportService;
    private LoginPanel loginPanel;
    
    private JTabbedPane tabbedPane;
    
    public AdminDashboard(PatientDAO patientDAO, DoctorDAO doctorDAO,
                         AppointmentDAO appointmentDAO, NotificationDAO notificationDAO,
                         UserDAO userDAO, LoginPanel loginPanel) {
        this.patientDAO = patientDAO;
        this.doctorDAO = doctorDAO;
        this.appointmentDAO = appointmentDAO;
        this.notificationDAO = notificationDAO;
        this.userDAO = userDAO;
        this.loginPanel = loginPanel;
        
        initializeServices();
        initializeGUI();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Admin Dashboard - MediCare Plus");
        setSize(1200, 800);
        setLocationRelativeTo(null);
    }
    
    private void initializeServices() {
        notificationService = new NotificationService(notificationDAO, patientDAO, 
                                                     doctorDAO, appointmentDAO);
        appointmentService = new AppointmentService(appointmentDAO, doctorDAO, 
                                                   patientDAO, notificationService);
        reportService = new ReportService(appointmentDAO, doctorDAO, patientDAO);
    }
    
    private void initializeGUI() {
        setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setPreferredSize(new Dimension(0, 60));
        
        JLabel titleLabel = new JLabel("Admin Dashboard - MediCare Plus");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            this.setVisible(false);
            loginPanel.returnToLogin();
        });
        headerPanel.add(logoutButton, BorderLayout.EAST);
        
        // Tabbed pane
        tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("Patients", new PatientManagementPanel(patientDAO, userDAO));
        tabbedPane.addTab("Doctors", new DoctorManagementPanel(doctorDAO, userDAO));
        tabbedPane.addTab("Appointments", new AppointmentPanel(appointmentService, patientDAO, 
                                                               doctorDAO, appointmentDAO));
        tabbedPane.addTab("Reports", new ReportsPanel(reportService, doctorDAO));
        tabbedPane.addTab("Notifications", new NotificationsPanel(notificationDAO, patientDAO, doctorDAO));
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
}

