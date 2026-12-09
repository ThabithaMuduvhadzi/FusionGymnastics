-- ============================================================
-- Gymnastics Centre Management System - Database Schema
-- ============================================================
-- This script creates the database, tables, and sample data.
-- Run this script in MySQL before deploying the application.
-- ============================================================

-- Create the database
CREATE DATABASE IF NOT EXISTS gymnastics_centre
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gymnastics_centre;

-- ============================================================
-- TABLE: users
-- Stores user accounts for authentication and authorisation.
-- ============================================================
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    role ENUM('ADMIN', 'COACH') NOT NULL DEFAULT 'COACH',
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: coaches
-- Stores coach personal details. Linked to a user account.
-- ============================================================
CREATE TABLE coaches (
    coach_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    specialization VARCHAR(100),
    date_of_birth DATE,
    hire_date DATE,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: gymnasts
-- Stores gymnast personal details and enrolment information.
-- ============================================================
CREATE TABLE gymnasts (
    gymnast_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    date_of_birth DATE,
    gender ENUM('Male', 'Female', 'Other'),
    email VARCHAR(100),
    phone VARCHAR(20),
    address TEXT,
    emergency_contact_name VARCHAR(100),
    emergency_contact_phone VARCHAR(20),
    skill_level ENUM('Beginner', 'Intermediate', 'Advanced', 'Elite') DEFAULT 'Beginner',
    enrollment_date DATE,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: training_groups
-- Stores training group details and capacity.
-- ============================================================
CREATE TABLE training_groups (
    group_id INT AUTO_INCREMENT PRIMARY KEY,
    group_name VARCHAR(100) NOT NULL,
    description TEXT,
    skill_level ENUM('Beginner', 'Intermediate', 'Advanced', 'Elite') DEFAULT 'Beginner',
    max_capacity INT DEFAULT 20,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: group_gymnasts
-- Many-to-many link between training groups and gymnasts.
-- ============================================================
CREATE TABLE group_gymnasts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    gymnast_id INT NOT NULL,
    assigned_date DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (group_id) REFERENCES training_groups(group_id) ON DELETE CASCADE,
    FOREIGN KEY (gymnast_id) REFERENCES gymnasts(gymnast_id) ON DELETE CASCADE,
    UNIQUE KEY uk_group_gymnast (group_id, gymnast_id)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: group_coaches
-- Many-to-many link between training groups and coaches.
-- ============================================================
CREATE TABLE group_coaches (
    id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    coach_id INT NOT NULL,
    assigned_date DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (group_id) REFERENCES training_groups(group_id) ON DELETE CASCADE,
    FOREIGN KEY (coach_id) REFERENCES coaches(coach_id) ON DELETE CASCADE,
    UNIQUE KEY uk_group_coach (group_id, coach_id)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: training_sessions
-- Stores scheduled training sessions with date, time and venue.
-- ============================================================
CREATE TABLE training_sessions (
    session_id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    coach_id INT,
    session_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    location VARCHAR(100),
    status ENUM('Scheduled', 'Completed', 'Cancelled') DEFAULT 'Scheduled',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (group_id) REFERENCES training_groups(group_id) ON DELETE CASCADE,
    FOREIGN KEY (coach_id) REFERENCES coaches(coach_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: attendance
-- Records gymnast attendance for each training session.
-- ============================================================
CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    session_id INT NOT NULL,
    gymnast_id INT NOT NULL,
    status ENUM('Present', 'Absent') NOT NULL DEFAULT 'Absent',
    recorded_by INT,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    FOREIGN KEY (session_id) REFERENCES training_sessions(session_id) ON DELETE CASCADE,
    FOREIGN KEY (gymnast_id) REFERENCES gymnasts(gymnast_id) ON DELETE CASCADE,
    FOREIGN KEY (recorded_by) REFERENCES users(user_id) ON DELETE SET NULL,
    UNIQUE KEY uk_session_gymnast (session_id, gymnast_id)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: memberships
-- Tracks gymnast membership periods, types and fees.
-- ============================================================
CREATE TABLE memberships (
    membership_id INT AUTO_INCREMENT PRIMARY KEY,
    gymnast_id INT NOT NULL,
    membership_type VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status ENUM('Active', 'Expired', 'Cancelled') DEFAULT 'Active',
    fee DECIMAL(10,2),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (gymnast_id) REFERENCES gymnasts(gymnast_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: activity_logs
-- Records user actions for auditing purposes.
-- ============================================================
CREATE TABLE activity_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    action VARCHAR(255) NOT NULL,
    details TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: centre_settings
-- Stores configurable centre information as key-value pairs.
-- ============================================================
CREATE TABLE centre_settings (
    setting_id INT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(50) NOT NULL UNIQUE,
    setting_value TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- ============================================================
-- SAMPLE DATA
-- All names and details are entirely fictional.
-- ============================================================

-- -------------------------------------------------------
-- Default admin account
-- Password: admin123 (BCrypt hashed)
-- -------------------------------------------------------
INSERT INTO users (username, password_hash, full_name, email, role, is_active) VALUES
('admin',    '$2a$10$2M/hzergmKUcuqhdWVtQhOiqEgWmhskML22LoKHSTnF0GKjWeFmYG', 'System Administrator', 'admin@gymcentre.com',       'ADMIN', 1);