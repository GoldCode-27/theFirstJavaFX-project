package com.example.thefirstjavafx.helpers;

import com.example.thefirstjavafx.models.Product;
import javafx.scene.control.TableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.InputStream;

public class ImageTableCell<T> extends TableCell<T, String> {
    private final ImageView imageView = new ImageView();

    public ImageTableCell() {
        imageView.setFitHeight(50);
        imageView.setFitWidth(50);
        imageView.setPreserveRatio(true);
        setGraphic(imageView);
        setPrefHeight(60);
    }

    @Override
    protected void updateItem(String imageUrl, boolean empty) {
        super.updateItem(imageUrl, empty);

        if (empty || imageUrl == null || imageUrl.isEmpty()) {
            imageView.setImage(null);
        } else {
            String fullImageUrl = "/com/example/thefirstjavafx/images/" + imageUrl;
            InputStream imageStream = getClass().getResourceAsStream(fullImageUrl);
            if (imageStream == null) {
                imageStream = getClass().getResourceAsStream("/com/example/thefirstjavafx/images/default_product.png");
            }
            if (imageStream != null) {
                imageView.setImage(new Image(imageStream));
            }
        }
    }
}
