package com.medicareplus.model;

/**
 * User model for authentication
 */
public class User {
    public enum UserType {
        PATIENT, DOCTOR, ADMIN
    }
    
    private String userId;
    private String email;
    private String password;
    private UserType userType;
    private String associatedId; // Patient ID, Doctor ID, or null for admin
    
    public User() {
    }
    
    public User(String userId, String email, String password, UserType userType, String associatedId) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.userType = userType;
        this.associatedId = associatedId;
    }
    
    // Getters and Setters
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public UserType getUserType() {
        return userType;
    }
    
    public void setUserType(UserType userType) {
        this.userType = userType;
    }
    
    public String getAssociatedId() {
        return associatedId;
    }
    
    public void setAssociatedId(String associatedId) {
        this.associatedId = associatedId;
    }
}

