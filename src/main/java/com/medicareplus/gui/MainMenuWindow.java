package com.medicareplus.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.medicareplus.dao.AppointmentDAO;
import com.medicareplus.dao.DoctorDAO;
import com.medicareplus.dao.NotificationDAO;
import com.medicareplus.dao.PatientDAO;
import com.medicareplus.dao.UserDAO;
import com.medicareplus.model.User;

public class MainMenuWindow extends JFrame {
    private JButton patientButton;
    private JButton doctorButton;
    private JButton adminButton;
    
    // Shared DAO instances - all components use the same instances
    private static UserDAO userDAO = new UserDAO();
    private static PatientDAO patientDAO = new PatientDAO();
    private static DoctorDAO doctorDAO = new DoctorDAO();
    private static AppointmentDAO appointmentDAO = new AppointmentDAO();
    private static NotificationDAO notificationDAO = new NotificationDAO();
    
    public MainMenuWindow() {
        initializeComponents();
        layoutComponents();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("MediCare Plus - Patient Management System");
        setSize(900, 600); // Larger size to better display background image
        setLocationRelativeTo(null);
        setResizable(true); // Allow resizing to see background better
    }
    
    // Getter methods for shared DAOs
    public static UserDAO getUserDAO() {
        return userDAO;
    }
    
    public static PatientDAO getPatientDAO() {
        return patientDAO;
    }
    
    public static DoctorDAO getDoctorDAO() {
        return doctorDAO;
    }
    
    public static AppointmentDAO getAppointmentDAO() {
        return appointmentDAO;
    }
    
    public static NotificationDAO getNotificationDAO() {
        return notificationDAO;
    }
    
    private void initializeComponents() {
        patientButton = new JButton("Patient");
        patientButton.setFont(new Font("Arial", Font.BOLD, 18));
        patientButton.setPreferredSize(new Dimension(200, 60));
        patientButton.addActionListener(e -> openPatientLogin());
        
        doctorButton = new JButton("Doctor");
        doctorButton.setFont(new Font("Arial", Font.BOLD, 18));
        doctorButton.setPreferredSize(new Dimension(200, 60));
        doctorButton.addActionListener(e -> openDoctorLogin());
        
        adminButton = new JButton("Admin");
        adminButton.setFont(new Font("Arial", Font.BOLD, 18));
        adminButton.setPreferredSize(new Dimension(200, 60));
        adminButton.addActionListener(e -> openAdminLogin());
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Create background panel with image
        // Try multiple possible image locations in order
        String[] possiblePaths = {
            "images/Hospital-Management-System.jpg",  // Your existing image
            "Hospital-Management-System.jpg",          // In root
            "medical_background.jpg",                  // Standard name in root
            "images/medical_background.jpg",          // Standard name in images folder
            "resources/medical_background.jpg"        // Standard name in resources folder
        };
        BackgroundPanel backgroundPanel = new BackgroundPanel(possiblePaths);
        backgroundPanel.setLayout(new BorderLayout());
        
        // Header with semi-transparent background
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false); // Transparent to show background
        headerPanel.setPreferredSize(new Dimension(0, 80));
        JLabel titleLabel = new JLabel("MediCare Plus");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(70, 130, 180)); // Dark blue text
        headerPanel.add(titleLabel);
        
        // Center panel with buttons (transparent background)
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false); // Transparent to show background
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        
        JLabel welcomeLabel = new JLabel("Welcome to MediCare Plus");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(new Color(70, 130, 180)); // Dark blue text
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        centerPanel.add(welcomeLabel, gbc);
        
        JLabel selectLabel = new JLabel("Please select your role:");
        selectLabel.setFont(new Font("Arial", Font.BOLD, 16));
        selectLabel.setForeground(new Color(50, 100, 150)); // Medium blue text
        gbc.gridy = 1;
        centerPanel.add(selectLabel, gbc);
        
        // Style buttons with better appearance
        styleButton(patientButton);
        styleButton(doctorButton);
        styleButton(adminButton);
        
        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        centerPanel.add(patientButton, gbc);
        
        gbc.gridx = 1;
        centerPanel.add(doctorButton, gbc);
        
        gbc.gridx = 2;
        centerPanel.add(adminButton, gbc);
        
        // Add panels to background panel
        backgroundPanel.add(headerPanel, BorderLayout.NORTH);
        backgroundPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Add background panel to main window
        add(backgroundPanel, BorderLayout.CENTER);
    }
    
    private void styleButton(JButton button) {
        button.setBackground(new Color(70, 130, 180)); // Steel blue
        button.setForeground(Color.BLACK); // Black text color
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setOpaque(true);
        button.setBorder(javax.swing.BorderFactory.createRaisedBevelBorder());
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 150, 200)); // Lighter blue on hover
                button.setForeground(Color.BLACK); // Keep black text on hover
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 130, 180)); // Original color
                button.setForeground(Color.BLACK); // Keep black text
            }
        });
    }
    
    private void openPatientLogin() {
        LoginPanel loginPanel = new LoginPanel(User.UserType.PATIENT, this, 
                                              userDAO, patientDAO, doctorDAO, 
                                              appointmentDAO, notificationDAO);
        loginPanel.setVisible(true);
        this.setVisible(false);
    }
    
    private void openDoctorLogin() {
        LoginPanel loginPanel = new LoginPanel(User.UserType.DOCTOR, this,
                                              userDAO, patientDAO, doctorDAO,
                                              appointmentDAO, notificationDAO);
        loginPanel.setVisible(true);
        this.setVisible(false);
    }
    
    private void openAdminLogin() {
        LoginPanel loginPanel = new LoginPanel(User.UserType.ADMIN, this,
                                              userDAO, patientDAO, doctorDAO,
                                              appointmentDAO, notificationDAO);
        loginPanel.setVisible(true);
        this.setVisible(false);
    }
    
    public void returnToMainMenu() {
        this.setVisible(true);
    }
}

