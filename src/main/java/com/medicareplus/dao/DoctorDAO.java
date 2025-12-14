package com.medicareplus.dao;

import com.medicareplus.config.DatabaseConfig;
import com.medicareplus.model.Doctor;
import java.sql.*;
import java.util.*;

/**
 * Data Access Object for Doctor operations using MySQL
 */
public class DoctorDAO {
    
    public String addDoctor(Doctor doctor) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String doctorId = doctor.getDoctorId();
            if (doctorId == null || doctorId.isEmpty()) {
                doctorId = generateNextDoctorId(conn);
            }
            doctor.setDoctorId(doctorId);
            
            String sql = "INSERT INTO doctors (doctor_id, first_name, last_name, specialty, " +
                        "phone_number, email, branch, start_time, end_time, consultation_duration, " +
                        "working_days, is_available) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, doctor.getDoctorId());
            stmt.setString(2, doctor.getFirstName());
            stmt.setString(3, doctor.getLastName());
            stmt.setString(4, doctor.getSpecialty());
            stmt.setString(5, doctor.getPhoneNumber());
            stmt.setString(6, doctor.getEmail());
            stmt.setString(7, doctor.getBranch());
            
            if (doctor.getStartTime() != null) {
                stmt.setTime(8, java.sql.Time.valueOf(doctor.getStartTime()));
            } else {
                stmt.setNull(8, Types.TIME);
            }
            
            if (doctor.getEndTime() != null) {
                stmt.setTime(9, java.sql.Time.valueOf(doctor.getEndTime()));
            } else {
                stmt.setNull(9, Types.TIME);
            }
            
            stmt.setInt(10, doctor.getConsultationDuration());
            stmt.setString(11, String.join(",", doctor.getWorkingDays()));
            stmt.setBoolean(12, doctor.isAvailable());
            
            stmt.executeUpdate();
            conn.commit();
            
            return doctor.getDoctorId();
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error adding doctor: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to add doctor", e);
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public boolean updateDoctor(Doctor doctor) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "UPDATE doctors SET first_name=?, last_name=?, specialty=?, " +
                        "phone_number=?, email=?, branch=?, start_time=?, end_time=?, " +
                        "consultation_duration=?, working_days=?, is_available=? WHERE doctor_id=?";
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, doctor.getFirstName());
            stmt.setString(2, doctor.getLastName());
            stmt.setString(3, doctor.getSpecialty());
            stmt.setString(4, doctor.getPhoneNumber());
            stmt.setString(5, doctor.getEmail());
            stmt.setString(6, doctor.getBranch());
            
            if (doctor.getStartTime() != null) {
                stmt.setTime(7, java.sql.Time.valueOf(doctor.getStartTime()));
            } else {
                stmt.setNull(7, Types.TIME);
            }
            
            if (doctor.getEndTime() != null) {
                stmt.setTime(8, java.sql.Time.valueOf(doctor.getEndTime()));
            } else {
                stmt.setNull(8, Types.TIME);
            }
            
            stmt.setInt(9, doctor.getConsultationDuration());
            stmt.setString(10, String.join(",", doctor.getWorkingDays()));
            stmt.setBoolean(11, doctor.isAvailable());
            stmt.setString(12, doctor.getDoctorId());
            
            int rowsAffected = stmt.executeUpdate();
            conn.commit();
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error updating doctor: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public boolean removeDoctor(String doctorId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "DELETE FROM doctors WHERE doctor_id=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, doctorId);
            
            int rowsAffected = stmt.executeUpdate();
            conn.commit();
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error removing doctor: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public Doctor getDoctorById(String doctorId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM doctors WHERE doctor_id=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, doctorId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDoctor(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting doctor: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public Doctor getDoctorByEmail(String email) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM doctors WHERE email=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDoctor(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting doctor by email: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Doctor> getAllDoctors() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Doctor> doctors = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM doctors ORDER BY first_name, last_name";
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                doctors.add(mapResultSetToDoctor(rs));
            }
            
            return doctors;
        } catch (SQLException e) {
            System.err.println("Error getting all doctors: " + e.getMessage());
            e.printStackTrace();
            return doctors;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Doctor> getDoctorsBySpecialty(String specialty) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Doctor> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM doctors WHERE specialty = ? ORDER BY first_name, last_name";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, specialty);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToDoctor(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting doctors by specialty: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Doctor> getAvailableDoctors() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Doctor> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM doctors WHERE is_available = TRUE ORDER BY first_name, last_name";
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                results.add(mapResultSetToDoctor(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting available doctors: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Doctor> searchDoctors(String searchTerm) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Doctor> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM doctors WHERE doctor_id LIKE ? OR first_name LIKE ? " +
                        "OR last_name LIKE ? OR specialty LIKE ? ORDER BY first_name, last_name";
            stmt = conn.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToDoctor(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error searching doctors: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    private Doctor mapResultSetToDoctor(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setDoctorId(rs.getString("doctor_id"));
        doctor.setFirstName(rs.getString("first_name"));
        doctor.setLastName(rs.getString("last_name"));
        doctor.setSpecialty(rs.getString("specialty"));
        doctor.setPhoneNumber(rs.getString("phone_number"));
        doctor.setEmail(rs.getString("email"));
        doctor.setBranch(rs.getString("branch"));
        
        Time startTime = rs.getTime("start_time");
        if (startTime != null) {
            doctor.setStartTime(startTime.toLocalTime());
        }
        
        Time endTime = rs.getTime("end_time");
        if (endTime != null) {
            doctor.setEndTime(endTime.toLocalTime());
        }
        
        doctor.setConsultationDuration(rs.getInt("consultation_duration"));
        doctor.setAvailable(rs.getBoolean("is_available"));
        
        // Parse working days
        String workingDays = rs.getString("working_days");
        if (workingDays != null && !workingDays.trim().isEmpty()) {
            doctor.getWorkingDays().clear();
            for (String day : workingDays.split(",")) {
                if (!day.trim().isEmpty()) {
                    doctor.getWorkingDays().add(day.trim().toUpperCase());
                }
            }
        }
        
        return doctor;
    }
    
    private String generateNextDoctorId(Connection conn) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(doctor_id, 4) AS UNSIGNED)) as max_id FROM doctors WHERE doctor_id LIKE 'DOC%'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        
        int nextId = 1;
        if (rs.next() && rs.getObject("max_id") != null) {
            nextId = rs.getInt("max_id") + 1;
        }
        
        rs.close();
        stmt.close();
        
        return "DOC" + String.format("%06d", nextId);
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
