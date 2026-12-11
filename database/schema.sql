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
-- ============================================================

-- -------------------------------------------------------
-- User accounts (all demo passwords: admin123, BCrypt hashed)
-- -------------------------------------------------------
INSERT INTO users (username, password_hash, full_name, email, role, is_active) VALUES
('admin',         '$2a$10$2M/hzergmKUcuqhdWVtQhOiqEgWmhskML22LoKHSTnF0GKjWeFmYG', 'System Administrator', 'admin@fusiongymnastics.co.za',           'ADMIN', 1),
('thabitha',      '$2a$10$2M/hzergmKUcuqhdWVtQhOiqEgWmhskML22LoKHSTnF0GKjWeFmYG', 'Thabitha Muduvhadzi',  'thabitha.muduvhadzi@fusiongymnastics.co.za', 'ADMIN', 1),
('jane.louw',     '$2a$10$2M/hzergmKUcuqhdWVtQhOiqEgWmhskML22LoKHSTnF0GKjWeFmYG', 'Jane Louw',            'jane.louw@fusiongymnastics.co.za',       'COACH', 1),
('andries.pitsi', '$2a$10$2M/hzergmKUcuqhdWVtQhOiqEgWmhskML22LoKHSTnF0GKjWeFmYG', 'Andries Pitsi',        'andries.pitsi@fusiongymnastics.co.za',   'COACH', 1);

-- -------------------------------------------------------
-- Coaches (linked to coach user accounts)
-- -------------------------------------------------------
INSERT INTO coaches (user_id, first_name, last_name, email, phone, specialization, date_of_birth, hire_date, is_active) VALUES
(3, 'Jane',    'Louw',  'jane.louw@fusiongymnastics.co.za',     '+27 82 410 3321', 'Artistic & Floor Gymnastics', '1992-05-14', '2022-01-10', 1),
(4, 'Andries', 'Pitsi', 'andries.pitsi@fusiongymnastics.co.za', '+27 83 519 7842', 'Vault, Rings & Tumbling',     '1990-11-03', '2023-03-01', 1);

-- -------------------------------------------------------
-- Gymnasts
-- -------------------------------------------------------
INSERT INTO gymnasts (first_name, last_name, date_of_birth, gender, email, phone, address, emergency_contact_name, emergency_contact_phone, skill_level, enrollment_date, is_active, notes) VALUES
('Shamain', 'Mohlala', '2011-04-18', 'Female', 'shamain.mohlala@example.com', '+27 72 301 4412', '42 Acacia Avenue, Polokwane',  'Grace Mohlala',   '+27 82 301 9900', 'Intermediate', '2026-02-10', 1, 'Strong floor routine and beam balance.'),
('Khuliso', 'Mamburu', '2009-08-25', 'Male',   'khuliso.mamburu@example.com', '+27 76 882 1190', '19 Protea Street, Polokwane',  'Ndivhuwo Mamburu','+27 84 882 5501', 'Advanced',     '2025-09-01', 1, 'Preparing for regional vault and tumbling qualifiers.'),
('Swaiba',  'Patel',   '2014-01-12', 'Female', 'swaiba.patel@example.com',    '+27 71 645 2098', '88 Marula Crescent, Polokwane','Yusuf Patel',     '+27 82 645 7711', 'Beginner',     '2026-06-15', 1, 'Building foundational flexibility and cartwheel technique.');

-- -------------------------------------------------------
-- Training Groups
-- -------------------------------------------------------
INSERT INTO training_groups (group_name, description, skill_level, max_capacity, is_active) VALUES
('Junior Foundations',          'Introductory floor, balance, and coordination skills for new gymnasts.', 'Beginner',     15, 1),
('Intermediate Artistic Squad', 'Structured beam, uneven bars, and artistic floor choreography.',         'Intermediate', 12, 1),
('Senior Tumbling & Vault',     'High-intensity vault, rings, and competition tumbling preparation.',       'Advanced',     10, 1);

-- -------------------------------------------------------
-- Group Coach & Gymnast Assignments
-- -------------------------------------------------------
INSERT INTO group_coaches (group_id, coach_id, assigned_date) VALUES
(1, 1, '2026-01-15'),
(2, 1, '2026-01-15'),
(3, 2, '2026-01-15');

INSERT INTO group_gymnasts (group_id, gymnast_id, assigned_date) VALUES
(1, 3, '2026-06-15'),
(2, 1, '2026-02-10'),
(3, 2, '2025-09-05'),
(3, 1, '2026-08-01');

-- -------------------------------------------------------
-- Training Sessions (past completed + upcoming scheduled)
-- -------------------------------------------------------
INSERT INTO training_sessions (group_id, coach_id, session_date, start_time, end_time, location, status, notes) VALUES
(1, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY), '15:00:00', '16:30:00', 'Main Hall A',         'Completed', 'Basic rolls, handstands, and warm-up drills.'),
(2, 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), '16:30:00', '18:00:00', 'Beam & Bars Studio',  'Completed', 'Beam dismounts and floor routine transitions.'),
(3, 2, DATE_SUB(CURDATE(), INTERVAL 2 DAY), '17:00:00', '18:45:00', 'Vault & Tumbling Pit','Completed', 'Vault approach speed and tucked somersaults.'),
(1, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '15:00:00', '16:30:00', 'Main Hall A',         'Scheduled', 'Flexibility and cartwheel progression.'),
(2, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '16:30:00', '18:00:00', 'Beam & Bars Studio',  'Scheduled', 'Choreography timing and bar swings.'),
(3, 2, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '17:00:00', '18:45:00', 'Vault & Tumbling Pit','Scheduled', 'Competition vault scoring practice.'),
(3, 2, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '09:00:00', '11:00:00', 'Main Hall A',         'Scheduled', 'Weekend conditioning and strength circuit.');

-- -------------------------------------------------------
-- Attendance (for completed sessions)
-- -------------------------------------------------------
INSERT INTO attendance (session_id, gymnast_id, status, recorded_by, notes) VALUES
(1, 3, 'Present', 3, 'Great energy and focus.'),
(2, 1, 'Present', 3, 'Completed full beam sequence cleanly.'),
(3, 2, 'Present', 4, 'Consistent vault landings.'),
(3, 1, 'Absent',  4, 'Excused - school athletics event.');

-- -------------------------------------------------------
-- Memberships (active, expiring soon, and expired)
-- -------------------------------------------------------
INSERT INTO memberships (gymnast_id, membership_type, start_date, end_date, status, fee, notes) VALUES
(1, 'Quarterly', DATE_SUB(CURDATE(), INTERVAL 75 DAY),  DATE_ADD(CURDATE(), INTERVAL 15 DAY),  'Active',  950.00,  'Term renewal due soon.'),
(2, 'Annual',    DATE_SUB(CURDATE(), INTERVAL 185 DAY), DATE_ADD(CURDATE(), INTERVAL 180 DAY), 'Active',  3200.00, 'Full-year squad membership paid.'),
(3, 'Monthly',   DATE_SUB(CURDATE(), INTERVAL 60 DAY),  DATE_SUB(CURDATE(), INTERVAL 30 DAY),  'Expired', 350.00,  'Initial starter month completed.'),
(3, 'Monthly',   DATE_SUB(CURDATE(), INTERVAL 8 DAY),   DATE_ADD(CURDATE(), INTERVAL 22 DAY),  'Active',  350.00,  'Current monthly plan.');

-- -------------------------------------------------------
-- Centre Settings
-- -------------------------------------------------------
INSERT INTO centre_settings (setting_key, setting_value) VALUES
('centre_name',    'Fusion Gymnastics Centre'),
('centre_address', '124 Olympic Way, Polokwane, 0699'),
('centre_phone',   '+27 15 290 4410'),
('centre_email',   'info@fusiongymnastics.co.za'),
('centre_website', 'https://fusiongymnastics.co.za');

-- -------------------------------------------------------
-- Activity Logs
-- -------------------------------------------------------
INSERT INTO activity_logs (user_id, action, details, ip_address) VALUES
(2, 'UPDATE_SETTINGS',   'Configured Fusion Gymnastics Centre profile.',                                '127.0.0.1'),
(2, 'CREATE_GYMNAST',    'Enrolled gymnasts Shamain Mohlala, Khuliso Mamburu, and Swaiba Patel.',       '127.0.0.1'),
(3, 'RECORD_ATTENDANCE', 'Recorded attendance for Junior Foundations and Intermediate Artistic Squad.', '127.0.0.1'),
(4, 'SCHEDULE_SESSION',  'Scheduled Senior Tumbling & Vault sessions for the week.',                    '127.0.0.1');
