-- Database setup script for AlwaysOn API
-- Run this script once on your MySQL database (alwayson_db)

-- 1. Tables Creation
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    public_key TEXT,
    encrypted_private_key TEXT
);

CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room VARCHAR(255) NOT NULL,
    sender VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    status INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Stored Procedures for Users
DROP PROCEDURE IF EXISTS sp_get_user_by_username;
DROP PROCEDURE IF EXISTS sp_get_user_summaries;
DROP PROCEDURE IF EXISTS sp_get_user_details;
DELIMITER //
CREATE PROCEDURE sp_get_user_by_username(IN p_username VARCHAR(255))
BEGIN
    SELECT * FROM users WHERE username = p_username;
END //

CREATE PROCEDURE sp_get_user_summaries()
BEGIN
    SELECT id, username, role FROM users ORDER BY username ASC;
END //

CREATE PROCEDURE sp_get_user_details(IN p_id BIGINT)
BEGIN
    SELECT id, username, role, public_key FROM users WHERE id = p_id;
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_create_user;
DELIMITER //
CREATE PROCEDURE sp_create_user(
    IN p_username VARCHAR(255),
    IN p_password VARCHAR(255),
    IN p_role VARCHAR(50))
BEGIN
    INSERT INTO users (username, password, role) VALUES (p_username, p_password, p_role);
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_update_user_keys;
DELIMITER //
CREATE PROCEDURE sp_update_user_keys(
    IN p_username VARCHAR(255),
    IN p_public_key TEXT,
    IN p_encrypted_private_key TEXT)
BEGIN
    UPDATE users SET public_key = p_public_key, encrypted_private_key = p_encrypted_private_key WHERE username = p_username;
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_get_all_usernames;
DELIMITER //
CREATE PROCEDURE sp_get_all_usernames()
BEGIN
    SELECT username FROM users ORDER BY username ASC;
END //
DELIMITER ;

-- 3. Stored Procedures for Rooms
DROP PROCEDURE IF EXISTS sp_create_room;
DELIMITER //
CREATE PROCEDURE sp_create_room(IN p_name VARCHAR(255), IN p_created_by VARCHAR(255))
BEGIN
    INSERT IGNORE INTO rooms (name, created_by) VALUES (p_name, p_created_by);
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_get_all_rooms;
DELIMITER //
CREATE PROCEDURE sp_get_all_rooms()
BEGIN
    SELECT name FROM rooms ORDER BY name ASC;
END //
DELIMITER ;

-- 4. Stored Procedures for Messages
DROP PROCEDURE IF EXISTS sp_save_message;
DELIMITER //
CREATE PROCEDURE sp_save_message(
    IN p_room VARCHAR(255),
    IN p_sender VARCHAR(255),
    IN p_content TEXT)
BEGIN
    INSERT INTO messages (room, sender, content, status) VALUES (p_room, p_sender, p_content, 0);
    SELECT LAST_INSERT_ID();
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_update_message_status;
DELIMITER //
CREATE PROCEDURE sp_update_message_status(
    IN p_id BIGINT, IN p_status INT)
BEGIN
    UPDATE messages SET status = p_status WHERE id = p_id AND status < p_status;
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_get_messages_by_room;
DELIMITER //
CREATE PROCEDURE sp_get_messages_by_room(IN p_room VARCHAR(255))
BEGIN
    SELECT * FROM messages WHERE room = p_room ORDER BY created_at ASC;
END //
DELIMITER ;

-- 5. Seed Initial Data
INSERT IGNORE INTO rooms (name, created_by) VALUES ('general', 'system');
INSERT IGNORE INTO rooms (name, created_by) VALUES ('engineering', 'system');
INSERT IGNORE INTO rooms (name, created_by) VALUES ('support', 'system');
INSERT IGNORE INTO rooms (name, created_by) VALUES ('random', 'system');

-- Note: User seeding should be done via CALL sp_create_user('username', 'bcrypt_password_hash', 'ROLE_NAME');
-- The default password 'AlwaysOn@2026' requires a BCrypt hash for Spring Security to work.

