-- SQL Schema for Chat Application (Compatible with MySQL and PostgreSQL)

CREATE DATABASE IF NOT EXISTS chatapp;
USE chatapp;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY, -- For PostgreSQL, use SERIAL PRIMARY KEY
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Chat Rooms Table
CREATE TABLE IF NOT EXISTS chat_rooms (
    id INT AUTO_INCREMENT PRIMARY KEY, -- For PostgreSQL, use SERIAL PRIMARY KEY
    name VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Messages Table
CREATE TABLE IF NOT EXISTS messages (
    id INT AUTO_INCREMENT PRIMARY KEY, -- For PostgreSQL, use SERIAL PRIMARY KEY
    room_id INT, -- NULL for private messages
    recipient_id INT, -- NULL for public room messages
    sender_id INT NOT NULL,
    message_text TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES chat_rooms(id) ON DELETE SET NULL,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (recipient_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Seed default chat room
-- For MySQL:
INSERT IGNORE INTO chat_rooms (name) VALUES ('Lounge');
-- For PostgreSQL (uncomment if using PostgreSQL):
-- INSERT INTO chat_rooms (name) VALUES ('Lounge') ON CONFLICT (name) DO NOTHING;
