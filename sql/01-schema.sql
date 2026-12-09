-- MySQL 5.7+; run 00-database.sql before this file.
USE agri_help;
CREATE TABLE IF NOT EXISTS users (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(40) NOT NULL UNIQUE,
 password VARCHAR(300) NOT NULL, name VARCHAR(60) NOT NULL, phone VARCHAR(30) NOT NULL,
 role VARCHAR(20) NOT NULL, enabled INT NOT NULL DEFAULT 1, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS categories (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(40) NOT NULL UNIQUE, description VARCHAR(300) NOT NULL DEFAULT '', enabled INT NOT NULL DEFAULT 1) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS products (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, owner_id BIGINT NOT NULL, category_id BIGINT NOT NULL,
 name VARCHAR(100) NOT NULL, origin VARCHAR(120) NOT NULL, quantity DECIMAL(12,2) NOT NULL,
 unit VARCHAR(10) NOT NULL, price DECIMAL(12,2) NOT NULL, supply_start DATE NOT NULL, supply_date DATE NOT NULL,
 reason VARCHAR(1500) NOT NULL, image VARCHAR(200) DEFAULT '', phone VARCHAR(30) NOT NULL,
 status VARCHAR(20) NOT NULL DEFAULT 'PENDING', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 INDEX idx_products_status_supply(status,supply_date), INDEX idx_products_category(category_id), INDEX idx_products_created(created_at), INDEX idx_products_name(name), INDEX idx_products_origin(origin),
 FOREIGN KEY(owner_id) REFERENCES users(id), FOREIGN KEY(category_id) REFERENCES categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS reviews (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, product_id BIGINT NOT NULL, admin_id BIGINT NOT NULL,
 result VARCHAR(20) NOT NULL, comment VARCHAR(500) NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 INDEX idx_reviews_product(product_id),
 FOREIGN KEY(product_id) REFERENCES products(id), FOREIGN KEY(admin_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS applications (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, product_id BIGINT NOT NULL, buyer_id BIGINT NOT NULL,
 quantity DECIMAL(12,2) NOT NULL, note VARCHAR(1000) NOT NULL, phone VARCHAR(30) NOT NULL,
 status VARCHAR(20) NOT NULL DEFAULT 'PENDING', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 INDEX idx_applications_product_buyer(product_id,buyer_id,status), INDEX idx_applications_status(status),
 FOREIGN KEY(product_id) REFERENCES products(id), FOREIGN KEY(buyer_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS notices (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(120) NOT NULL, content VARCHAR(5000) NOT NULL,
 admin_id BIGINT NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(admin_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
