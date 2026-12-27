# Exercise 13: GenAI for Backend Development

> **Important Transparency Note**: This exercise demonstrates *practical GenAI-assisted backend software engineering workflows* (prompts, curated AI-assisted outputs, code reviews, debugging fixes, SQL queries, and a runnable mini-project example). **No external paid LLM API (OpenAI/Gemini/Claude) is called at runtime** in this module.

## 1. Objective
Demonstrate how Generative AI accelerates everyday Java / Spring Boot backend engineering across 6 practical tasks:
1. Generating REST API test cases
2. Explaining Spring Boot exceptions
3. Debugging a buggy service class
4. Generating SQL queries
5. Reviewing Java code for quality and bugs
6. Creating a small Spring Boot backend mini-project (`TaskTrackerMiniApp.java`)

## 2. Concepts Used
- Prompt Engineering (Role + Context + Constraints + Output Format)
- JUnit 5 + MockMvc test generation
- Spring Boot root-cause exception analysis
- Static code review & defensive Java programming
- SQL aggregation & window query authoring

## 3. Practical Examples

### Task 1: Generating REST API Test Cases
**Prompt Used:**
> "Act as a senior Spring Boot QA engineer. Generate JUnit 5 MockMvc tests for `GET /students`, `GET /students/{id}` (200 and 404), and `POST /students` (201 valid and 400 invalid marks > 100) using `@WebMvcTest` and `@MockitoBean`."

**Generated Output (Verified pattern in Exercise 05):**
- See [StudentControllerIntegrationTest.java](../05-JUnit-Mockito-Testing/src/test/java/com/wtn/testing/StudentControllerIntegrationTest.java) and [GeneratedStudentApiTest.md](./examples/01-test-cases.md).

### Task 2: Explaining Spring Boot Exceptions
**Prompt Used:**
> "Explain `org.springframework.dao.DataIntegrityViolationException: Duplicate entry 'aarav@wtn.edu' for key 'students.UK...'` in a Spring Boot 3 JPA app, why it happens, and how to handle it cleanly with HTTP 409 Conflict."

**Output Summary:** Unique constraint violated at the MySQL layer. Prevent with `existsByEmail()` check and throw `DuplicateStudentException`, mapped to `409 Conflict` in `@ControllerAdvice`.

### Task 3: Debugging a Service Class
See runnable comparison in [BuggyVsFixedStudentService.java](./examples/BuggyVsFixedStudentService.java) (fixes `NullPointerException`, wrong grade boundary condition, and missing `@Transactional`).

### Task 4: Generating SQL Queries
See [generated_queries.sql](./examples/generated_queries.sql) — top 3 scorers per department using `ROW_NUMBER()`, students above department average using subquery, and pass/fail summary.

### Task 5: Reviewing Java Code
See [code_review_notes.md](./examples/code_review_notes.md) — identifies constructor injection vs field injection, missing input validation, mutable DTO exposure, and exception swallowing.

### Task 6: Small Backend Mini-Project
See runnable single-file Spring Boot REST mini-project [TaskNoteController.java](./examples/TaskNoteController.java) (CRUD Study Task Tracker).

## 4. Steps to Execute SQL Example
```powershell
Get-Content ".\examples\generated_queries.sql" | mysql -u root -proot
```

## 5. Actual Execution Status
- SQL queries tested directly against live `studentdb` on MySQL 8.0.
- No external GenAI API integration claimed (documentation + offline workflow examples only).

## 6. Simple Student Evaluation Explanation
"Generative AI is a coding assistant, not a replacement for verification. I give structured prompts with context, review the generated code for correctness and security, and always run unit tests and database checks before accepting AI output."
