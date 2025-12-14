package com.medicareplus.service;

import com.medicareplus.dao.*;
import com.medicareplus.model.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Service class for appointment management and doctor assignment logic
 */
public class AppointmentService {
    private AppointmentDAO appointmentDAO;
    private DoctorDAO doctorDAO;
    private PatientDAO patientDAO;
    private NotificationService notificationService;
    
    public AppointmentService(AppointmentDAO appointmentDAO, DoctorDAO doctorDAO,
                             PatientDAO patientDAO, NotificationService notificationService) {
        this.appointmentDAO = appointmentDAO;
        this.doctorDAO = doctorDAO;
        this.patientDAO = patientDAO;
        this.notificationService = notificationService;
    }
    
    public String scheduleAppointment(String patientId, String doctorId, 
                                      LocalDate date, LocalTime time, String reason, boolean isUrgent) {
        // Check if doctor exists
        Doctor doctor = doctorDAO.getDoctorById(doctorId);
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor not found");
        }
        
        // Check if patient exists
        Patient patient = patientDAO.getPatientById(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found");
        }
        
        // Check if doctor is available
        if (!doctor.isAvailable()) {
            throw new IllegalStateException("Doctor is not available");
        }
        
        // Check if time slot is available
        int duration = doctor.getConsultationDuration();
        if (!appointmentDAO.isTimeSlotAvailable(doctorId, date, time, duration)) {
            throw new IllegalStateException("Time slot is not available");
        }
        
        // Create appointment
        Appointment appointment = new Appointment();
        appointment.setPatientId(patientId);
        appointment.setDoctorId(doctorId);
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(time);
        appointment.setReason(reason);
        appointment.setUrgent(isUrgent);
        appointment.setStatus(Appointment.Status.SCHEDULED);
        
        String appointmentId = appointmentDAO.addAppointment(appointment);
        
        // Send notifications
        notificationService.sendAppointmentScheduledNotification(patientId, doctorId, appointmentId);
        
        return appointmentId;
    }
    
    public String assignDoctorToPatient(String patientId, String specialty, 
                                       LocalDate preferredDate, LocalTime preferredTime,
                                       String reason, boolean isUrgent) {
        // Find available doctors with the required specialty
        List<Doctor> doctors = doctorDAO.getDoctorsBySpecialty(specialty);
        
        if (doctors.isEmpty()) {
            throw new IllegalStateException("No doctors available with specialty: " + specialty);
        }
        
        // Try to find an available doctor at the preferred time
        Doctor assignedDoctor = null;
        LocalTime actualTime = preferredTime;
        
        for (Doctor doctor : doctors) {
            if (!doctor.isAvailable()) continue;
            
            // Check if doctor works on the preferred day
            String dayOfWeek = preferredDate.getDayOfWeek().toString();
            if (!doctor.getWorkingDays().contains(dayOfWeek)) {
                continue;
            }
            
            // Check if preferred time is within working hours
            if (preferredTime.isBefore(doctor.getStartTime()) || 
                preferredTime.isAfter(doctor.getEndTime())) {
                continue;
            }
            
            // Check if time slot is available
            if (appointmentDAO.isTimeSlotAvailable(doctor.getDoctorId(), preferredDate, preferredTime, 
                                                   doctor.getConsultationDuration())) {
                assignedDoctor = doctor;
                actualTime = preferredTime;
                break;
            }
        }
        
        // If preferred time not available, find next available slot
        if (assignedDoctor == null) {
            for (Doctor doctor : doctors) {
                if (!doctor.isAvailable()) continue;
                
                String dayOfWeek = preferredDate.getDayOfWeek().toString();
                if (!doctor.getWorkingDays().contains(dayOfWeek)) {
                    continue;
                }
                
                // Try to find next available slot
                LocalTime start = doctor.getStartTime();
                LocalTime end = doctor.getEndTime();
                LocalTime current = start;
                
                while (current.isBefore(end)) {
                    if (appointmentDAO.isTimeSlotAvailable(doctor.getDoctorId(), preferredDate, 
                                                          current, doctor.getConsultationDuration())) {
                        assignedDoctor = doctor;
                        actualTime = current;
                        break;
                    }
                    current = current.plusMinutes(doctor.getConsultationDuration());
                }
                
                if (assignedDoctor != null) break;
            }
        }
        
        if (assignedDoctor == null) {
            throw new IllegalStateException("No available doctors found for the requested time");
        }
        
        // Schedule the appointment
        return scheduleAppointment(patientId, assignedDoctor.getDoctorId(), 
                                 preferredDate, actualTime, reason, isUrgent);
    }
    
    public boolean updateAppointmentStatus(String appointmentId, Appointment.Status newStatus) {
        Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
        if (appointment == null) {
            return false;
        }
        
        Appointment.Status oldStatus = appointment.getStatus();
        appointment.setStatus(newStatus);
        appointmentDAO.updateAppointment(appointment);
        
        // Send notifications based on status change
        if (newStatus == Appointment.Status.CANCELED) {
            notificationService.sendAppointmentCanceledNotification(
                appointment.getPatientId(), appointment.getDoctorId(), appointmentId);
        } else if (newStatus == Appointment.Status.DELAYED) {
            notificationService.sendAppointmentDelayedNotification(
                appointment.getPatientId(), appointment.getDoctorId(), appointmentId);
        }
        
        return true;
    }
    
    public boolean rescheduleAppointment(String appointmentId, LocalDate newDate, LocalTime newTime) {
        Appointment appointment = appointmentDAO.getAppointmentById(appointmentId);
        if (appointment == null) {
            return false;
        }
        
        Doctor doctor = doctorDAO.getDoctorById(appointment.getDoctorId());
        if (doctor == null) {
            return false;
        }
        
        // Check if new time slot is available
        if (!appointmentDAO.isTimeSlotAvailable(appointment.getDoctorId(), newDate, newTime,
                                                doctor.getConsultationDuration())) {
            return false;
        }
        
        appointment.setAppointmentDate(newDate);
        appointment.setAppointmentTime(newTime);
        appointmentDAO.updateAppointment(appointment);
        
        // Send notification
        notificationService.sendAppointmentRescheduledNotification(
            appointment.getPatientId(), appointment.getDoctorId(), appointmentId);
        
        return true;
    }
    
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return appointmentDAO.getAppointmentsByPatient(patientId);
    }
    
    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        return appointmentDAO.getAppointmentsByDoctor(doctorId);
    }
    
    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        return appointmentDAO.getAppointmentsByDate(date);
    }
}

