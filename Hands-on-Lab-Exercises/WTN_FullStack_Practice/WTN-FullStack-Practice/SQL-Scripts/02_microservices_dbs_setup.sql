-- =====================================================================
-- Exercise 08-12 & 18: Microservices independent databases seed data
-- =====================================================================

-- Student Service DB
USE wtn_student_db;
CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT NOT NULL AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    marks DOUBLE NOT NULL,
    PRIMARY KEY (student_id)
);

INSERT IGNORE INTO students (student_id, student_name, department, email, marks) VALUES
(1, 'Aarav Sharma', 'CSE', 'aarav.sharma@wtn.edu', 88.5),
(2, 'Priya Nair', 'ECE', 'priya.nair@wtn.edu', 92.0),
(3, 'Rohan Verma', 'CSE', 'rohan.verma@wtn.edu', 76.0),
(4, 'Sneha Reddy', 'IT', 'sneha.reddy@wtn.edu', 84.5);

-- Course Service DB
USE wtn_course_db;
CREATE TABLE IF NOT EXISTS courses (
    course_id BIGINT NOT NULL AUTO_INCREMENT,
    course_code VARCHAR(30) NOT NULL UNIQUE,
    course_name VARCHAR(120) NOT NULL,
    credits INT NOT NULL,
    instructor VARCHAR(100) NOT NULL,
    PRIMARY KEY (course_id)
);

INSERT IGNORE INTO courses (course_id, course_code, course_name, credits, instructor) VALUES
(1, 'CS301', 'Spring Boot Microservices', 4, 'Dr. Rajesh Kumar'),
(2, 'CS302', 'React & Modern Frontend', 3, 'Prof. Divya Menon'),
(3, 'CS303', 'Data Structures & JPA', 4, 'Dr. Suresh Babu'),
(4, 'CS304', 'Cloud & Apache Kafka', 3, 'Prof. Kavitha Rao');

-- Marks Service DB
USE wtn_marks_db;
CREATE TABLE IF NOT EXISTS marks (
    mark_id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    score DOUBLE NOT NULL,
    grade VARCHAR(5) NOT NULL,
    exam_type VARCHAR(40) NOT NULL,
    PRIMARY KEY (mark_id)
);

INSERT IGNORE INTO marks (mark_id, student_id, course_id, score, grade, exam_type) VALUES
(1, 1, 1, 91.0, 'A+', 'FINAL'),
(2, 1, 2, 86.0, 'A', 'FINAL'),
(3, 2, 1, 94.0, 'A+', 'FINAL'),
(4, 3, 3, 76.0, 'B+', 'MIDTERM');
