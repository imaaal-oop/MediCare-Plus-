package com.medicareplus.dao;

import com.medicareplus.config.DatabaseConfig;
import com.medicareplus.model.Appointment;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * Data Access Object for Appointment operations using MySQL
 */
public class AppointmentDAO {
    
    public String addAppointment(Appointment appointment) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String appointmentId = appointment.getAppointmentId();
            if (appointmentId == null || appointmentId.isEmpty()) {
                appointmentId = generateNextAppointmentId(conn);
            }
            appointment.setAppointmentId(appointmentId);
            
            String sql = "INSERT INTO appointments (appointment_id, patient_id, doctor_id, " +
                        "appointment_date, appointment_time, status, reason, notes, is_urgent) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, appointment.getAppointmentId());
            stmt.setString(2, appointment.getPatientId());
            stmt.setString(3, appointment.getDoctorId());
            stmt.setDate(4, java.sql.Date.valueOf(appointment.getAppointmentDate()));
            stmt.setTime(5, java.sql.Time.valueOf(appointment.getAppointmentTime()));
            stmt.setString(6, appointment.getStatus().toString());
            stmt.setString(7, appointment.getReason());
            stmt.setString(8, appointment.getNotes());
            stmt.setBoolean(9, appointment.isUrgent());
            
            stmt.executeUpdate();
            conn.commit();
            
            return appointment.getAppointmentId();
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error adding appointment: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to add appointment", e);
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public boolean updateAppointment(Appointment appointment) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "UPDATE appointments SET patient_id=?, doctor_id=?, appointment_date=?, " +
                        "appointment_time=?, status=?, reason=?, notes=?, is_urgent=? " +
                        "WHERE appointment_id=?";
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, appointment.getPatientId());
            stmt.setString(2, appointment.getDoctorId());
            stmt.setDate(3, java.sql.Date.valueOf(appointment.getAppointmentDate()));
            stmt.setTime(4, java.sql.Time.valueOf(appointment.getAppointmentTime()));
            stmt.setString(5, appointment.getStatus().toString());
            stmt.setString(6, appointment.getReason());
            stmt.setString(7, appointment.getNotes());
            stmt.setBoolean(8, appointment.isUrgent());
            stmt.setString(9, appointment.getAppointmentId());
            
            int rowsAffected = stmt.executeUpdate();
            conn.commit();
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error updating appointment: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public boolean removeAppointment(String appointmentId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "DELETE FROM appointments WHERE appointment_id=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, appointmentId);
            
            int rowsAffected = stmt.executeUpdate();
            conn.commit();
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error removing appointment: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public Appointment getAppointmentById(String appointmentId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM appointments WHERE appointment_id=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, appointmentId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAppointment(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting appointment: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Appointment> getAllAppointments() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Appointment> appointments = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM appointments ORDER BY appointment_date DESC, appointment_time DESC";
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                appointments.add(mapResultSetToAppointment(rs));
            }
            
            return appointments;
        } catch (SQLException e) {
            System.err.println("Error getting all appointments: " + e.getMessage());
            e.printStackTrace();
            return appointments;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Appointment> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM appointments WHERE patient_id=? ORDER BY appointment_date DESC, appointment_time DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, patientId);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToAppointment(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting appointments by patient: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Appointment> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM appointments WHERE doctor_id=? ORDER BY appointment_date DESC, appointment_time DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, doctorId);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToAppointment(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting appointments by doctor: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Appointment> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM appointments WHERE appointment_date=? ORDER BY appointment_time";
            stmt = conn.prepareStatement(sql);
            stmt.setDate(1, java.sql.Date.valueOf(date));
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToAppointment(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting appointments by date: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Appointment> getAppointmentsByDoctorAndDate(String doctorId, LocalDate date) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Appointment> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM appointments WHERE doctor_id=? AND appointment_date=? ORDER BY appointment_time";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, doctorId);
            stmt.setDate(2, java.sql.Date.valueOf(date));
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToAppointment(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting appointments by doctor and date: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public boolean isTimeSlotAvailable(String doctorId, LocalDate date, LocalTime time, int duration) {
        List<Appointment> doctorAppointments = getAppointmentsByDoctorAndDate(doctorId, date);
        
        for (Appointment apt : doctorAppointments) {
            if (apt.getStatus() == Appointment.Status.CANCELED) {
                continue;
            }
            
            LocalTime aptStart = apt.getAppointmentTime();
            LocalTime aptEnd = aptStart.plusMinutes(30); // Assuming 30 min default duration
            LocalTime requestedEnd = time.plusMinutes(duration);
            
            // Check for overlap
            if ((time.isBefore(aptEnd) && requestedEnd.isAfter(aptStart))) {
                return false;
            }
        }
        return true;
    }
    
    public List<Appointment> getAppointmentsByStatus(Appointment.Status status) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Appointment> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM appointments WHERE status=? ORDER BY appointment_date DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, status.toString());
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToAppointment(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting appointments by status: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Appointment> getAppointmentsByDateRange(LocalDate startDate, LocalDate endDate) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Appointment> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM appointments WHERE appointment_date BETWEEN ? AND ? ORDER BY appointment_date, appointment_time";
            stmt = conn.prepareStatement(sql);
            stmt.setDate(1, java.sql.Date.valueOf(startDate));
            stmt.setDate(2, java.sql.Date.valueOf(endDate));
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToAppointment(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting appointments by date range: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    private Appointment mapResultSetToAppointment(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setAppointmentId(rs.getString("appointment_id"));
        appointment.setPatientId(rs.getString("patient_id"));
        appointment.setDoctorId(rs.getString("doctor_id"));
        appointment.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
        appointment.setAppointmentTime(rs.getTime("appointment_time").toLocalTime());
        appointment.setStatus(Appointment.Status.valueOf(rs.getString("status")));
        appointment.setReason(rs.getString("reason"));
        appointment.setNotes(rs.getString("notes"));
        appointment.setUrgent(rs.getBoolean("is_urgent"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            appointment.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            appointment.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return appointment;
    }
    
    private String generateNextAppointmentId(Connection conn) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(appointment_id, 4) AS UNSIGNED)) as max_id FROM appointments WHERE appointment_id LIKE 'APT%'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        
        int nextId = 1;
        if (rs.next() && rs.getObject("max_id") != null) {
            nextId = rs.getInt("max_id") + 1;
        }
        
        rs.close();
        stmt.close();
        
        return "APT" + String.format("%06d", nextId);
    }
    
    private void closeResources(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
        } catch (SQLException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }
}
