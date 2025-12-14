package com.medicareplus.service;

import com.medicareplus.dao.*;
import com.medicareplus.model.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Service class for managing notifications
 */
public class NotificationService {
    private NotificationDAO notificationDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private AppointmentDAO appointmentDAO;
    
    public NotificationService(NotificationDAO notificationDAO, PatientDAO patientDAO,
                              DoctorDAO doctorDAO, AppointmentDAO appointmentDAO) {
        this.notificationDAO = notificationDAO;
        this.patientDAO = patientDAO;
        this.doctorDAO = doctorDAO;
        this.appointmentDAO = appointmentDAO;
    }
    
    public void sendAppointmentScheduledNotification(String patientId, String doctorId, 
                                                    String appointmentId) {
        Patient patient = patientDAO.getPatientById(patientId);
        Doctor doctor = doctorDAO.getDoctorById(doctorId);
        Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
        
        if (patient == null || doctor == null || appointment == null) return;
        
        // Notify patient
        String patientMessage = String.format(
            "Your appointment with Dr. %s has been scheduled for %s at %s.",
            doctor.getFullName(),
            appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
            appointment.getAppointmentTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
        );
        
        Notification patientNotification = new Notification();
        patientNotification.setRecipientId(patientId);
        patientNotification.setRecipientType(Notification.RecipientType.PATIENT);
        patientNotification.setType(Notification.Type.APPOINTMENT_SCHEDULED);
        patientNotification.setMessage(patientMessage);
        patientNotification.setRelatedAppointmentId(appointmentId);
        notificationDAO.addNotification(patientNotification);
        
        // Notify doctor
        String doctorMessage = String.format(
            "New appointment scheduled: Patient %s on %s at %s.",
            patient.getFullName(),
            appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
            appointment.getAppointmentTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
        );
        
        Notification doctorNotification = new Notification();
        doctorNotification.setRecipientId(doctorId);
        doctorNotification.setRecipientType(Notification.RecipientType.DOCTOR);
        doctorNotification.setType(Notification.Type.NEW_APPOINTMENT);
        doctorNotification.setMessage(doctorMessage);
        doctorNotification.setRelatedAppointmentId(appointmentId);
        notificationDAO.addNotification(doctorNotification);
    }
    
    public void sendAppointmentCanceledNotification(String patientId, String doctorId, 
                                                    String appointmentId) {
        Patient patient = patientDAO.getPatientById(patientId);
        Doctor doctor = doctorDAO.getDoctorById(doctorId);
        Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
        
        if (patient == null || doctor == null || appointment == null) return;
        
        // Notify patient
        String patientMessage = String.format(
            "Your appointment with Dr. %s on %s has been canceled.",
            doctor.getFullName(),
            appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
        );
        
        Notification patientNotification = new Notification();
        patientNotification.setRecipientId(patientId);
        patientNotification.setRecipientType(Notification.RecipientType.PATIENT);
        patientNotification.setType(Notification.Type.APPOINTMENT_CANCELED);
        patientNotification.setMessage(patientMessage);
        patientNotification.setRelatedAppointmentId(appointmentId);
        notificationDAO.addNotification(patientNotification);
        
        // Notify doctor
        String doctorMessage = String.format(
            "Appointment canceled: Patient %s on %s.",
            patient.getFullName(),
            appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
        );
        
        Notification doctorNotification = new Notification();
        doctorNotification.setRecipientId(doctorId);
        doctorNotification.setRecipientType(Notification.RecipientType.DOCTOR);
        doctorNotification.setType(Notification.Type.APPOINTMENT_CANCELED);
        doctorNotification.setMessage(doctorMessage);
        doctorNotification.setRelatedAppointmentId(appointmentId);
        notificationDAO.addNotification(doctorNotification);
    }
    
    public void sendAppointmentRescheduledNotification(String patientId, String doctorId, 
                                                      String appointmentId) {
        Patient patient = patientDAO.getPatientById(patientId);
        Doctor doctor = doctorDAO.getDoctorById(doctorId);
        Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
        
        if (patient == null || doctor == null || appointment == null) return;
        
        // Notify patient
        String patientMessage = String.format(
            "Your appointment with Dr. %s has been rescheduled to %s at %s.",
            doctor.getFullName(),
            appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
            appointment.getAppointmentTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
        );
        
        Notification patientNotification = new Notification();
        patientNotification.setRecipientId(patientId);
        patientNotification.setRecipientType(Notification.RecipientType.PATIENT);
        patientNotification.setType(Notification.Type.APPOINTMENT_RESCHEDULED);
        patientNotification.setMessage(patientMessage);
        patientNotification.setRelatedAppointmentId(appointmentId);
        notificationDAO.addNotification(patientNotification);
        
        // Notify doctor
        String doctorMessage = String.format(
            "Appointment rescheduled: Patient %s on %s at %s.",
            patient.getFullName(),
            appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
            appointment.getAppointmentTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
        );
        
        Notification doctorNotification = new Notification();
        doctorNotification.setRecipientId(doctorId);
        doctorNotification.setRecipientType(Notification.RecipientType.DOCTOR);
        doctorNotification.setType(Notification.Type.SCHEDULE_CHANGE);
        doctorNotification.setMessage(doctorMessage);
        doctorNotification.setRelatedAppointmentId(appointmentId);
        notificationDAO.addNotification(doctorNotification);
    }
    
    public void sendAppointmentDelayedNotification(String patientId, String doctorId, 
                                                   String appointmentId) {
        Patient patient = patientDAO.getPatientById(patientId);
        Doctor doctor = doctorDAO.getDoctorById(doctorId);
        Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
        
        if (patient == null || doctor == null || appointment == null) return;
        
        // Notify patient
        String patientMessage = String.format(
            "Your appointment with Dr. %s on %s has been delayed. We apologize for the inconvenience.",
            doctor.getFullName(),
            appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
        );
        
        Notification patientNotification = new Notification();
        patientNotification.setRecipientId(patientId);
        patientNotification.setRecipientType(Notification.RecipientType.PATIENT);
        patientNotification.setType(Notification.Type.APPOINTMENT_DELAYED);
        patientNotification.setMessage(patientMessage);
        patientNotification.setRelatedAppointmentId(appointmentId);
        notificationDAO.addNotification(patientNotification);
    }
    
    public void sendAppointmentReminder(String patientId, String doctorId, String appointmentId) {
        Patient patient = patientDAO.getPatientById(patientId);
        Doctor doctor = doctorDAO.getDoctorById(doctorId);
        Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
        
        if (patient == null || doctor == null || appointment == null) return;
        
        String message = String.format(
            "Reminder: You have an appointment with Dr. %s tomorrow at %s.",
            doctor.getFullName(),
            appointment.getAppointmentTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
        );
        
        Notification notification = new Notification();
        notification.setRecipientId(patientId);
        notification.setRecipientType(Notification.RecipientType.PATIENT);
        notification.setType(Notification.Type.APPOINTMENT_REMINDER);
        notification.setMessage(message);
        notification.setRelatedAppointmentId(appointmentId);
        notificationDAO.addNotification(notification);
    }
}

