package com.example.demo3.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConfig - Manages MySQL connection for TraceIT.
 * Update DB_URL, DB_USER, DB_PASSWORD to match your local MySQL setup.
 */
public class DatabaseConfig {

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/SparkAI_db";
    private static final String DB_USER = "root";         // Change to your MySQL username
    private static final String DB_PASS = "123456"; // Change to your MySQL password

    private static Connection connection = null;

    /**
     * Returns a singleton database connection.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                System.out.println("[DB] Connected to Spark_AI successfully.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found: " + e.getMessage());
            }
        }
        return connection;
    }

    /**
     * Closes the connection gracefully.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}

