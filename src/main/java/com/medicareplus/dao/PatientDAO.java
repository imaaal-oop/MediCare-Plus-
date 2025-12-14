package com.medicareplus.dao;

import com.medicareplus.config.DatabaseConfig;
import com.medicareplus.model.Patient;
import java.sql.*;
import java.util.*;

/**
 * Data Access Object for Patient operations using MySQL
 */
public class PatientDAO {
    
    public String addPatient(Patient patient) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            // Generate patient ID if not provided
            String patientId = patient.getPatientId();
            if (patientId == null || patientId.isEmpty()) {
                patientId = generateNextPatientId(conn);
            }
            patient.setPatientId(patientId);
            
            String sql = "INSERT INTO patients (patient_id, first_name, last_name, date_of_birth, " +
                        "gender, phone_number, email, address, emergency_contact, emergency_phone, " +
                        "medical_history, allergies) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, patient.getPatientId());
            stmt.setString(2, patient.getFirstName());
            stmt.setString(3, patient.getLastName());
            if (patient.getDateOfBirth() != null) {
                stmt.setDate(4, java.sql.Date.valueOf(patient.getDateOfBirth()));
            } else {
                stmt.setNull(4, Types.DATE);
            }
            stmt.setString(5, patient.getGender());
            stmt.setString(6, patient.getPhoneNumber());
            stmt.setString(7, patient.getEmail());
            stmt.setString(8, patient.getAddress());
            stmt.setString(9, patient.getEmergencyContact());
            stmt.setString(10, patient.getEmergencyPhone());
            stmt.setString(11, String.join("\n", patient.getMedicalHistory()));
            stmt.setString(12, String.join("\n", patient.getAllergies()));
            
            stmt.executeUpdate();
            conn.commit();
            
            return patient.getPatientId();
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error adding patient: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            throw new RuntimeException("Failed to add patient: " + e.getMessage(), e);
        } catch (Exception e) {
            System.err.println("Unexpected error adding patient: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to add patient: " + e.getMessage(), e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public boolean updatePatient(Patient patient) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "UPDATE patients SET first_name=?, last_name=?, date_of_birth=?, " +
                        "gender=?, phone_number=?, email=?, address=?, emergency_contact=?, " +
                        "emergency_phone=?, medical_history=?, allergies=? WHERE patient_id=?";
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, patient.getFirstName());
            stmt.setString(2, patient.getLastName());
            if (patient.getDateOfBirth() != null) {
                stmt.setDate(3, java.sql.Date.valueOf(patient.getDateOfBirth()));
            } else {
                stmt.setNull(3, Types.DATE);
            }
            stmt.setString(4, patient.getGender());
            stmt.setString(5, patient.getPhoneNumber());
            stmt.setString(6, patient.getEmail());
            stmt.setString(7, patient.getAddress());
            stmt.setString(8, patient.getEmergencyContact());
            stmt.setString(9, patient.getEmergencyPhone());
            stmt.setString(10, String.join("\n", patient.getMedicalHistory()));
            stmt.setString(11, String.join("\n", patient.getAllergies()));
            stmt.setString(12, patient.getPatientId());
            
            int rowsAffected = stmt.executeUpdate();
            conn.commit();
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error updating patient: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public boolean removePatient(String patientId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "DELETE FROM patients WHERE patient_id=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, patientId);
            
            int rowsAffected = stmt.executeUpdate();
            conn.commit();
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error removing patient: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public Patient getPatientById(String patientId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM patients WHERE patient_id=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, patientId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPatient(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting patient: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Patient> getAllPatients() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Patient> patients = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM patients ORDER BY first_name, last_name";
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                patients.add(mapResultSetToPatient(rs));
            }
            
            return patients;
        } catch (SQLException e) {
            System.err.println("Error getting all patients: " + e.getMessage());
            e.printStackTrace();
            return patients;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Patient> searchPatients(String searchTerm) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Patient> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM patients WHERE patient_id LIKE ? OR first_name LIKE ? " +
                        "OR last_name LIKE ? OR phone_number LIKE ? OR email LIKE ? " +
                        "ORDER BY first_name, last_name";
            stmt = conn.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);
            stmt.setString(5, searchPattern);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToPatient(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error searching patients: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    private Patient mapResultSetToPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setPatientId(rs.getString("patient_id"));
        patient.setFirstName(rs.getString("first_name"));
        patient.setLastName(rs.getString("last_name"));
        
        java.sql.Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            patient.setDateOfBirth(dob.toLocalDate());
        }
        
        patient.setGender(rs.getString("gender"));
        patient.setPhoneNumber(rs.getString("phone_number"));
        patient.setEmail(rs.getString("email"));
        patient.setAddress(rs.getString("address"));
        patient.setEmergencyContact(rs.getString("emergency_contact"));
        patient.setEmergencyPhone(rs.getString("emergency_phone"));
        
        // Parse medical history
        String history = rs.getString("medical_history");
        if (history != null && !history.trim().isEmpty()) {
            patient.getMedicalHistory().clear();
            for (String line : history.split("\n")) {
                if (!line.trim().isEmpty()) {
                    patient.getMedicalHistory().add(line.trim());
                }
            }
        }
        
        // Parse allergies
        String allergies = rs.getString("allergies");
        if (allergies != null && !allergies.trim().isEmpty()) {
            patient.getAllergies().clear();
            for (String line : allergies.split("\n")) {
                if (!line.trim().isEmpty()) {
                    patient.getAllergies().add(line.trim());
                }
            }
        }
        
        return patient;
    }
    
    private String generateNextPatientId(Connection conn) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(patient_id, 4) AS UNSIGNED)) as max_id FROM patients WHERE patient_id LIKE 'PAT%'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        
        int nextId = 1;
        if (rs.next() && rs.getObject("max_id") != null) {
            nextId = rs.getInt("max_id") + 1;
        }
        
        rs.close();
        stmt.close();
        
        return "PAT" + String.format("%06d", nextId);
    }
    
    private void closeResources(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            // Don't close connection here - it's managed by DatabaseConfig
        } catch (SQLException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }
}
