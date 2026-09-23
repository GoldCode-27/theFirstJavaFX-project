package com.example.thefirstjavafx.models;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.InputStream;

public class Product {
    private final SimpleIntegerProperty id;
    private final SimpleStringProperty name;
    private final SimpleStringProperty category;
    private final SimpleDoubleProperty price;
    private final SimpleIntegerProperty quantity;
    private final SimpleStringProperty description;
    private final SimpleStringProperty imageUrl;
    private final SimpleObjectProperty<ImageView> image;
    private final SimpleDoubleProperty averageRating;

    public Product(int id, String name, String category, double price, int quantity, String description, String imageUrl) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.category = new SimpleStringProperty(category);
        this.price = new SimpleDoubleProperty(price);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.description = new SimpleStringProperty(description);
        this.imageUrl = new SimpleStringProperty(imageUrl);
        this.averageRating = new SimpleDoubleProperty(0.0);

        // Create and configure the ImageView for the table
        ImageView imageView = new ImageView();
        String fullImageUrl = "/com/example/thefirstjavafx/images/" + getImageUrl();
        InputStream imageStream = getClass().getResourceAsStream(fullImageUrl);
        if (imageStream == null) {
            imageStream = getClass().getResourceAsStream("/com/example/thefirstjavafx/images/default_product.png");
        }
        if (imageStream != null) {
            imageView.setImage(new Image(imageStream));
        }
        imageView.setFitHeight(50);
        imageView.setFitWidth(50);
        imageView.setPreserveRatio(true);
        this.image = new SimpleObjectProperty<>(imageView);
    }

    // --- Getters and Setters ---
    public int getId() { return id.get(); }
    public String getName() { return name.get(); }
    public String getCategory() { return category.get(); }
    public double getPrice() { return price.get(); }
    public int getQuantity() { return quantity.get(); }
    public String getDescription() { return description.get(); }
    public String getImageUrl() { return imageUrl.get(); }
    public ImageView getImage() { return image.get(); }
    public double getAverageRating() { return averageRating.get(); }

    public void setImageUrl(String url) { this.imageUrl.set(url); }
    public void setAverageRating(double rating) { this.averageRating.set(rating); }


    // --- JavaFX Property Getters ---
    public SimpleIntegerProperty idProperty() { return id; }
    public SimpleStringProperty nameProperty() { return name; }
    public SimpleStringProperty categoryProperty() { return category; }
    public SimpleDoubleProperty priceProperty() { return price; }
    public SimpleIntegerProperty quantityProperty() { return quantity; }
    public SimpleStringProperty descriptionProperty() { return description; }
    public SimpleStringProperty imageUrlProperty() { return imageUrl; }
    public SimpleObjectProperty<ImageView> imageProperty() { return image; }
    public SimpleDoubleProperty averageRatingProperty() { return averageRating; }
}
