package com.medicareplus.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database configuration and connection management
 */
public class DatabaseConfig {
    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/medicareplus";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // Empty by default in XAMPP
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    // Connection pool (simple implementation)
    private static Connection connection = null;
    
    private static boolean driverLoaded = false;
    
    static {
        try {
            // Load MySQL JDBC Driver
            Class.forName(DB_DRIVER);
            driverLoaded = true;
            System.out.println("MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("ERROR: MySQL JDBC Driver not found!");
            System.err.println("Please add mysql-connector-java-8.0.xx.jar to your classpath");
            System.err.println("Download from: https://dev.mysql.com/downloads/connector/j/");
            e.printStackTrace();
            driverLoaded = false;
        }
    }
    
    /**
     * Get database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        if (!driverLoaded) {
            throw new SQLException("MySQL JDBC Driver not loaded. Please add mysql-connector-java JAR to classpath.");
        }
        
        try {
            if (connection == null || connection.isClosed()) {
                System.out.println("Connecting to database: " + DB_URL);
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                connection.setAutoCommit(false); // Use transactions
                System.out.println("Database connection established successfully");
            }
            return connection;
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + DB_URL);
            System.err.println("Error: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            throw e;
        }
    }
    
    /**
     * Close database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
    
    /**
     * Test database connection
     * @return true if connection successful
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            boolean isValid = conn.isValid(5); // 5 second timeout
            if (!isValid) {
                closeConnection();
            }
            return isValid;
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get database URL
     */
    public static String getDbUrl() {
        return DB_URL;
    }
    
    /**
     * Get database user
     */
    public static String getDbUser() {
        return DB_USER;
    }
}

