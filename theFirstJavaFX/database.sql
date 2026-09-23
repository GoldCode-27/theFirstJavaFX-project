-- E-Commerce Platform Database Schema

-- Create the database if it doesn't exist
CREATE DATABASE IF NOT EXISTS `javafx_ecommerce`;
USE `javafx_ecommerce`;

--

-- Table structure for table `users`
--
CREATE TABLE `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `first_name` varchar(50) NOT NULL,
  `last_name` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('user','admin') NOT NULL DEFAULT 'user',
  `profile_image_url` varchar(255) DEFAULT 'default_avatar.png',
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `users`
--
INSERT INTO `users` (`first_name`, `last_name`, `email`, `phone`, `password`, `role`, `profile_image_url`) VALUES
('Admin', 'User', 'admin@example.com', '1234567890', 'adminpass', 'admin', 'default_avatar.png'),
('John', 'Doe', 'john.doe@example.com', '0987654321', 'userpass', 'user', 'default_avatar.png');

--
-- Table structure for table `products`
--
CREATE TABLE `products` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `category` varchar(50) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `quantity` int(11) NOT NULL,
  `description` text DEFAULT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `products`
--
INSERT INTO `products` (`name`, `category`, `price`, `quantity`, `description`, `image_url`) VALUES
('Laptop Pro', 'Electronics', 999.99, 50, 'A high-performance laptop for all your needs.', 'laptop.png'),
('Smartphone X', 'Electronics', 799.50, 150, 'The latest smartphone with a stunning display.', 'smartphone.png'),
('Wireless Mouse', 'Accessories', 25.00, 300, 'Ergonomic wireless mouse with long battery life.', 'mouse.png'),
('Mechanical Keyboard', 'Accessories', 120.00, 100, 'RGB mechanical keyboard for gaming and productivity.', 'keyboard.png'),
('Java Programming Book', 'Books', 49.99, 200, 'A comprehensive guide to Java programming.', 'book.png');

--
-- Table structure for table `orders`
--
CREATE TABLE `orders` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `product_id` int(11) NOT NULL,
  `quantity` int(11) NOT NULL,
  `total_price` decimal(10,2) NOT NULL,
  `order_date` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
