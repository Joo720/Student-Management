-- 1. Create the database (run this connected to default 'postgres' database)
-- CREATE DATABASE student_db;

-- 2. Connect to 'student_db' and run the statements below:

CREATE TABLE IF NOT EXISTS students (
    id            SERIAL PRIMARY KEY,
    roll_number   VARCHAR(20)  NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    department    VARCHAR(60)  NOT NULL,
    year_of_study INT          NOT NULL CHECK (year_of_study BETWEEN 1 AND 4),
    gpa           NUMERIC(4,2) NOT NULL CHECK (gpa >= 0.00 AND gpa <= 10.00),
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Optional index to speed up search by name or department
CREATE INDEX IF NOT EXISTS idx_students_full_name ON students (full_name);

-- Sample seed data for learning and testing
INSERT INTO students (roll_number, full_name, email, department, year_of_study, gpa)
VALUES
    ('CS202601', 'Aarav Sharma',   'aarav.sharma@example.edu',   'Computer Science', 3, 8.75),
    ('IT202602', 'Priya Nair',     'priya.nair@example.edu',     'Information Tech', 2, 9.10),
    ('EC202603', 'Karthik Rajan',  'karthik.rajan@example.edu',  'Electronics',      4, 8.20),
    ('ME202604', 'Sneha Kulkarni', 'sneha.kulkarni@example.edu', 'Mechanical',       1, 7.95)
ON CONFLICT (roll_number) DO NOTHING;
