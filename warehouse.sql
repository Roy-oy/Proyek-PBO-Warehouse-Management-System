	CREATE DATABASE warehouse;

	USE warehouse;
    
    DROP TABLE IF EXISTS users, items, stock_history CASCADE;


	CREATE TABLE users (
		id INT PRIMARY KEY AUTO_INCREMENT,
		full_name VARCHAR(100) NOT NULL,
		username VARCHAR(50) UNIQUE NOT NULL,
		password VARCHAR(255) NOT NULL,
		created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
	);

	CREATE TABLE items (
		id INT PRIMARY KEY AUTO_INCREMENT,
		name VARCHAR(100) NOT NULL,
		category VARCHAR(50),
		stock INT DEFAULT 0,
		location VARCHAR(50),
		last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        is_deleted BOOLEAN DEFAULT FALSE
	);

	CREATE TABLE stock_history (
		id INT PRIMARY KEY AUTO_INCREMENT,
		item_id INT,
		quantity_change INT,
		type ENUM('IN', 'OUT'),
		description TEXT,
		created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
		FOREIGN KEY (item_id) REFERENCES items(id) 
	);


	SELECT * FROM users;
	SELECT * FROM items;
	SELECT * FROM stock_history;