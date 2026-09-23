package com.example.thefirstjavafx.controllers;

import com.example.thefirstjavafx.HelloApplication;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;

import java.io.IOException;

public class SettingsController {

    @FXML
    private ToggleButton darkModeToggle;

    @FXML
    private void logout() throws IOException {
        HelloApplication.switchToLoginView();
    }

    @FXML
    private void backToChat() throws IOException {
        HelloApplication.switchToMainView();
    }

    @FXML
    public void initialize() {
        darkModeToggle.setOnAction(event -> {
            if (darkModeToggle.isSelected()) {
                darkModeToggle.setText("On");
                // Apply dark theme
            } else {
                darkModeToggle.setText("Off");
                // Apply light theme
            }
        });
    }
}