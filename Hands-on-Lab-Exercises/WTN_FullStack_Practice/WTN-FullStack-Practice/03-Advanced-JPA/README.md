# Exercise 03: Advanced JPA

## 1. Objective
Implement pagination, sorting, filtering, entity relationships (`@OneToOne`, `@OneToMany`, `@ManyToMany`), and custom JPQL queries.

## 2. Concepts Used
- `Page<Student>`, `Pageable`, `PageRequest.of(page, size, Sort)`
- `@OneToOne`: Student ↔ Address
- `@OneToMany` / `@ManyToOne`: Department ↔ Students
- `@ManyToMany` with `@JoinTable`: Students ↔ Courses
- `@Query` JPQL joins and aggregations (`GROUP BY`, `AVG`)

## 3. Source Code
- `entity/Address.java`, `entity/Department.java`, `entity/Course.java`, `entity/Student.java`
- `repository/StudentRepository.java` (JPQL queries)
- `config/DataLoader.java` (seeds `wtn_adv_jpa_db`)
- `controller/AdvancedStudentController.java`

## 4. Steps to Execute
```powershell
mvn spring-boot:run
```
Endpoints on port `8093`:
- `/api/adv-students?page=0&size=3&sortBy=marks&direction=desc`
- `/api/adv-students?department=CSE`
- `/api/adv-students/top-scorers?minMarks=85`
- `/api/adv-students/city/Bengaluru`
- `/api/adv-students/course/CS301`
- `/api/adv-students/department-summary`

## 5. Expected Output
Paginated JSON containing `content`, `totalElements`, `totalPages`, nested `address`, `department`, and `courses`.

## 6. Actual Execution / Testing Status
- Maven build succeeded; live endpoint & database verification performed in Stage 9.

## 7. Screenshots
See `../Screenshots/`.

## 8. Simple Explanation for Evaluation
"In JPA, `@OneToOne` links a student to a single address via a foreign key `address_id`. `@OneToMany` lets a department own many students, and `@ManyToMany` uses a join table `student_courses` so students can enroll in multiple courses. JPQL queries target Java entity fields rather than raw table column names."
