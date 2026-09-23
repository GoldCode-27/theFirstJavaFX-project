package com.example.thefirstjavafx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {

    private static Stage stg;

    @Override
    public void start(Stage stage) throws IOException {
        stg = stage;
        stage.setResizable(false);
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/thefirstjavafx/fxml/login-view.fxml"));
        Parent root = fxmlLoader.load();
        stage.setTitle("Telegram");
        Scene scene = new Scene(root, 300, 400);
        stage.setScene(scene);
        stage.show();
    }

    private static Parent loadFXML(String fxml) throws IOException {
        URL fxmlUrl = HelloApplication.class.getResource("/com/example/thefirstjavafx/" + fxml);
        if (fxmlUrl == null) {
            throw new IOException("Cannot load fxml file: " + fxml);
        }
        return FXMLLoader.load(fxmlUrl);
    }

    public static void switchToMainView() throws IOException {
        Parent root = loadFXML("fxml/main-view.fxml");
        stg.getScene().setRoot(root);
        stg.setWidth(800);
        stg.setHeight(600);
    }

    public static void switchToSettingsView() throws IOException {
        Parent root = loadFXML("fxml/settings-view.fxml");
        stg.getScene().setRoot(root);
        stg.setWidth(300);
        stg.setHeight(600);
    }

    public static void switchToLoginView() throws IOException {
        Parent root = loadFXML("fxml/login-view.fxml");
        stg.getScene().setRoot(root);
        stg.setWidth(300);
        stg.setHeight(400);
    }

    public static void main(String[] args) {
        launch(args);
    }
}