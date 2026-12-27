-- =====================================================================
-- Exercise 19: Full Stack Capstone Database Setup
-- =====================================================================

USE wtn_capstone_auth_db;
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

USE wtn_capstone_student_db;
CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT NOT NULL AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    marks DOUBLE NOT NULL DEFAULT 0,
    enrollment_date DATE DEFAULT (CURRENT_DATE),
    PRIMARY KEY (student_id)
);

USE wtn_capstone_course_db;
CREATE TABLE IF NOT EXISTS courses (
    course_id BIGINT NOT NULL AUTO_INCREMENT,
    course_code VARCHAR(30) NOT NULL UNIQUE,
    course_name VARCHAR(120) NOT NULL,
    credits INT NOT NULL,
    department VARCHAR(80) NOT NULL,
    instructor VARCHAR(100) NOT NULL,
    PRIMARY KEY (course_id)
);

USE wtn_capstone_marks_db;
CREATE TABLE IF NOT EXISTS marks (
    mark_id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    score DOUBLE NOT NULL,
    grade VARCHAR(5) NOT NULL,
    semester VARCHAR(30) NOT NULL,
    PRIMARY KEY (mark_id)
);
