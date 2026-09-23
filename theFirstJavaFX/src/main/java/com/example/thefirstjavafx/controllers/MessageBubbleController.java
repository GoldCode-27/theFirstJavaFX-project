package com.example.thefirstjavafx.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MessageBubbleController {

    @FXML
    private Label messageLabel;

    public void setMessage(String message) {
        messageLabel.setText(message);
    }
}