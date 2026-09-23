module com.example.thefirstjavafx {
    // --- Standard Modules ---
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

// --- External Library Modules ---
    requires mysql.connector.java;

    // --- Package Access Rules ---
    opens com.example.thefirstjavafx.main to javafx.fxml;
    exports com.example.thefirstjavafx.main;

    opens com.example.thefirstjavafx.controllers to javafx.fxml;
    exports com.example.thefirstjavafx.controllers;

    opens com.example.thefirstjavafx.models to javafx.base;
    exports com.example.thefirstjavafx.models;

    opens com.example.thefirstjavafx.helpers to javafx.fxml; // Added for ImageTableCell

    exports com.example.thefirstjavafx.utils;
}
