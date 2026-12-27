-- GenAI-Generated SQL Queries for studentdb (MySQL 8.0)
USE studentdb;

-- Query 1: Rank students within each department by marks (Window Function)
SELECT department, student_name, marks,
       DENSE_RANK() OVER (PARTITION BY department ORDER BY marks DESC) AS dept_rank
FROM students;

-- Query 2: Students scoring above their own department's average
SELECT s.student_name, s.department, s.marks
FROM students s
WHERE s.marks > (
    SELECT AVG(s2.marks) FROM students s2 WHERE s2.department = s.department
)
ORDER BY s.department, s.marks DESC;

-- Query 3: Grade distribution summary
SELECT
    CASE
        WHEN marks >= 90 THEN 'A+'
        WHEN marks >= 80 THEN 'A'
        WHEN marks >= 70 THEN 'B'
        ELSE 'C'
    END AS grade,
    COUNT(*) AS total_students
FROM students
GROUP BY grade
ORDER BY grade;
