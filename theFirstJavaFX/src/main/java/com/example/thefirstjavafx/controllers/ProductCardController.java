package com.example.thefirstjavafx.controllers;

import com.example.thefirstjavafx.models.Product;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

public class ProductCardController {

    @FXML private VBox cardPane;
    @FXML private ImageView productImageView;
    @FXML private Label productNameLabel;
    @FXML private Label productCategoryLabel;
    @FXML private Label productPriceLabel;
    @FXML private Label ratingLabel;
    @FXML private Spinner<Integer> quantitySpinner;
    @FXML private Button addToCartButton;

    private Product product;
    private UserDashboardController parentController;

    @FXML
    public void initialize() {
        // Add a click listener to the entire card.
        cardPane.setOnMouseClicked(this::handleCardClick);
    }

    public void setProduct(Product product) {
        this.product = product;
        productNameLabel.setText(product.getName());
        productCategoryLabel.setText(product.getCategory());
        productPriceLabel.setText(String.format("$%.2f", product.getPrice()));

        // Set the rating
        double avgRating = product.getAverageRating();
        if (avgRating > 0) {
            ratingLabel.setText("⭐".repeat((int) Math.round(avgRating)) + String.format(" (%.1f)", avgRating));
        } else {
            ratingLabel.setText("Not Rated");
        }

        String imageUrl = "/com/example/thefirstjavafx/images/" + product.getImageUrl();
        InputStream imageStream = getClass().getResourceAsStream(imageUrl);

        if (imageStream == null) {
            System.err.println("Could not find image: " + imageUrl + ". Loading default image.");
            imageStream = getClass().getResourceAsStream("/com/example/thefirstjavafx/images/default_product.png");
        }
        
        if (imageStream != null) {
            productImageView.setImage(new Image(imageStream));
        }

        SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, product.getQuantity(), 1);
        quantitySpinner.setValueFactory(valueFactory);
        
        if (product.getQuantity() <= 0) {
            quantitySpinner.setDisable(true);
            addToCartButton.setDisable(true);
            addToCartButton.setText("Out of Stock");
        }
    }

    public void setParentController(UserDashboardController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void handleAddToCart() {
        if (parentController != null && product != null) {
            int quantity = quantitySpinner.getValue();
            parentController.addProductToCart(product, quantity);
        }
    }

    private void handleCardClick(MouseEvent event) {
        // This is the robust way to check if the click was on an interactive element.
        // We traverse up from the element that was clicked. If we find a Button or Spinner
        // before we find the edge of our card, we ignore the click.
        if (event.getTarget() instanceof Node) {
            Node target = (Node) event.getTarget();
            while (target != null && target != cardPane) {
                if (target instanceof Button || target instanceof Spinner) {
                    return; // Ignore click on interactive elements
                }
                target = target.getParent();
            }
        }

        // If the click was not on an interactive element, open the detail view.
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/thefirstjavafx/views/product-detail-view.fxml"));
            Parent root = loader.load();

            ProductDetailController controller = loader.getController();
            controller.setProduct(product);

            Stage detailStage = new Stage();
            detailStage.initModality(Modality.APPLICATION_MODAL);
            detailStage.setTitle("Product Details: " + product.getName());
            detailStage.setScene(new Scene(root));
            detailStage.showAndWait();
            
            // After the detail view is closed, reload the products to reflect any new ratings.
            // This is better than clearCartAndRefresh() because it doesn't clear the cart.
            if (parentController != null) {
                parentController.loadProducts();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
