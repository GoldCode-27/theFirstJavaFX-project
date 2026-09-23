package com.example.thefirstjavafx.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ChatItemController {

    @FXML
    private ImageView profileImageView;

    @FXML
    private Label usernameLabel;

    @FXML
    private Label lastMessageLabel;

    @FXML
    private Label timeLabel;

    @FXML
    private Label unreadCountLabel;

    public void setChatItem(String username, String lastMessage, String time, int unreadCount, String profileImageUrl) {
        usernameLabel.setText(username);
        lastMessageLabel.setText(lastMessage);
        timeLabel.setText(time);
        unreadCountLabel.setText(String.valueOf(unreadCount));
        unreadCountLabel.setVisible(unreadCount > 0);
        if (profileImageUrl != null) {
            profileImageView.setImage(new Image(profileImageUrl));
        }
    }
}