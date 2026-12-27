# Exercise 07: Monolithic Architecture

## 1. Objective
Create a single deployable monolithic application containing Student, Course, Marks, and Department modules backed by a single MySQL schema (`wtn_monolith_db`).

## 2. Concepts Used
- Modular packaging (`department`, `student`, `course`, `marks`) inside one Spring Boot artifact
- Single shared database (`wtn_monolith_db`)
- Monolithic vs Microservices comparison (`../Documentation/Monolith-vs-Microservices.md`)

## 3. Source Code
- `src/main/java/com/wtn/monolith/department/`
- `src/main/java/com/wtn/monolith/student/`
- `src/main/java/com/wtn/monolith/course/`
- `src/main/java/com/wtn/monolith/marks/`
- `src/main/java/com/wtn/monolith/config/MonolithDataLoader.java`

## 4. Steps to Execute
```powershell
mvn spring-boot:run
```
Endpoints on port `8097`: `/api/departments`, `/api/students`, `/api/courses`, `/api/marks`.

## 5. Expected Output
All 4 modules serve data from the single JAR and single MySQL schema.

## 6. Actual Execution / Testing Status
- Maven build succeeded (`BUILD SUCCESS`). See `../Architecture-Diagrams/ARCHITECTURE.md` for diagram.

## 7. Screenshots
See `../Screenshots/`.

## 8. Simple Explanation for Evaluation
"In a monolith, all modules share one process and one database. It is quick to develop and test, but a bug in one module can affect the whole system and you cannot scale individual modules separately."
