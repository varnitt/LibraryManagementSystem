-- Library Management System Database Schema Script
-- Suitable for MySQL 5.7+ and MySQL 8.x

-- Create database if it does not exist
CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- Table for Admin Credentials
CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(50) NOT NULL
);

-- Insert default administrator account
INSERT IGNORE INTO users (username, password) VALUES ('admin', 'admin123');

-- Table for Books
CREATE TABLE IF NOT EXISTS books (
    book_id VARCHAR(20) PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    quantity INT NOT NULL CHECK (quantity >= 0)
);

-- Table for Students
CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(20) PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL
);

-- Table for Issued Books
CREATE TABLE IF NOT EXISTS issued_books (
    issue_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    book_id VARCHAR(20) NOT NULL,
    issue_date DATE NOT NULL,
    return_date DATE DEFAULT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE
);

-- Seed Data (Optional - useful for instant demonstration)
-- Insert standard initial books
INSERT IGNORE INTO books (book_id, title, author, category, quantity) VALUES
('B001', 'Introduction to Algorithms', 'Thomas H. Cormen', 'Computer Science', 5),
('B002', 'Clean Code', 'Robert C. Martin', 'Computer Science', 3),
('B003', 'The Hobbit', 'J.R.R. Tolkien', 'Fiction', 4),
('B004', 'A Brief History of Time', 'Stephen Hawking', 'Science', 2),
('B005', 'Design Patterns', 'Erich Gamma', 'Computer Science', 6);

-- Insert standard initial students
INSERT IGNORE INTO students (student_id, student_name, phone) VALUES
('S001', 'Alice Smith', '9876543210'),
('S002', 'Bob Johnson', '8765432109'),
('S003', 'Charlie Brown', '7654321098');
