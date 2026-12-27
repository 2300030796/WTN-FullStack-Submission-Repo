# Exercise 08: Convert Monolith into Microservices

## 1. Objective
Split the monolithic Student Management application into 3 independent Spring Boot microservices with separate MySQL databases.

## 2. Concepts Used
- Database-per-service pattern
- Independent deployment & ports:
  - `student-service` → Port **8081** → `wtn_student_db`
  - `course-service` → Port **8082** → `wtn_course_db`
  - `marks-service` → Port **8083** → `wtn_marks_db`

## 3. Source Code
- `student-service/`
- `course-service/`
- `marks-service/`
- Seed SQL: `../SQL-Scripts/02_microservices_dbs_setup.sql`

## 4. Steps to Execute
Open 3 terminals and run `mvn spring-boot:run` inside each service folder.

## 5. Expected Output
Each service runs independently on its own port and connects only to its own database.

## 6. Actual Execution / Testing Status
- All 3 Maven JARs built successfully (`EXIT 0`); databases seeded in MySQL 8.0.

## 7. Screenshots
See `../Screenshots/`.

## 8. Simple Explanation for Evaluation
"Breaking the monolith into Student, Course, and Marks microservices lets each service own its database, fail independently, and scale separately based on traffic."
