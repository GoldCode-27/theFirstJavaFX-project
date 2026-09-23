package com.example.thefirstjavafx.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/javafx_ecommerce";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Default XAMPP password is empty

    // Removed the static 'connection' field

    public static Connection getConnection() throws SQLException { // Added 'throws SQLException'
        try {
            // Ensure the MySQL JDBC driver is loaded
            Class.forName("com.mysql.cj.jdbc.Driver");
            // System.out.println("Database connection successful!"); // Removed for cleaner output
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            throw new SQLException("MySQL JDBC Driver not found.", e); // Re-throw as SQLException
        } catch (SQLException e) {
            System.err.println("Database connection failed! Check XAMPP and credentials.");
            throw e; // Re-throw the original SQLException
        }
    }

    // The closeConnection method is no longer needed as 'try-with-resources' handles closing
    // public static void closeConnection() { ... }
}
