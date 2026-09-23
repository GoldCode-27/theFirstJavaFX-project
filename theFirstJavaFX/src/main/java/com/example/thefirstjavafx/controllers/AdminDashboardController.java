package com.example.thefirstjavafx.controllers;

import com.example.thefirstjavafx.helpers.ImageTableCell;
import com.example.thefirstjavafx.main.Main;
import com.example.thefirstjavafx.models.Order;
import com.example.thefirstjavafx.models.Product;
import com.example.thefirstjavafx.models.User;
import com.example.thefirstjavafx.utils.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.stream.Collectors;

public class AdminDashboardController {

    // --- FXML Fields for Products Tab ---
    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, Integer> colProductId;
    @FXML private TableColumn<Product, String> colProductImage;
    @FXML private TableColumn<Product, String> colProductName;
    @FXML private TableColumn<Product, String> colProductCategory;
    @FXML private TableColumn<Product, Double> colProductPrice;
    @FXML private TableColumn<Product, Integer> colProductQuantity;
    @FXML private TextField nameField, categoryField, priceField, quantityField, imageUrlField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField productSearchField;
    @FXML private ImageView productEditorImageView;

    // --- FXML Fields for Users Tab ---
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> colUserId;
    @FXML private TableColumn<User, String> colUserFirstName;
    @FXML private TableColumn<User, String> colUserLastName;
    @FXML private TableColumn<User, String> colUserEmail;
    @FXML private TableColumn<User, String> colUserPhone;

    // --- FXML Fields for Orders Tab ---
    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, Integer> colOrderId;
    @FXML private TableColumn<Order, Integer> colOrderUserId;
    @FXML private TableColumn<Order, Integer> colOrderProductId;
    @FXML private TableColumn<Order, Integer> colOrderQuantity;
    @FXML private TableColumn<Order, Double> colOrderPrice;
    @FXML private TableColumn<Order, Timestamp> colOrderDate;
    @FXML private TableColumn<Order, String> colOrderPaymentMethod;

    // --- FXML Fields for Dashboard Tab ---
    @FXML private Label summaryLabel;

    // --- FXML Fields for Profile Tab ---
    @FXML private ImageView profileImageView;
    @FXML private TextField adminFirstNameField;
    @FXML private TextField adminLastNameField;
    @FXML private TextField adminPhoneField;
    @FXML private PasswordField adminPasswordField;

    private final ObservableList<Product> masterProductList = FXCollections.observableArrayList();
    private String newProfileImageName = null;

    @FXML
    public void initialize() {
        setupTableColumns();
        loadAllData();
        productSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterProducts(newVal));
        productsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateProductFields(newSelection);
            } else {
                clearProductFields();
            }
        });
        // Add a clip to the profile image view to make it circular
        Circle clip = new Circle(75, 75, 75);
        profileImageView.setClip(clip);
    }

    private void setupTableColumns() {
        colProductId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProductImage.setCellValueFactory(new PropertyValueFactory<>("imageUrl"));
        colProductImage.setCellFactory(param -> new ImageTableCell<>());
        colProductName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colProductCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colProductPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colProductQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUserFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colUserLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colUserEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colUserPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        colOrderId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colOrderUserId.setCellValueFactory(new PropertyValueFactory<>("userId"));
        colOrderProductId.setCellValueFactory(new PropertyValueFactory<>("productId"));
        colOrderQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colOrderPrice.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        colOrderDate.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        colOrderPaymentMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
    }

    private void loadAllData() {
        loadProducts();
        loadUsers();
        loadOrders();
        loadSummary();
        loadAdminProfile();
    }

    private void loadProducts() {
        masterProductList.clear();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM products")) {
            while (rs.next()) {
                masterProductList.add(new Product(
                    rs.getInt("id"), rs.getString("name"), rs.getString("category"),
                    rs.getDouble("price"), rs.getInt("quantity"), rs.getString("description"),
                    rs.getString("image_url")
                ));
            }
            productsTable.setItems(masterProductList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void filterProducts(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            productsTable.setItems(masterProductList);
            return;
        }
        String lowerCaseFilter = searchText.toLowerCase();
        ObservableList<Product> filteredList = masterProductList.stream()
            .filter(product -> product.getName().toLowerCase().contains(lowerCaseFilter) ||
                               product.getCategory().toLowerCase().contains(lowerCaseFilter))
            .collect(Collectors.toCollection(FXCollections::observableArrayList));
        productsTable.setItems(filteredList);
    }

    private void populateProductFields(Product product) {
        nameField.setText(product.getName());
        categoryField.setText(product.getCategory());
        priceField.setText(String.valueOf(product.getPrice()));
        quantityField.setText(String.valueOf(product.getQuantity()));
        descriptionArea.setText(product.getDescription());
        imageUrlField.setText(product.getImageUrl());

        // Update image preview
        String imageUrl = "/com/example/thefirstjavafx/images/" + product.getImageUrl();
        InputStream imageStream = getClass().getResourceAsStream(imageUrl);
        if (imageStream == null) {
            imageStream = getClass().getResourceAsStream("/com/example/thefirstjavafx/images/default_product.png");
        }
        if (imageStream != null) {
            productEditorImageView.setImage(new Image(imageStream));
        }
    }

    private void loadUsers() {
        ObservableList<User> userList = FXCollections.observableArrayList();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users WHERE role = 'user'")) {
            while (rs.next()) {
                userList.add(new User(rs.getInt("id"), rs.getString("first_name"), rs.getString("last_name"), rs.getString("email"), rs.getString("phone"), rs.getString("role"), rs.getString("profile_image_url")));
            }
            usersTable.setItems(userList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadOrders() {
        ObservableList<Order> orderList = FXCollections.observableArrayList();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM orders")) {
            while (rs.next()) {
                orderList.add(new Order(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("product_id"),
                        rs.getInt("quantity"),
                        rs.getDouble("total_price"),
                        rs.getTimestamp("order_date"),
                        rs.getString("payment_method")
                ));
            }
            ordersTable.setItems(orderList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadSummary() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS user_count, (SELECT SUM(total_price) FROM orders) AS total_sales FROM users WHERE role = 'user'")) {
            if (rs.next()) {
                summaryLabel.setText("Total Users: " + rs.getInt("user_count") + " | Total Sales: $" + String.format("%.2f", rs.getDouble("total_sales")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadAdminProfile() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, LoginController.currentUserId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                adminFirstNameField.setText(rs.getString("first_name"));
                adminLastNameField.setText(rs.getString("last_name"));
                adminPhoneField.setText(rs.getString("phone"));
                String imageUrl = rs.getString("profile_image_url");
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    InputStream imageStream = getClass().getResourceAsStream("/com/example/thefirstjavafx/images/profile_images/" + imageUrl);
                    if (imageStream == null) {
                        imageStream = getClass().getResourceAsStream("/com/example/thefirstjavafx/images/profile_images/default_avatar.png");
                    }
                    if (imageStream != null) {
                        profileImageView.setImage(new Image(imageStream));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleProfileImageBrowse() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(productsTable.getScene().getWindow());

        if (selectedFile != null) {
            try {
                URL imageUrl = getClass().getResource("/com/example/thefirstjavafx/images/profile_images/");
                if (imageUrl == null) {
                    System.err.println("Profile image directory not found!");
                    return;
                }
                Path destinationDir = Path.of(imageUrl.toURI());
                if (!Files.exists(destinationDir)) {
                    Files.createDirectories(destinationDir);
                }
                Path destinationFile = destinationDir.resolve(selectedFile.getName());
                Files.copy(selectedFile.toPath(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
                newProfileImageName = selectedFile.getName();
                profileImageView.setImage(new Image(selectedFile.toURI().toString()));
            } catch (IOException | URISyntaxException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleUpdateAdminProfile() {
        try (Connection conn = DBConnection.getConnection()) {
            StringBuilder sql = new StringBuilder("UPDATE users SET first_name = ?, last_name = ?, phone = ?");
            if (!adminPasswordField.getText().isEmpty()) {
                sql.append(", password = ?");
            }
            if (newProfileImageName != null) {
                sql.append(", profile_image_url = ?");
            }
            sql.append(" WHERE id = ?");

            PreparedStatement stmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;
            stmt.setString(paramIndex++, adminFirstNameField.getText());
            stmt.setString(paramIndex++, adminLastNameField.getText());
            stmt.setString(paramIndex++, adminPhoneField.getText());

            if (!adminPasswordField.getText().isEmpty()) {
                stmt.setString(paramIndex++, adminPasswordField.getText());
            }
            if (newProfileImageName != null) {
                stmt.setString(paramIndex++, newProfileImageName);
            }
            stmt.setInt(paramIndex, LoginController.currentUserId);

            stmt.executeUpdate();
            new Alert(Alert.AlertType.INFORMATION, "Profile updated successfully.").showAndWait();
            newProfileImageName = null; // Reset after update
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBrowseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Product Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(productsTable.getScene().getWindow());

        if (selectedFile != null) {
            try {
                URL imageUrl = getClass().getResource("/com/example/thefirstjavafx/images/");
                if (imageUrl == null) {
                    System.err.println("Image directory not found!");
                    return;
                }
                Path destinationDir = Path.of(imageUrl.toURI());
                Path destinationFile = destinationDir.resolve(selectedFile.getName());
                Files.copy(selectedFile.toPath(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
                imageUrlField.setText(selectedFile.getName());
                // Update the preview
                productEditorImageView.setImage(new Image(selectedFile.toURI().toString()));
            } catch (IOException | URISyntaxException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleAddProduct() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO products (name, category, price, quantity, description, image_url) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, nameField.getText());
            stmt.setString(2, categoryField.getText());
            stmt.setDouble(3, Double.parseDouble(priceField.getText()));
            stmt.setInt(4, Integer.parseInt(quantityField.getText()));
            stmt.setString(5, descriptionArea.getText());
            stmt.setString(6, imageUrlField.getText());
            stmt.executeUpdate();
            loadProducts();
            clearProductFields();
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUpdateProduct() {
        Product selectedProduct = productsTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a product to update.").showAndWait();
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE products SET name = ?, category = ?, price = ?, quantity = ?, description = ?, image_url = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, nameField.getText());
            stmt.setString(2, categoryField.getText());
            stmt.setDouble(3, Double.parseDouble(priceField.getText()));
            stmt.setInt(4, Integer.parseInt(quantityField.getText()));
            stmt.setString(5, descriptionArea.getText());
            stmt.setString(6, imageUrlField.getText());
            stmt.setInt(7, selectedProduct.getId());
            stmt.executeUpdate();
            loadProducts();
            clearProductFields();
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeleteProduct() {
        Product selectedProduct = productsTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a product to delete.").showAndWait();
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM products WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, selectedProduct.getId());
            stmt.executeUpdate();
            loadProducts();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleNewProduct() {
        productsTable.getSelectionModel().clearSelection();
        clearProductFields();
    }

    @FXML
    private void handleDeleteUser() {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) return;

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM users WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, selectedUser.getId());
            stmt.executeUpdate();
            loadUsers();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void clearProductFields() {
        nameField.clear();
        categoryField.clear();
        priceField.clear();
        quantityField.clear();
        descriptionArea.clear();
        imageUrlField.clear();
        productEditorImageView.setImage(null); // Clear the image preview
    }

    @FXML
    private void handleLogout() throws IOException {
        Main.showLoginView();
    }
}
