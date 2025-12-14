package com.medicareplus.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import com.medicareplus.dao.AppointmentDAO;
import com.medicareplus.dao.DoctorDAO;
import com.medicareplus.dao.NotificationDAO;
import com.medicareplus.dao.PatientDAO;
import com.medicareplus.dao.UserDAO;
import com.medicareplus.model.Doctor;
import com.medicareplus.model.User;

public class LoginPanel extends JFrame {
    private User.UserType userType;
    private MainMenuWindow mainMenu;
    private UserDAO userDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private AppointmentDAO appointmentDAO;
    private NotificationDAO notificationDAO;
    
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton backButton;
    
    public LoginPanel(User.UserType userType, MainMenuWindow mainMenu,
                     UserDAO userDAO, PatientDAO patientDAO, DoctorDAO doctorDAO,
                     AppointmentDAO appointmentDAO, NotificationDAO notificationDAO) {
        this.userType = userType;
        this.mainMenu = mainMenu;
        this.userDAO = userDAO;
        this.patientDAO = patientDAO;
        this.doctorDAO = doctorDAO;
        this.appointmentDAO = appointmentDAO;
        this.notificationDAO = notificationDAO;
        
        initializeComponents();
        layoutComponents();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Login - " + userType.toString());
        setSize(450, 350);
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void initializeComponents() {
        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setPreferredSize(new Dimension(150, 35));
        loginButton.addActionListener(e -> handleLogin());
        
        backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.PLAIN, 12));
        backButton.addActionListener(e -> {
            this.setVisible(false);
            mainMenu.returnToMainMenu();
        });
        
        // Allow Enter key to trigger login
        passwordField.addActionListener(e -> handleLogin());
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setPreferredSize(new Dimension(0, 60));
        JLabel titleLabel = new JLabel(userType.toString() + " Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        // Center panel with form
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Email
        gbc.gridx = 0; gbc.gridy = row;
        centerPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(emailField, gbc);
        row++;
        
        // Password
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        centerPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(passwordField, gbc);
        row++;
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.add(loginButton);
        buttonPanel.add(backButton);
        buttonPanel.setBackground(Color.WHITE);
        centerPanel.add(buttonPanel, gbc);
        
        // Info label
        row++;
        gbc.gridy = row;
        gbc.insets = new Insets(20, 15, 15, 15);
        JLabel infoLabel = null;
        if (userType == User.UserType.ADMIN) {
            infoLabel = new JLabel("<html><center>Default Admin:<br>admin@medicareplus.com / admin123</center></html>");
        } else if (userType == User.UserType.PATIENT) {
            infoLabel = new JLabel("<html><center>Patient accounts are created automatically<br>when admin adds a patient with email.<br>Default password: patient123</center></html>");
        } else if (userType == User.UserType.DOCTOR) {
            infoLabel = new JLabel("<html><center>Doctor accounts are created automatically<br>when admin adds a doctor with email.<br>Default password: doctor123</center></html>");
        }
        if (infoLabel != null) {
            infoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
            infoLabel.setForeground(Color.GRAY);
            centerPanel.add(infoLabel, gbc);
        }
        
        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }
    
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.", 
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // For doctor login, check doctors table first
        if (userType == User.UserType.DOCTOR) {
            Doctor doctor = doctorDAO.getDoctorByEmail(email);
            
            if (doctor != null) {
                // Doctor exists in doctors table
                // Check if user account exists, if not create one
                User existingUser = userDAO.getUserByEmail(email);
                
                if (existingUser == null) {
                    // Create user account automatically with the entered password
                    try {
                        userDAO.createUserForDoctor(doctor.getDoctorId(), email, password);
                        JOptionPane.showMessageDialog(this, 
                            "Login account created successfully!\nYou can now log in.", 
                            "Account Created", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(this, 
                            "Error creating login account: " + e.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
                        passwordField.setText("");
                        return;
                    }
                } else {
                    // User account exists, check if it's a doctor account
                    if (existingUser.getUserType() != User.UserType.DOCTOR) {
                        JOptionPane.showMessageDialog(this, 
                            "This email is registered as " + existingUser.getUserType() + 
                            ", not DOCTOR.\nPlease use the correct login page.", 
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                        passwordField.setText("");
                        return;
                    }
                }
            } else {
                // Doctor not found in doctors table
                JOptionPane.showMessageDialog(this, 
                    "No doctor found with this email address.\n\n" +
                    "Please ensure you are registered as a doctor in the system.", 
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                return;
            }
        }
        
        // First check if user exists by email
        User userByEmail = userDAO.getUserByEmail(email);
        
        if (userByEmail == null) {
            JOptionPane.showMessageDialog(this, 
                "No account found with this email address.\n\n" +
                "For doctors: Please ensure the admin has created your account with an email address.", 
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }
        
        // Check if user type matches
        if (userByEmail.getUserType() != userType) {
            String expectedType = userType.toString();
            String actualType = userByEmail.getUserType().toString();
            JOptionPane.showMessageDialog(this, 
                String.format("This account is registered as %s, not %s.\n\n" +
                            "Please use the correct login page for %s accounts.", 
                            actualType, expectedType, actualType),
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }
        
        // Now authenticate with password
        User user = userDAO.authenticate(email, password);
        
        if (user == null) {
            JOptionPane.showMessageDialog(this, 
                "Invalid password.\n\n" +
                "Please check your password and try again.", 
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }
        
        // Successful login
        this.setVisible(false);
        
        if (userType == User.UserType.PATIENT) {
            openPatientDashboard(user);
        } else if (userType == User.UserType.ADMIN) {
            openAdminDashboard();
        } else if (userType == User.UserType.DOCTOR) {
            openDoctorDashboard(user);
        }
    }
    
    private void openPatientDashboard(User user) {
        PatientDashboard dashboard = new PatientDashboard(user, patientDAO, doctorDAO, 
                                                         appointmentDAO, notificationDAO, this);
        dashboard.setVisible(true);
    }
    
    private void openAdminDashboard() {
        AdminDashboard dashboard = new AdminDashboard(patientDAO, doctorDAO, appointmentDAO, 
                                                     notificationDAO, userDAO, this);
        dashboard.setVisible(true);
    }
    
    private void openDoctorDashboard(User user) {
        DoctorDashboard dashboard = new DoctorDashboard(user, patientDAO, doctorDAO, 
                                                       appointmentDAO, notificationDAO, this);
        dashboard.setVisible(true);
    }
    
    public void returnToLogin() {
        emailField.setText("");
        passwordField.setText("");
        this.setVisible(true);
    }
}

