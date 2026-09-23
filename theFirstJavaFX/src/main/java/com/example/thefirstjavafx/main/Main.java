package com.example.thefirstjavafx.main;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;

public class Main extends Application {

    private static Stage stg;

    @Override
    public void start(Stage primaryStage) throws Exception {
        stg = primaryStage;
        primaryStage.setResizable(true);

        // --- DIAGNOSTIC CHECK FOR ADMIN BACKGROUND IMAGE ---
        URL adminBgUrl = getClass().getResource("/com/example/thefirstjavafx/images/admin_dashboard_bg.jpg");
        if (adminBgUrl != null) {
            System.out.println("DIAGNOSTIC: Admin background image resource found at: " + adminBgUrl.toExternalForm());
        } else {
            System.err.println("DIAGNOSTIC: Admin background image resource NOT found at /com/example/thefirstjavafx/images/admin_dashboard_bg.jpg");
        }
        // --- END DIAGNOSTIC CHECK ---

        showLoginView();
    }

    private static Parent loadFXML(String fxml) throws IOException {
        URL fxmlUrl = Main.class.getResource("/com/example/thefirstjavafx/views/" + fxml);
        if (fxmlUrl == null) {
            throw new IOException("Cannot load fxml file: " + fxml);
        }
        Parent root = FXMLLoader.load(fxmlUrl);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), root);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        return root;
    }

    public static void showLoginView() throws IOException {
        Parent root = loadFXML("login-view.fxml");
        stg.setTitle("E-commerce Login");
        stg.setScene(new Scene(root, 700, 500));
        stg.show();
    }

    public static void showRegisterView() throws IOException {
        Parent root = loadFXML("register-view.fxml");
        stg.setTitle("E-commerce Registration");
        stg.setScene(new Scene(root, 700, 600));
        stg.show();
    }

    public static void showAdminDashboard() throws IOException {
        Parent root = loadFXML("admin-dashboard.fxml");
        root.getStyleClass().add("admin-dashboard-background");
        stg.setTitle("Admin Dashboard");
        stg.setScene(new Scene(root, 1000, 700));
        stg.show();
    }

    public static void showUserDashboard() throws IOException {
        // The user-dashboard.css file is no longer needed as styles are merged
        Parent root = loadFXML("user-dashboard.fxml");
        Scene scene = new Scene(root, 1000, 700);
        // The FXML's root pane needs a style class to apply the background
        root.getStyleClass().add("user-dashboard-background");
        // Styles are now loaded via the user-dashboard.fxml file
        stg.setTitle("User Dashboard");
        stg.setScene(scene);
        stg.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
