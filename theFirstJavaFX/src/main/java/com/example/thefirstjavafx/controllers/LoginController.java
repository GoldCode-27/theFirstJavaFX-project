package com.example.thefirstjavafx.controllers;

import com.example.thefirstjavafx.main.Main;
import com.example.thefirstjavafx.utils.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
// No longer importing jBCrypt
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    public static int currentUserId;

    @FXML
    private void handleLogin() throws IOException {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Email and password are required.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            // --- Fetch user data and password for verification ---
            String sql = "SELECT id, role, password FROM users WHERE email = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // User found, now verify the password with simple string comparison.
                String storedPassword = rs.getString("password");

                if (password.equals(storedPassword)) {
                    // --- Login Successful ---
                    currentUserId = rs.getInt("id");
                    String role = rs.getString("role");

                    if ("admin".equals(role)) {
                        Main.showAdminDashboard();
                    } else {
                        Main.showUserDashboard();
                    }
                } else {
                    // Password does not match.
                    errorLabel.setText("Invalid email or password.");
                }
            } else {
                // No user found with that email address.
                errorLabel.setText("Invalid email or password.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Database error occurred. Please try again later.");
        }
    }

    @FXML
    private void switchToRegister() throws IOException {
        Main.showRegisterView();
    }
}
