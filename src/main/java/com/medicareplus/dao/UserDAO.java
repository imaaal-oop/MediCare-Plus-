package com.medicareplus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.medicareplus.config.DatabaseConfig;
import com.medicareplus.model.User;

/**
 * Data Access Object for User authentication using MySQL
 */
public class UserDAO {
    
    public UserDAO() {
        initializeDefaultUsers();
    }
    
    private void initializeDefaultUsers() {
        // Check if admin user exists, if not create it
        try {
            User admin = getUserByEmail("admin@medicareplus.com");
            if (admin == null) {
                User defaultAdmin = new User("USR000001", "admin@medicareplus.com", "admin123", 
                                            User.UserType.ADMIN, null);
                addUser(defaultAdmin);
            }
        } catch (Exception e) {
            System.err.println("Error initializing default users: " + e.getMessage());
        }
    }
    
    public String addUser(User user) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String userId = user.getUserId();
            if (userId == null || userId.isEmpty()) {
                userId = generateNextUserId(conn);
            }
            user.setUserId(userId);
            
            String sql = "INSERT INTO users (user_id, email, password, user_type, associated_id) " +
                        "VALUES (?, ?, ?, ?, ?)";
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getUserId());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getUserType().toString());
            stmt.setString(5, user.getAssociatedId());
            
            stmt.executeUpdate();
            conn.commit();
            
            return user.getUserId();
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error adding user: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to add user", e);
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public User getUserByEmail(String email) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM users WHERE email = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting user by email: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public User authenticate(String email, String password) {
        User user = getUserByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    
    public User getUserById(String userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM users WHERE user_id = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, userId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting user by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public User getUserByAssociatedId(String associatedId, User.UserType userType) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM users WHERE associated_id = ? AND user_type = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, associatedId);
            stmt.setString(2, userType.toString());
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
            return null;
        } catch (SQLException e) {
            System.err.println("Error getting user by associated ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public void createUserForPatient(String patientId, String email, String password) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);
        user.setUserType(User.UserType.PATIENT);
        user.setAssociatedId(patientId);
        addUser(user);
    }
    
    public void createUserForDoctor(String doctorId, String email, String password) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);
        user.setUserType(User.UserType.DOCTOR);
        user.setAssociatedId(doctorId);
        addUser(user);
    }
    
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getString("user_id"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setUserType(User.UserType.valueOf(rs.getString("user_type")));
        user.setAssociatedId(rs.getString("associated_id"));
        return user;
    }
    
    private String generateNextUserId(Connection conn) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(user_id, 4) AS UNSIGNED)) as max_id FROM users WHERE user_id LIKE 'USR%'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        
        int nextId = 1;
        if (rs.next() && rs.getObject("max_id") != null) {
            nextId = rs.getInt("max_id") + 1;
        }
        
        rs.close();
        stmt.close();
        
        return "USR" + String.format("%06d", nextId);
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
