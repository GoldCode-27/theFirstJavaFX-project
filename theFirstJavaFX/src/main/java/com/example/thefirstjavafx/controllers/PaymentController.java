package com.example.thefirstjavafx.controllers;

import com.example.thefirstjavafx.models.Product;
import com.example.thefirstjavafx.utils.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

public class PaymentController {

    @FXML private ToggleGroup paymentToggleGroup;
    @FXML private RadioButton telebirrRadio;
    @FXML private RadioButton cbeBirrRadio;
    @FXML private RadioButton codRadio;
    @FXML private Label totalAmountLabel;
    @FXML private Label errorLabel;

    private UserDashboardController userDashboardController;
    private Map<Product, Integer> shoppingCart;
    private double total;

    public void setData(UserDashboardController userDashboardController, Map<Product, Integer> shoppingCart, double total) {
        this.userDashboardController = userDashboardController;
        this.shoppingCart = shoppingCart;
        this.total = total;
        totalAmountLabel.setText(String.format("Total: $%.2f", total));
    }

    @FXML
    private void handleConfirmPayment() {
        if (paymentToggleGroup.getSelectedToggle() == null) {
            errorLabel.setText("Please select a payment method.");
            return;
        }

        boolean isDigitalPayment = telebirrRadio.isSelected() || cbeBirrRadio.isSelected();
        boolean requiresPin = isDigitalPayment;

        if (requiresPin) {
            // Simulate PIN entry for Telebirr or CBE Birr
            TextInputDialog pinDialog = new TextInputDialog();
            pinDialog.setTitle("Authentication Required");
            pinDialog.setHeaderText("Enter your PIN to confirm payment.");
            pinDialog.setContentText("PIN:");

            Optional<String> result = pinDialog.showAndWait();
            if (result.isPresent() && !result.get().isBlank()) {
                // PIN entered, proceed with order
                processOrder();
            } else {
                // PIN not entered or dialog cancelled
                errorLabel.setText("Payment cancelled or PIN not provided.");
                return;
            }
        } else {
            // For Cash on Delivery, no PIN is needed
            processOrder();
        }
    }

    private void processOrder() {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            String orderSql = "INSERT INTO orders (user_id, product_id, quantity, total_price, payment_method) VALUES (?, ?, ?, ?, ?)";
            String stockSql = "UPDATE products SET quantity = quantity - ? WHERE id = ?";

            String paymentMethod = "Cash on Delivery";
            if (telebirrRadio.isSelected()) {
                paymentMethod = "Telebirr";
            } else if (cbeBirrRadio.isSelected()) {
                paymentMethod = "CBE Birr";
            }

            for (Map.Entry<Product, Integer> entry : shoppingCart.entrySet()) {
                try (PreparedStatement orderStmt = conn.prepareStatement(orderSql);
                     PreparedStatement stockStmt = conn.prepareStatement(stockSql)) {

                    orderStmt.setInt(1, LoginController.currentUserId);
                    orderStmt.setInt(2, entry.getKey().getId());
                    orderStmt.setInt(3, entry.getValue());
                    orderStmt.setDouble(4, entry.getKey().getPrice() * entry.getValue());
                    orderStmt.setString(5, paymentMethod); // Save payment method
                    orderStmt.executeUpdate();

                    stockStmt.setInt(1, entry.getValue());
                    stockStmt.setInt(2, entry.getKey().getId());
                    stockStmt.executeUpdate();
                }
            }
            conn.commit();

            // After successful "payment" and order processing
            userDashboardController.clearCartAndRefresh();
            new Alert(Alert.AlertType.INFORMATION, "Payment successful and order placed!").showAndWait();
            closeWindow();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Database error during checkout. Please try again.").showAndWait();
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) totalAmountLabel.getScene().getWindow();
        stage.close();
    }
}
