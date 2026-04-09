package com.daella.hospital.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton JDBC connection utility.
 * Manages a single shared connection to the hospital_db postgres database.
 */
public class DatabaseConnection {

    private static final String URL      = "jdbc:postgresql://localhost:5432/hospital_db";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "12345";

    private static Connection connection;

    private DatabaseConnection() {}

    /**
     * Returns the singleton database connection.
     * Reconnects automatically if the connection is closed or null.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("[DB] Connected to hospital_db successfully.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("postgres JDBC Driver not found.", e);
            }
        }
        return connection;
    }

    /** Gracefully closes the connection. */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Connection closed.");
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }
}
