package com.medicareplus.dao;

import com.medicareplus.config.DatabaseConfig;
import com.medicareplus.model.Notification;
import java.sql.*;
import java.util.*;

/**
 * Data Access Object for Notification operations using MySQL
 */
public class NotificationDAO {
    
    public String addNotification(Notification notification) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String notificationId = notification.getNotificationId();
            if (notificationId == null || notificationId.isEmpty()) {
                notificationId = generateNextNotificationId(conn);
            }
            notification.setNotificationId(notificationId);
            
            String sql = "INSERT INTO notifications (notification_id, recipient_id, recipient_type, " +
                        "type, message, related_appointment_id, is_read) VALUES (?, ?, ?, ?, ?, ?, ?)";
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, notification.getNotificationId());
            stmt.setString(2, notification.getRecipientId());
            stmt.setString(3, notification.getRecipientType().toString());
            stmt.setString(4, notification.getType().toString());
            stmt.setString(5, notification.getMessage());
            stmt.setString(6, notification.getRelatedAppointmentId());
            stmt.setBoolean(7, notification.isRead());
            
            stmt.executeUpdate();
            conn.commit();
            
            return notification.getNotificationId();
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error adding notification: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to add notification", e);
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public List<Notification> getNotificationsByRecipient(String recipientId, 
                                                          Notification.RecipientType type) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Notification> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM notifications WHERE recipient_id=? AND recipient_type=? " +
                        "ORDER BY created_at DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, recipientId);
            stmt.setString(2, type.toString());
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToNotification(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting notifications: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Notification> getUnreadNotifications(String recipientId, 
                                                     Notification.RecipientType type) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Notification> results = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM notifications WHERE recipient_id=? AND recipient_type=? " +
                        "AND is_read=FALSE ORDER BY created_at DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, recipientId);
            stmt.setString(2, type.toString());
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToNotification(rs));
            }
            
            return results;
        } catch (SQLException e) {
            System.err.println("Error getting unread notifications: " + e.getMessage());
            e.printStackTrace();
            return results;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public void markAsRead(String notificationId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "UPDATE notifications SET is_read=TRUE WHERE notification_id=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, notificationId);
            
            stmt.executeUpdate();
            conn.commit();
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error marking notification as read: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public int getUnreadCount(String recipientId, Notification.RecipientType type) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT COUNT(*) as count FROM notifications WHERE recipient_id=? " +
                        "AND recipient_type=? AND is_read=FALSE";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, recipientId);
            stmt.setString(2, type.toString());
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
            return 0;
        } catch (SQLException e) {
            System.err.println("Error getting unread count: " + e.getMessage());
            e.printStackTrace();
            return 0;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public List<Notification> getAllNotifications() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Notification> notifications = new ArrayList<>();
        
        try {
            conn = DatabaseConfig.getConnection();
            
            String sql = "SELECT * FROM notifications ORDER BY created_at DESC";
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
            return notifications;
        } catch (SQLException e) {
            System.err.println("Error getting all notifications: " + e.getMessage());
            e.printStackTrace();
            return notifications;
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setNotificationId(rs.getString("notification_id"));
        notification.setRecipientId(rs.getString("recipient_id"));
        notification.setRecipientType(Notification.RecipientType.valueOf(rs.getString("recipient_type")));
        notification.setType(Notification.Type.valueOf(rs.getString("type")));
        notification.setMessage(rs.getString("message"));
        notification.setRelatedAppointmentId(rs.getString("related_appointment_id"));
        notification.setRead(rs.getBoolean("is_read"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            notification.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return notification;
    }
    
    private String generateNextNotificationId(Connection conn) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(notification_id, 4) AS UNSIGNED)) as max_id FROM notifications WHERE notification_id LIKE 'NOT%'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        
        int nextId = 1;
        if (rs.next() && rs.getObject("max_id") != null) {
            nextId = rs.getInt("max_id") + 1;
        }
        
        rs.close();
        stmt.close();
        
        return "NOT" + String.format("%06d", nextId);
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
