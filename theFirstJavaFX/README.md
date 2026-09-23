# JavaFX E-Commerce Platform: A Deep Dive

This document provides a comprehensive overview of the JavaFX E-Commerce Application, detailing its architecture, the purpose of each file and folder, and how all the components are integrated to deliver a fully functional desktop application.

## 1. Project Overview

This application is a complete, role-based e-commerce platform built with JavaFX for the user interface and MySQL for the database. It serves two main actors:
- **Admin**: Manages the entire platform, including users, products, and orders.
- **User (Customer)**: Can register, browse products, manage a shopping cart, and place orders.

### Technology Stack
- **UI Framework**: JavaFX 21
- **Build Tool**: Apache Maven
- **Database**: MySQL (managed via XAMPP)
- **Programming Language**: Java 21
- **Core Pattern**: Model-View-Controller (MVC)

---

## 2. Project Structure and File Purposes

The project is organized into a standard Maven directory structure, with a clear separation of concerns following the MVC pattern.

```
.
├── pom.xml             # Maven configuration (dependencies and build settings)
├── database.sql        # The complete SQL script to set up the database
├── README.md           # This documentation file
└── src
    └── main
        ├── java/com/example/thefirstjavafx/
        │   ├── controllers/  # Contains all UI logic
        │   ├── helpers/      # Contains UI helper classes
        │   ├── main/         # The main entry point of the application
        │   ├── models/       # Data objects representing database entities
        │   └── utils/        # Shared utility classes (like DB connection)
        │
        └── resources/com/example/thefirstjavafx/
            ├── css/          # Stylesheets for the application's look and feel
            ├── images/       # Stores all product images
            └── views/        # FXML files that define the UI layout
```

### `src/main/java` - The Java Source Code

#### `main` Package
- **`Main.java`**: The heart of the application.
    - **Purpose**: It's the main entry point that launches the JavaFX application.
    - **Integration**: It holds the primary `Stage` and contains methods (`showLoginView()`, `showAdminDashboard()`, etc.) to switch between different scenes (views). It acts as the central navigator.

#### `models` Package
- **Purpose**: These are simple Java classes (POJOs) that model the data from our database tables. They are used to hold data retrieved from the database and to populate UI elements.
- **`User.java`**: Represents a single user from the `users` table.
- **`Product.java`**: Represents a single product from the `products` table. It also contains an `ImageView` property to directly assist in displaying the image in the UI.
- **`Order.java`**: Represents a single order from the `orders` table.

#### `utils` Package
- **Purpose**: Contains reusable utility classes that can be accessed from anywhere in the application.
- **`DBConnection.java`**: A critical utility class.
    - **Integration**: It provides a single, static method `getConnection()` that any controller can call to establish a connection with the MySQL database. This centralizes the database connection logic, making it easy to manage credentials and the database URL.

#### `controllers` Package
- **Purpose**: These classes contain the "glue" logic that connects the FXML views (the UI) to the data models and the database. They handle user actions like button clicks and manage the flow of data.
- **`LoginController.java`**:
    - **Linked to**: `login-view.fxml`
    - **Integration**: It validates user and admin credentials by calling `DBConnection` to query the database. Upon success, it calls the appropriate method in `Main.java` to navigate to the correct dashboard.
- **`RegisterController.java`**:
    - **Linked to**: `register-view.fxml`
    - **Integration**: It validates user input and inserts a new record into the `users` table in the database.
- **`AdminDashboardController.java`**:
    - **Linked to**: `admin-dashboard.fxml`
    - **Integration**: This is a major controller that fetches and displays all users, products, and orders in `TableView`s. It handles product creation (including file browsing and copying images), updates, and deletions.
- **`UserDashboardController.java`**:
    - **Linked to**: `user-dashboard.fxml`
    - **Integration**: It fetches products from the database and dynamically creates `product-card.fxml` instances for each one. It manages the shopping cart, checkout process, and user profile updates.
- **`ProductCardController.java`**:
    - **Linked to**: `product-card.fxml`
    - **Integration**: It controls a single product card in the user's view. It receives a `Product` object from the `UserDashboardController` and displays its details. It handles the "Add to Cart" action, calling a method back in its parent controller.

#### `helpers` Package
- **Purpose**: Provides specialized, reusable UI components.
- **`ImageTableCell.java`**:
    - **Integration**: This is a custom `TableCell` used by the `TableView` in the `AdminDashboardController`. Its sole job is to take a filename (like `"laptop.png"`) and render it as an actual `ImageView` inside a table cell, making the admin dashboard more visual.

### `src/main/resources` - Non-Code Assets

#### `views` Folder
- **Purpose**: Contains all the FXML files, which are XML-based files that define the structure and layout of the user interface.
- **Integration**: Each FXML file is linked to a specific controller via the `fx:controller` attribute at the top of the file (e.g., `<BorderPane fx:controller="com.example.thefirstjavafx.controllers.AdminDashboardController">`).

#### `css` Folder
- **Purpose**: Contains the CSS files that style the application, controlling colors, fonts, spacing, and animations.
- **Integration**: The FXML files link to these stylesheets. `common.css` contains general styles for buttons and tables, while `dashboard.css` and `auth.css` provide more specific styling for those views.

#### `images` Folder
- **Purpose**: This folder is the designated storage for all product images.
- **Integration**: When the admin browses and selects an image, the `AdminDashboardController` copies that file into this directory. Both the `ProductCardController` (for the user) and the `ImageTableCell` (for the admin) load images from this folder to display them in the UI.

---

## 3. How It All Works Together: The Application Flow

1.  **Startup**: `Main.java` runs, loads `login-view.fxml` and its controller `LoginController`, and displays the login window.

2.  **Authentication**: The user enters their credentials. `LoginController` queries the database. If the user is `"admin"`, `Main.java` is instructed to load the `admin-dashboard.fxml` scene. Otherwise, `user-dashboard.fxml` is loaded.

3.  **Data Display**:
    - Once a dashboard is loaded (e.g., `AdminDashboardController`), its `initialize()` method is automatically called.
    - The controller calls `DBConnection.getConnection()` to connect to the database.
    - It executes `SELECT` queries to fetch data.
    - The raw data from the `ResultSet` is used to create instances of the `Product`, `User`, or `Order` models.
    - These model objects are added to an `ObservableList`, which is then set as the data source for a `TableView` or used to generate product cards. The UI updates automatically.

4.  **User Interaction**:
    - A user clicks the "Add to Cart" button on a product card.
    - This triggers the `handleAddToCart()` method in that card's `ProductCardController`.
    - The `ProductCardController` then calls a method on the main `UserDashboardController` (passed to it during creation) to add the product to the central shopping cart.
    - When the admin clicks "Browse...", the `handleBrowseImage()` method in `AdminDashboardController` opens a `FileChooser`. When a file is chosen, it is physically copied into the `resources/images` folder, and its name is placed in the `imageUrlField`.

This architecture ensures that each part of the application has a single responsibility, making the project robust, maintainable, and easy to understand.
