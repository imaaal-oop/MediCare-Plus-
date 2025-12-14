package com.medicareplus.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Doctor model class representing a doctor in the MediCare Plus system
 */
public class Doctor {
    private String doctorId;
    private String firstName;
    private String lastName;
    private String specialty;
    private String phoneNumber;
    private String email;
    private String branch;
    private LocalTime startTime;
    private LocalTime endTime;
    private List<String> workingDays; // e.g., ["Monday", "Tuesday", "Wednesday"]
    private int consultationDuration; // in minutes
    private boolean isAvailable;
    
    public Doctor() {
        this.workingDays = new ArrayList<>();
        this.consultationDuration = 30; // default 30 minutes
        this.isAvailable = true;
    }
    
    public Doctor(String doctorId, String firstName, String lastName, String specialty,
                  String phoneNumber, String email, String branch) {
        this();
        this.doctorId = doctorId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialty = specialty;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.branch = branch;
    }
    
    // Getters and Setters
    public String getDoctorId() {
        return doctorId;
    }
    
    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public String getSpecialty() {
        return specialty;
    }
    
    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getBranch() {
        return branch;
    }
    
    public void setBranch(String branch) {
        this.branch = branch;
    }
    
    public LocalTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
    
    public List<String> getWorkingDays() {
        return workingDays;
    }
    
    public void setWorkingDays(List<String> workingDays) {
        this.workingDays = workingDays;
    }
    
    public int getConsultationDuration() {
        return consultationDuration;
    }
    
    public void setConsultationDuration(int consultationDuration) {
        this.consultationDuration = consultationDuration;
    }
    
    public boolean isAvailable() {
        return isAvailable;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    
    @Override
    public String toString() {
        return getFullName() + " - " + specialty + " (ID: " + doctorId + ")";
    }
}

