package com.medicareplus.service;

import com.medicareplus.dao.*;
import com.medicareplus.model.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

/**
 * Service class for generating monthly reports
 */
public class ReportService {
    private AppointmentDAO appointmentDAO;
    private DoctorDAO doctorDAO;
    private PatientDAO patientDAO;
    
    public ReportService(AppointmentDAO appointmentDAO, DoctorDAO doctorDAO, PatientDAO patientDAO) {
        this.appointmentDAO = appointmentDAO;
        this.doctorDAO = doctorDAO;
        this.patientDAO = patientDAO;
    }
    
    public MonthlyReport generateMonthlyReport(YearMonth yearMonth) {
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        
        List<Appointment> appointments = appointmentDAO.getAppointmentsByDateRange(startDate, endDate);
        
        MonthlyReport report = new MonthlyReport();
        report.setYearMonth(yearMonth);
        report.setTotalAppointments(appointments.size());
        
        // Count by status
        Map<Appointment.Status, Integer> statusCount = new HashMap<>();
        for (Appointment apt : appointments) {
            statusCount.put(apt.getStatus(), 
                           statusCount.getOrDefault(apt.getStatus(), 0) + 1);
        }
        report.setStatusBreakdown(statusCount);
        
        // Doctor performance
        Map<String, DoctorStats> doctorStats = new HashMap<>();
        for (Appointment apt : appointments) {
            String doctorId = apt.getDoctorId();
            DoctorStats stats = doctorStats.getOrDefault(doctorId, new DoctorStats());
            stats.setDoctorId(doctorId);
            stats.setTotalAppointments(stats.getTotalAppointments() + 1);
            
            if (apt.getStatus() == Appointment.Status.COMPLETED) {
                stats.setCompletedAppointments(stats.getCompletedAppointments() + 1);
            } else if (apt.getStatus() == Appointment.Status.CANCELED) {
                stats.setCanceledAppointments(stats.getCanceledAppointments() + 1);
            }
            
            doctorStats.put(doctorId, stats);
        }
        report.setDoctorPerformance(doctorStats);
        
        // Patient visits
        Map<String, Integer> patientVisits = new HashMap<>();
        for (Appointment apt : appointments) {
            patientVisits.put(apt.getPatientId(), 
                            patientVisits.getOrDefault(apt.getPatientId(), 0) + 1);
        }
        report.setPatientVisits(patientVisits);
        
        // Unique patients
        report.setUniquePatients(patientVisits.size());
        
        return report;
    }
    
    public static class MonthlyReport {
        private YearMonth yearMonth;
        private int totalAppointments;
        private int uniquePatients;
        private Map<Appointment.Status, Integer> statusBreakdown;
        private Map<String, DoctorStats> doctorPerformance;
        private Map<String, Integer> patientVisits;
        
        // Getters and Setters
        public YearMonth getYearMonth() { return yearMonth; }
        public void setYearMonth(YearMonth yearMonth) { this.yearMonth = yearMonth; }
        
        public int getTotalAppointments() { return totalAppointments; }
        public void setTotalAppointments(int totalAppointments) { this.totalAppointments = totalAppointments; }
        
        public int getUniquePatients() { return uniquePatients; }
        public void setUniquePatients(int uniquePatients) { this.uniquePatients = uniquePatients; }
        
        public Map<Appointment.Status, Integer> getStatusBreakdown() { return statusBreakdown; }
        public void setStatusBreakdown(Map<Appointment.Status, Integer> statusBreakdown) { 
            this.statusBreakdown = statusBreakdown; 
        }
        
        public Map<String, DoctorStats> getDoctorPerformance() { return doctorPerformance; }
        public void setDoctorPerformance(Map<String, DoctorStats> doctorPerformance) { 
            this.doctorPerformance = doctorPerformance; 
        }
        
        public Map<String, Integer> getPatientVisits() { return patientVisits; }
        public void setPatientVisits(Map<String, Integer> patientVisits) { this.patientVisits = patientVisits; }
    }
    
    public static class DoctorStats {
        private String doctorId;
        private int totalAppointments;
        private int completedAppointments;
        private int canceledAppointments;
        
        // Getters and Setters
        public String getDoctorId() { return doctorId; }
        public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
        
        public int getTotalAppointments() { return totalAppointments; }
        public void setTotalAppointments(int totalAppointments) { this.totalAppointments = totalAppointments; }
        
        public int getCompletedAppointments() { return completedAppointments; }
        public void setCompletedAppointments(int completedAppointments) { this.completedAppointments = completedAppointments; }
        
        public int getCanceledAppointments() { return canceledAppointments; }
        public void setCanceledAppointments(int canceledAppointments) { this.canceledAppointments = canceledAppointments; }
    }
}

