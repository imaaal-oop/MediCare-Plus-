package com.medicareplus.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;

import com.medicareplus.dao.DoctorDAO;
import com.medicareplus.model.Appointment;
import com.medicareplus.model.Doctor;
import com.medicareplus.service.ReportService;

public class ReportsPanel extends JPanel {
    private final ReportService reportService;
    private final DoctorDAO doctorDAO;
    
    private String repeat(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    private JSpinner monthSpinner, yearSpinner;
    private JTextArea reportArea;
    
    public ReportsPanel(ReportService reportService, DoctorDAO doctorDAO) {
        this.reportService = reportService;
        this.doctorDAO = doctorDAO;
        initializeComponents();
        layoutComponents();
    }
    
    private void initializeComponents() {
        SpinnerNumberModel monthModel = new SpinnerNumberModel(
            java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1, 1, 12, 1);
        monthSpinner = new JSpinner(monthModel);
        
        SpinnerNumberModel yearModel = new SpinnerNumberModel(
            java.util.Calendar.getInstance().get(java.util.Calendar.YEAR), 2020, 2100, 1);
        yearSpinner = new JSpinner(yearModel);
        
        reportArea = new JTextArea(20, 60);
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Month:"));
        topPanel.add(monthSpinner);
        topPanel.add(new JLabel("Year:"));
        topPanel.add(yearSpinner);
        
        JButton generateButton = new JButton("Generate Report");
        generateButton.addActionListener(e -> generateReport());
        topPanel.add(generateButton);
        
        // Center panel with report
        JScrollPane scrollPane = new JScrollPane(reportArea);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void generateReport() {
        try {
            int month = (Integer) monthSpinner.getValue();
            int year = (Integer) yearSpinner.getValue();
            YearMonth yearMonth = YearMonth.of(year, month);
            
            ReportService.MonthlyReport report = reportService.generateMonthlyReport(yearMonth);
            
            StringBuilder sb = new StringBuilder();
            sb.append(repeat("=", 70)).append("\n");
            sb.append("MEDICARE PLUS - MONTHLY REPORT\n");
            sb.append(repeat("=", 70)).append("\n");
            sb.append("Period: ").append(yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))).append("\n");
            sb.append(repeat("=", 70)).append("\n\n");
            
            // Summary
            sb.append("SUMMARY\n");
            sb.append(repeat("-", 70)).append("\n");
            sb.append(String.format("Total Appointments: %d\n", report.getTotalAppointments()));
            sb.append(String.format("Unique Patients: %d\n", report.getUniquePatients()));
            sb.append("\n");
            
            // Status Breakdown
            sb.append("APPOINTMENT STATUS BREAKDOWN\n");
            sb.append(repeat("-", 70)).append("\n");
            Map<Appointment.Status, Integer> statusBreakdown = report.getStatusBreakdown();
            for (Appointment.Status status : Appointment.Status.values()) {
                int count = statusBreakdown.getOrDefault(status, 0);
                sb.append(String.format("%-20s: %d\n", status, count));
            }
            sb.append("\n");
            
            // Doctor Performance
            sb.append("DOCTOR PERFORMANCE\n");
            sb.append(repeat("-", 70)).append("\n");
            Map<String, ReportService.DoctorStats> doctorPerformance = report.getDoctorPerformance();
            if (doctorPerformance.isEmpty()) {
                sb.append("No appointments for doctors this month.\n");
            } else {
                sb.append(String.format("%-15s %-20s %-15s %-15s\n", 
                    "Doctor ID", "Name", "Total", "Completed"));
                sb.append(repeat("-", 70)).append("\n");
                for (Map.Entry<String, ReportService.DoctorStats> entry : doctorPerformance.entrySet()) {
                    ReportService.DoctorStats stats = entry.getValue();
                    Doctor doctor = doctorDAO.getDoctorById(stats.getDoctorId());
                    String doctorName = doctor != null ? doctor.getFullName() : stats.getDoctorId();
                    sb.append(String.format("%-15s %-20s %-15d %-15d\n",
                        stats.getDoctorId(), doctorName, stats.getTotalAppointments(), 
                        stats.getCompletedAppointments()));
                }
            }
            sb.append("\n");
            
            // Patient Visits
            sb.append("PATIENT VISITS (Top 10)\n");
            sb.append(repeat("-", 70)).append("\n");
            Map<String, Integer> patientVisits = report.getPatientVisits();
            if (patientVisits.isEmpty()) {
                sb.append("No patient visits this month.\n");
            } else {
                patientVisits.entrySet().stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .limit(10)
                    .forEach(entry -> {
                        sb.append(String.format("Patient %s: %d visit(s)\n", 
                            entry.getKey(), entry.getValue()));
                    });
            }
            
            sb.append("\n");
            sb.append(repeat("=", 70)).append("\n");
            sb.append("Report Generated: ").append(java.time.LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
            sb.append(repeat("=", 70)).append("\n");
            
            reportArea.setText(sb.toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

