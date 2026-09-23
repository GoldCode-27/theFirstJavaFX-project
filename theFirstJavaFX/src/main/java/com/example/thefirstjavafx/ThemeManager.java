package com.example.thefirstjavafx;

import javafx.scene.Scene;

public class ThemeManager {

    public static void applyTheme(Scene scene, String theme) {
        scene.getStylesheets().clear();
        scene.getStylesheets().add(HelloApplication.class.getResource("css/" + theme + ".css").toExternalForm());
    }
}