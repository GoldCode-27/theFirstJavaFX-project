package com.example.thefirstjavafx.controllers;

import com.example.thefirstjavafx.HelloApplication;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class MainController {

    @FXML
    private VBox messageArea;

    @FXML
    private ListView<String> chatListView;

    @FXML
    private Button settingsButton;

    @FXML
    public void initialize() {
        ObservableList<String> chatItems = FXCollections.observableArrayList(
                "Alice", "Bob", "Charlie", "David"
        );
        chatListView.setItems(chatItems);

        chatListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    try {
                        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("/com/example/thefirstjavafx/fxml/chat-item.fxml"));
                        HBox hbox = loader.load();
                        ChatItemController controller = loader.getController();
                        controller.setChatItem(item, "Hello!", "10:30", 2, null);
                        setGraphic(hbox);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });

        addMessage("Hello!", true);
        addMessage("Hi there!", false);
        addMessage("How are you?", true);
    }

    private void addMessage(String message, boolean isIncoming) {
        try {
            String fxmlFile = isIncoming ? "/com/example/thefirstjavafx/fxml/incoming-message.fxml" : "/com/example/thefirstjavafx/fxml/outgoing-message.fxml";
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxmlFile));
            HBox messageBubble = loader.load();
            MessageBubbleController controller = loader.getController();
            controller.setMessage(message);
            messageArea.getChildren().add(messageBubble);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToSettings() throws IOException {
        HelloApplication.switchToSettingsView();
    }
}