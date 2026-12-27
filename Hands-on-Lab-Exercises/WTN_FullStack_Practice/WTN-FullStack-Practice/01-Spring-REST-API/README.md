# Exercise 01: Spring REST API Fundamentals

## 1. Objective
Build a Student CRUD REST API using Spring Boot implementing `GET /students`, `GET /students/{id}`, `POST /students`, `PUT /students/{id}`, and `DELETE /students/{id}`.

## 2. Concepts Used
- `@RestController`, `@RequestMapping`, `@CrossOrigin`
- `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`
- `@PathVariable`, `@RequestBody`, `ResponseEntity`
- Layered architecture: Controller → Service → Repository → Model

## 3. Source Code
- `src/main/java/com/wtn/rest/StudentRestApiApplication.java`
- `src/main/java/com/wtn/rest/model/Student.java`
- `src/main/java/com/wtn/rest/repository/StudentRepository.java` (in-memory store with seed data)
- `src/main/java/com/wtn/rest/service/StudentService.java`
- `src/main/java/com/wtn/rest/controller/StudentController.java`
- `src/test/java/com/wtn/rest/StudentControllerTest.java`

## 4. Steps to Execute
```powershell
cd 01-Spring-REST-API
mvn test
mvn spring-boot:run
```
API runs on `http://localhost:8091/students`.

## 5. Expected Output
- `GET /students` returns HTTP 200 with JSON list of seeded students.
- `POST /students` returns HTTP 201 with newly generated `studentId`.
- `GET /students/999` returns HTTP 404 with error message.

## 6. Actual Execution / Testing Status
- Build & MockMvc unit tests: **Passed (BUILD SUCCESS)**.
- Live REST check logged in `Screenshots/verification_logs/01_rest_api.txt`.

## 7. Screenshots
See `../Screenshots/` (`01_rest_api_output.png` where captured, plus verbatim logs).

## 8. Simple Explanation for Evaluation
"I separated the REST API into Model (`Student`), Repository (in-memory map for Exercise 1), Service (business logic), and Controller (HTTP routes). Using `ResponseEntity` lets me return proper HTTP status codes like 201 Created and 404 Not Found."
