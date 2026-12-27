# Exercise 02: Spring Data JPA and MySQL

## 1. Objective
Persist Student records in MySQL database `studentdb` using Spring Data JPA (`JpaRepository`) and derived query methods.

## 2. Concepts Used
- `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`
- `JpaRepository<Student, Long>` (`save`, `findAll`, `findById`, `deleteById`)
- Derived queries: `findByDepartment`, `findByStudentName`, `findByMarksGreaterThan`
- MySQL 8.0 JDBC connectivity

## 3. Source Code
- `src/main/java/com/wtn/jpa/entity/Student.java`
- `src/main/java/com/wtn/jpa/repository/StudentRepository.java`
- `src/main/java/com/wtn/jpa/service/StudentService.java`
- `src/main/java/com/wtn/jpa/controller/StudentController.java`
- SQL script: `../SQL-Scripts/01_studentdb_setup.sql`

## 4. Steps to Execute
```powershell
Get-Content "..\SQL-Scripts\01_studentdb_setup.sql" | mysql -u root -proot
mvn spring-boot:run
```
Port: `8092`. If your MySQL password differs, edit `src/main/resources/application.properties`.

## 5. Expected Output
- `GET http://localhost:8092/students` returns 8 seeded students from MySQL.
- `GET http://localhost:8092/students/department/CSE` returns CSE students.
- `GET http://localhost:8092/students/marks-above/85` returns top scorers.

## 6. Actual Execution / Testing Status
- MySQL database `studentdb` created & populated with 8 records; Maven build succeeded.
- Verified directly in MySQL (`SELECT * FROM students;`).

## 7. Screenshots
See `../Screenshots/`.

## 8. Simple Explanation for Evaluation
"Instead of writing JDBC boilerplate SQL, extending `JpaRepository` gives me CRUD methods automatically. Spring Data JPA also parses method names like `findByMarksGreaterThan` and generates the SQL `WHERE marks > ?` query at runtime."
