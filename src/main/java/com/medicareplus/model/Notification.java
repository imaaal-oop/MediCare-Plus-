package com.medicareplus.model;

import java.time.LocalDateTime;

/**
 * Notification model class for patient and doctor notifications
 */
public class Notification {
    public enum Type {
        APPOINTMENT_SCHEDULED,
        APPOINTMENT_CANCELED,
        APPOINTMENT_RESCHEDULED,
        APPOINTMENT_REMINDER,
        APPOINTMENT_DELAYED,
        NEW_APPOINTMENT,
        SCHEDULE_CHANGE
    }
    
    public enum RecipientType {
        PATIENT, DOCTOR
    }
    
    private String notificationId;
    private String recipientId; // Patient ID or Doctor ID
    private RecipientType recipientType;
    private Type type;
    private String message;
    private LocalDateTime createdAt;
    private boolean isRead;
    private String relatedAppointmentId;
    
    public Notification() {
        this.createdAt = LocalDateTime.now();
        this.isRead = false;
    }
    
    public Notification(String notificationId, String recipientId, RecipientType recipientType,
                       Type type, String message) {
        this();
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.recipientType = recipientType;
        this.type = type;
        this.message = message;
    }
    
    // Getters and Setters
    public String getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }
    
    public String getRecipientId() {
        return recipientId;
    }
    
    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }
    
    public RecipientType getRecipientType() {
        return recipientType;
    }
    
    public void setRecipientType(RecipientType recipientType) {
        this.recipientType = recipientType;
    }
    
    public Type getType() {
        return type;
    }
    
    public void setType(Type type) {
        this.type = type;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public boolean isRead() {
        return isRead;
    }
    
    public void setRead(boolean read) {
        isRead = read;
    }
    
    public String getRelatedAppointmentId() {
        return relatedAppointmentId;
    }
    
    public void setRelatedAppointmentId(String relatedAppointmentId) {
        this.relatedAppointmentId = relatedAppointmentId;
    }
    
    @Override
    public String toString() {
        return "[" + type + "] " + message + " (" + (isRead ? "Read" : "Unread") + ")";
    }
}

