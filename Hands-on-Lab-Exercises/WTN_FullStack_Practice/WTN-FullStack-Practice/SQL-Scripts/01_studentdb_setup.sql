-- =====================================================================
-- Exercise 02: Spring Data JPA & MySQL - studentdb schema and seed data
-- =====================================================================
USE studentdb;

CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT NOT NULL AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    marks DOUBLE NOT NULL,
    PRIMARY KEY (student_id)
);

DELETE FROM students;
ALTER TABLE students AUTO_INCREMENT = 1;

INSERT INTO students (student_name, department, email, marks) VALUES
('Aarav Sharma', 'CSE', 'aarav.sharma@wtn.edu', 88.5),
('Priya Nair', 'ECE', 'priya.nair@wtn.edu', 92.0),
('Rohan Verma', 'CSE', 'rohan.verma@wtn.edu', 76.0),
('Sneha Reddy', 'IT', 'sneha.reddy@wtn.edu', 84.5),
('Karthik Iyer', 'MECH', 'karthik.iyer@wtn.edu', 69.0),
('Ananya Gupta', 'CSE', 'ananya.gupta@wtn.edu', 95.0),
('Vikram Patel', 'ECE', 'vikram.patel@wtn.edu', 71.5),
('Meera Krishnan', 'IT', 'meera.krishnan@wtn.edu', 89.0);

SELECT * FROM students;
SELECT department, COUNT(*) AS student_count, ROUND(AVG(marks), 2) AS avg_marks
FROM students
GROUP BY department
ORDER BY avg_marks DESC;
