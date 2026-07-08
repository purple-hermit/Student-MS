-- ============================================================
--  Student Management System — Database Setup Script (MySQL)
--  Run this once before starting the server.
-- ============================================================

-- 1. Create the database
CREATE DATABASE IF NOT EXISTS student_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_db;

-- 2. Create the students table
CREATE TABLE IF NOT EXISTS students (
    id          INT           NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100)  NOT NULL,
    roll_number VARCHAR(20)   NOT NULL UNIQUE,
    department  VARCHAR(80)   NOT NULL,
    semester    TINYINT       NOT NULL CHECK (semester BETWEEN 1 AND 8),
    marks       DECIMAL(5,2)  NOT NULL CHECK (marks BETWEEN 0 AND 100),
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- 3. Optional: seed sample data for testing
INSERT INTO students (name, roll_number, department, semester, marks) VALUES
  ('Arjun Sharma',   'IT2024001', 'Information Technology', 4, 87.50),
  ('Priya Gupta',    'IT2024002', 'Information Technology', 4, 92.00),
  ('Rahul Verma',    'IT2024003', 'Information Technology', 4, 78.25),
  ('Sneha Kapoor',   'CS2024001', 'Computer Science',       4, 95.75),
  ('Vikram Singh',   'EC2024001', 'Electronics',            4, 81.00);

SELECT 'Database setup complete.' AS message;
