CREATE DATABASE IF NOT EXISTS rclaim;
USE rclaim;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(30),
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    category VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    found_location VARCHAR(255),
    current_location VARCHAR(255),
    finder_id INT
);

CREATE TABLE IF NOT EXISTS lost_reports (
    report_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT,
    finder_id INT,
    date_reported DATE,
    report_description TEXT
);

CREATE TABLE IF NOT EXISTS claims (
    claim_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT,
    student_id INT,
    finder_id INT,
    claim_status VARCHAR(30) NOT NULL,
    claim_date DATETIME,
    verification_remarks TEXT,
    proof_id INT,
    proof_item_id INT,
    proof_student_id INT,
    item_colour VARCHAR(100),
    brand VARCHAR(100),
    identifying_description TEXT,
    additional_details TEXT,
    submission_date DATETIME
);

CREATE TABLE IF NOT EXISTS handovers (
    handover_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT,
    claim_id INT,
    finder_id INT,
    owner_id INT,
    handover_date DATETIME,
    handover_location VARCHAR(255),
    remarks TEXT,
    confirmed BOOLEAN
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    recipient_id INT NOT NULL,
    message TEXT NOT NULL,
    created_at DATETIME NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE
);
