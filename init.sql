-- Create Single Unified Database
CREATE DATABASE IF NOT EXISTS medicare_db;
USE medicare_db;

-- --------------------------------------------------------
-- Users Table (Auth Service)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Seed Default Accounts (Passwords are BCrypt hashes of 'password123')
INSERT INTO users (email, password, role, is_active) VALUES
('admin@medicare.com', '$2a$10$SQa3d3EaljTYqc2FfJg9uudg6V6ibVJmFXZeNzSfmkO7Rs4L68g8e', 'ADMIN', 1),
('customer@medicare.com', '$2a$10$SQa3d3EaljTYqc2FfJg9uudg6V6ibVJmFXZeNzSfmkO7Rs4L68g8e', 'CUSTOMER', 1),
('pharmacist@medicare.com', '$2a$10$SQa3d3EaljTYqc2FfJg9uudg6V6ibVJmFXZeNzSfmkO7Rs4L68g8e', 'PHARMACIST', 1)
ON DUPLICATE KEY UPDATE email=email;

-- --------------------------------------------------------
-- User Profiles Table (User Service)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    phone VARCHAR(20) NOT NULL,
    address TEXT,
    gender VARCHAR(10),
    date_of_birth DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Seed profiles corresponding to auth users
INSERT INTO user_profiles (user_id, first_name, last_name, phone, address, gender, date_of_birth) VALUES
(1, 'System', 'Administrator', '9999999999', 'MediCare Headquarters, Bangalore', 'Male', '1990-01-01'),
(2, 'John', 'Doe', '9876543210', '123 Main St, New York', 'Male', '1995-05-15'),
(3, 'Sarah', 'Connor', '9123456789', '456 Medical Lane, Boston', 'Female', '1988-10-20')
ON DUPLICATE KEY UPDATE user_id=user_id;

-- --------------------------------------------------------
-- Categories Table (Medicine Service)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    image_url VARCHAR(255)
);

-- --------------------------------------------------------
-- Medicines Table (Medicine Service)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS medicines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    manufacturer VARCHAR(100),
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category_id BIGINT,
    prescription_required BOOLEAN DEFAULT FALSE,
    image_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- Seed Categories
INSERT INTO categories (id, name, description, image_url) VALUES
(1, 'Analgesics', 'Pain relief medications', 'https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=500'),
(2, 'Antibiotics', 'Bacterial infection treatments', 'https://images.unsplash.com/photo-1550572017-edd951b55104?w=500'),
(3, 'Cardiovascular', 'Heart and blood pressure care', 'https://images.unsplash.com/photo-1607619056574-7b8d304f3c6f?w=500'),
(4, 'Vitamins & Supplements', 'Daily nutritional support', 'https://images.unsplash.com/photo-1616679911721-eff6eec18fcd?w=500')
ON DUPLICATE KEY UPDATE id=id;

-- Seed Medicines
INSERT INTO medicines (id, name, brand, manufacturer, description, price, category_id, prescription_required, image_url) VALUES
(1, 'Paracetamol 500mg', 'Crocin', 'GlaxoSmithKline', 'Relieves mild to moderate pain and reduces fever.', 15.50, 1, 0, 'https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=500'),
(2, 'Amoxicillin 500mg', 'Amoxil', 'Novartis', 'Broad-spectrum penicillin antibiotic for infections.', 45.00, 2, 1, 'https://images.unsplash.com/photo-1550572017-edd951b55104?w=500'),
(3, 'Atorvastatin 10mg', 'Lipitor', 'Pfizer', 'Statins medication used to prevent cardiovascular disease.', 120.00, 3, 1, 'https://images.unsplash.com/photo-1607619056574-7b8d304f3c6f?w=500'),
(4, 'Vitamin C 500mg', 'Celin', 'Haleon', 'Ascorbic acid tablet for immunity support.', 30.00, 4, 0, 'https://images.unsplash.com/photo-1616679911721-eff6eec18fcd?w=500')
ON DUPLICATE KEY UPDATE id=id;

-- --------------------------------------------------------
-- Inventory Table (Inventory Service)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medicine_id BIGINT UNIQUE NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    min_threshold INT NOT NULL DEFAULT 10,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS stock_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medicine_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    remarks VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE
);

-- Seed Inventory
INSERT INTO inventory (medicine_id, quantity, min_threshold) VALUES
(1, 100, 15),
(2, 50, 10),
(3, 30, 5),
(4, 200, 20)
ON DUPLICATE KEY UPDATE medicine_id=medicine_id;
