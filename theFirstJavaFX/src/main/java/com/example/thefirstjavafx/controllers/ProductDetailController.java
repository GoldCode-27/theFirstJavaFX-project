package com.example.thefirstjavafx.controllers;

import com.example.thefirstjavafx.models.Product;
import com.example.thefirstjavafx.models.Review;
import com.example.thefirstjavafx.utils.DBConnection;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDetailController {

    @FXML private ImageView productImageView;
    @FXML private Label productNameLabel;
    @FXML private Label productPriceLabel;
    @FXML private Text productDescriptionText;
    @FXML private VBox reviewsContainer;
    @FXML private VBox writeReviewBox;
    @FXML private ComboBox<Integer> ratingComboBox;
    @FXML private TextArea commentTextArea;
    @FXML private Button submitReviewButton;
    @FXML private Label reviewErrorLabel;

    private Product currentProduct;

    @FXML
    public void initialize() {
        ratingComboBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
    }

    public void setProduct(Product product) {
        this.currentProduct = product;
        loadProductDetails();
        loadReviews();
        checkIfUserCanReview();
    }

    private void loadProductDetails() {
        productNameLabel.setText(currentProduct.getName());
        productPriceLabel.setText(String.format("$%.2f", currentProduct.getPrice()));
        productDescriptionText.setText(currentProduct.getDescription());

        String imageUrl = currentProduct.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            InputStream imageStream = getClass().getResourceAsStream("/com/example/thefirstjavafx/images/" + imageUrl);
            if (imageStream != null) {
                productImageView.setImage(new Image(imageStream));
            }
        }
    }

    private void loadReviews() {
        reviewsContainer.getChildren().clear();
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT r.*, u.first_name, u.last_name FROM reviews r JOIN users u ON r.user_id = u.id WHERE r.product_id = ? ORDER BY r.review_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, currentProduct.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Review review = new Review(
                        rs.getInt("id"),
                        rs.getInt("product_id"),
                        rs.getInt("user_id"),
                        rs.getInt("rating"),
                        rs.getString("comment"),
                        rs.getTimestamp("review_date")
                );
                review.setUserName(rs.getString("first_name") + " " + rs.getString("last_name"));
                reviews.add(review);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (reviews.isEmpty()) {
            reviewsContainer.getChildren().add(new Label("No reviews yet. Be the first to write one!"));
        } else {
            for (Review review : reviews) {
                VBox reviewBox = new VBox(5);
                reviewBox.setStyle("-fx-padding: 10; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
                Label authorLabel = new Label(review.getUserName() + " - " + "⭐".repeat(review.getRating()));
                authorLabel.setStyle("-fx-font-weight: bold;");
                Text commentText = new Text(review.getComment());
                commentText.setWrappingWidth(400);
                reviewBox.getChildren().addAll(authorLabel, commentText);
                reviewsContainer.getChildren().add(reviewBox);
            }
        }
    }

    private void checkIfUserCanReview() {
        // Hide the review box by default. We will show it only if the user has purchased the item.
        writeReviewBox.setVisible(false);
        String sql = "SELECT COUNT(*) FROM orders WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, LoginController.currentUserId);
            stmt.setInt(2, currentProduct.getId());
            ResultSet rs = stmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                // User has purchased this item, check if they already reviewed it
                checkIfUserAlreadyReviewed();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void checkIfUserAlreadyReviewed() {
        String sql = "SELECT COUNT(*) FROM reviews WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, LoginController.currentUserId);
            stmt.setInt(2, currentProduct.getId());
            ResultSet rs = stmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                // User has not reviewed this item yet, show the review box
                writeReviewBox.setVisible(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSubmitReview() {
        Integer rating = ratingComboBox.getValue();
        String comment = commentTextArea.getText();

        if (rating == null) {
            reviewErrorLabel.setText("Please select a rating.");
            return;
        }
        if (comment == null || comment.trim().isEmpty()) {
            reviewErrorLabel.setText("Please enter a comment.");
            return;
        }

        String sql = "INSERT INTO reviews (product_id, user_id, rating, comment) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, currentProduct.getId());
            stmt.setInt(2, LoginController.currentUserId);
            stmt.setInt(3, rating);
            stmt.setString(4, comment);
            stmt.executeUpdate();

            // Hide the form and reload reviews to show the new one
            writeReviewBox.setVisible(false);
            loadReviews();

        } catch (SQLException e) {
            e.printStackTrace();
            reviewErrorLabel.setText("Failed to submit review. Please try again.");
        }
    }
}
