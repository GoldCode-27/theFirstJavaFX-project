package com.example.thefirstjavafx.controllers;

import com.example.thefirstjavafx.main.Main;
import com.example.thefirstjavafx.models.Order;
import com.example.thefirstjavafx.models.Product;
import com.example.thefirstjavafx.utils.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserDashboardController {

    // --- FXML Fields ---
    @FXML private TilePane productsTilePane;
    @FXML private ListView<String> cartList;
    @FXML private Label totalLabel;
    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, Integer> colOrderId;
    @FXML private TableColumn<Order, Integer> colOrderProductId;
    @FXML private TableColumn<Order, Integer> colOrderQuantity;
    @FXML private TableColumn<Order, Double> colOrderPrice;
    @FXML private TableColumn<Order, Timestamp> colOrderDate;
    @FXML private TableColumn<Order, String> colPaymentMethod;
    @FXML private TextField firstNameField, lastNameField, phoneField;
    @FXML private PasswordField passwordField;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private ImageView profileImageView;

    // --- Instance Variables ---
    private final Map<Product, Integer> shoppingCart = new HashMap<>();
    private final ObservableList<Product> masterProductList = FXCollections.observableArrayList();
    private String newProfileImageName = null;

    @FXML
    public void initialize() {
        setupTableColumns();
        setupFilterControls();
        loadProducts();
        loadOrderHistory();
        loadProfile();
        loadCategories();
        // Add a clip to the profile image view to make it circular
        Circle clip = new Circle(75, 75, 75);
        profileImageView.setClip(clip);
    }

    private void setupTableColumns() {
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colOrderProductId.setCellValueFactory(new PropertyValueFactory<>("productId"));
        colOrderQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colOrderPrice.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        colOrderDate.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        colPaymentMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
    }

    private void setupFilterControls() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterAndDisplayProducts());
        categoryComboBox.valueProperty().addListener((obs, oldVal, newVal) -> filterAndDisplayProducts());
    }

    public void loadProducts() {
        Task<ObservableList<Product>> loadProductsTask = new Task<>() {
            @Override
            protected ObservableList<Product> call() throws Exception {
                ObservableList<Product> productList = FXCollections.observableArrayList();
                // SQL query to get products and their average rating
                String sql = "SELECT p.*, AVG(r.rating) as avg_rating " +
                             "FROM products p " +
                             "LEFT JOIN reviews r ON p.id = r.product_id " +
                             "GROUP BY p.id";
                try (Connection conn = DBConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    while (rs.next()) {
                        Product product = new Product(
                            rs.getInt("id"), rs.getString("name"), rs.getString("category"),
                            rs.getDouble("price"), rs.getInt("quantity"), rs.getString("description"),
                            rs.getString("image_url")
                        );
                        product.setAverageRating(rs.getDouble("avg_rating"));
                        productList.add(product);
                    }
                }
                return productList;
            }
        };

        loadProductsTask.setOnSucceeded(e -> {
            masterProductList.setAll(loadProductsTask.getValue());
            filterAndDisplayProducts();
        });

        loadProductsTask.setOnFailed(e -> loadProductsTask.getException().printStackTrace());
        new Thread(loadProductsTask).start();
    }

    private void loadCategories() {
        Task<ObservableList<String>> loadCategoriesTask = new Task<>() {
            @Override
            protected ObservableList<String> call() throws Exception {
                ObservableList<String> categories = FXCollections.observableArrayList("All Categories");
                String sql = "SELECT DISTINCT category FROM products ORDER BY category";
                try (Connection conn = DBConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    while (rs.next()) {
                        categories.add(rs.getString("category"));
                    }
                }
                return categories;
            }
        };
        
        loadCategoriesTask.setOnSucceeded(e -> categoryComboBox.setItems(loadCategoriesTask.getValue()));
        loadCategoriesTask.setOnFailed(e -> loadCategoriesTask.getException().printStackTrace());
        new Thread(loadCategoriesTask).start();
    }

    private void filterAndDisplayProducts() {
        productsTilePane.getChildren().clear();
        String searchText = searchField.getText().toLowerCase();
        String selectedCategory = categoryComboBox.getValue();

        List<Product> filteredList = new ArrayList<>();
        for (Product product : masterProductList) {
            boolean matchesSearch = product.getName().toLowerCase().contains(searchText);
            boolean matchesCategory = "All Categories".equals(selectedCategory) || selectedCategory == null || product.getCategory().equals(selectedCategory);

            if (matchesSearch && matchesCategory) {
                filteredList.add(product);
            }
        }

        for (Product product : filteredList) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/thefirstjavafx/views/product-card.fxml"));
                Node card = loader.load();
                ProductCardController controller = loader.getController();
                controller.setProduct(product);
                controller.setParentController(this);
                productsTilePane.getChildren().add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    public void addProductToCart(Product product, int quantity) {
        shoppingCart.merge(product, quantity, Integer::sum);
        updateCartView();
        new Alert(Alert.AlertType.INFORMATION, "Added " + quantity + " x " + product.getName() + " to cart.").showAndWait();
    }

    private void updateCartView() {
        ObservableList<String> items = FXCollections.observableArrayList();
        double total = 0.0;
        for (Map.Entry<Product, Integer> entry : shoppingCart.entrySet()) {
            Product p = entry.getKey();
            Integer q = entry.getValue();
            items.add(String.format("%s (x%d) - $%.2f", p.getName(), q, p.getPrice() * q));
            total += p.getPrice() * q;
        }
        cartList.setItems(items);
        totalLabel.setText(String.format("Total: $%.2f", total));
    }

    @FXML
    private void handleCheckout() {
        if (shoppingCart.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Your cart is empty.").showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/thefirstjavafx/views/payment-view.fxml"));
            Parent root = loader.load();

            double total = 0;
            for (Map.Entry<Product, Integer> entry : shoppingCart.entrySet()) {
                total += entry.getKey().getPrice() * entry.getValue();
            }

            PaymentController paymentController = loader.getController();
            paymentController.setData(this, shoppingCart, total);

            Stage paymentStage = new Stage();
            paymentStage.initModality(Modality.APPLICATION_MODAL);
            paymentStage.setTitle("Complete Your Payment");
            paymentStage.setScene(new Scene(root));
            paymentStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Checkout Error");
            alert.setHeaderText("Could not open the payment window.");
            alert.setContentText("There was an error loading the payment view. Please check the console for more details.\n" + e.getMessage());
            alert.showAndWait();
        }
    }

    public void clearCartAndRefresh() {
        shoppingCart.clear();
        updateCartView();
        loadProducts();
        loadOrderHistory();
    }

    private void loadOrderHistory() {
        ObservableList<Order> orderList = FXCollections.observableArrayList();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM orders WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, LoginController.currentUserId);
            ResultSet rs = stmt.executeQuery();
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

    private void loadProfile() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, LoginController.currentUserId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                firstNameField.setText(rs.getString("first_name"));
                lastNameField.setText(rs.getString("last_name"));
                phoneField.setText(rs.getString("phone"));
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
        File selectedFile = fileChooser.showOpenDialog(productsTilePane.getScene().getWindow());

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
    private void handleUpdateProfile() {
        try (Connection conn = DBConnection.getConnection()) {
            StringBuilder sql = new StringBuilder("UPDATE users SET first_name = ?, last_name = ?, phone = ?");
            if (!passwordField.getText().isEmpty()) {
                sql.append(", password = ?");
            }
            if (newProfileImageName != null) {
                sql.append(", profile_image_url = ?");
            }
            sql.append(" WHERE id = ?");

            PreparedStatement stmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;
            stmt.setString(paramIndex++, firstNameField.getText());
            stmt.setString(paramIndex++, lastNameField.getText());
            stmt.setString(paramIndex++, phoneField.getText());

            if (!passwordField.getText().isEmpty()) {
                stmt.setString(paramIndex++, passwordField.getText());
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
    private void handleLogout() throws IOException {
        Main.showLoginView();
    }
}
