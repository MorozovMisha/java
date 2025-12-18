-- ===== DATABASE CREATION =====
DROP DATABASE IF EXISTS bankmanager_db;
CREATE DATABASE bankmanager_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bankmanager_db;

-- ===== USERS TABLE =====
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    status ENUM('ACTIVE', 'BLOCKED', 'DELETED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== ACCOUNTS TABLE =====
CREATE TABLE accounts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    account_type ENUM('CHECKING', 'SAVINGS') NOT NULL,
    currency ENUM('RUB', 'USD', 'EUR') DEFAULT 'RUB',
    balance DECIMAL(15, 2) DEFAULT 0.00,
    status ENUM('ACTIVE', 'CLOSED', 'FROZEN') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_account_number (account_number),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== LOANS TABLE =====
CREATE TABLE loans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    account_id INT NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    annual_rate DECIMAL(5, 2) NOT NULL,
    term_months INT NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'ACTIVE', 'CLOSED', 'REJECTED') DEFAULT 'PENDING',
    remaining_balance DECIMAL(15, 2),
    paid_amount DECIMAL(15, 2) DEFAULT 0.00,
    monthly_payment DECIMAL(10, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP NULL,
    closed_at TIMESTAMP NULL,
    next_payment_date DATE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (account_id) REFERENCES accounts(id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== LOAN_PAYMENTS TABLE =====
CREATE TABLE loan_payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    loan_id INT NOT NULL,
    payment_date DATE NOT NULL,
    principal DECIMAL(10, 2) NOT NULL,
    interest DECIMAL(10, 2) NOT NULL,
    total_payment DECIMAL(10, 2) NOT NULL,
    status ENUM('PENDING', 'PAID', 'OVERDUE') DEFAULT 'PENDING',
    paid_date TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (loan_id) REFERENCES loans(id),
    INDEX idx_loan_id (loan_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== DEPOSITS TABLE =====
CREATE TABLE deposits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    account_id INT NOT NULL,
    initial_amount DECIMAL(15, 2) NOT NULL,
    annual_rate DECIMAL(5, 2) NOT NULL,
    term_days INT NOT NULL,
    current_balance DECIMAL(15, 2),
    accumulated_interest DECIMAL(15, 2) DEFAULT 0.00,
    status ENUM('ACTIVE', 'CLOSED', 'MATURED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    maturity_date DATE NOT NULL,
    closed_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (account_id) REFERENCES accounts(id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== TRANSACTIONS TABLE =====
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    from_account_id INT,
    to_account_id INT,
    transaction_type VARCHAR(50) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    description VARCHAR(255),
    status ENUM('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED') DEFAULT 'PENDING',
    reference_id VARCHAR(100) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    FOREIGN KEY (from_account_id) REFERENCES accounts(id),
    FOREIGN KEY (to_account_id) REFERENCES accounts(id),
    INDEX idx_from_account (from_account_id),
    INDEX idx_to_account (to_account_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== NOTIFICATIONS TABLE =====
CREATE TABLE notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== SAMPLE DATA =====
INSERT INTO users (username, email, password_hash, full_name, role) VALUES
('admin', 'admin@bankmanager.com', 'admin_hash_2025', 'Administrator', 'ADMIN'),
('john_doe', 'john@example.com', 'user_hash_2025', 'John Doe', 'USER'),
('jane_smith', 'jane@example.com', 'user_hash_2025', 'Jane Smith', 'USER');

INSERT INTO accounts (user_id, account_number, account_type, currency, balance) VALUES
(2, '40817810123456789001', 'CHECKING', 'RUB', 500000.00),
(2, '42807810987654321001', 'SAVINGS', 'RUB', 1000000.00),
(3, '40817810111111111001', 'CHECKING', 'USD', 50000.00);
