# Exercise 04: Exception Handling and Validation

## 1. Objective
Implement global exception handling using `@ControllerAdvice` and input validation using Jakarta Bean Validation annotations.

## 2. Concepts Used
- Custom exceptions: `StudentNotFoundException`, `DuplicateStudentException`, `InvalidMarksException`
- `@ControllerAdvice` & `@ExceptionHandler`
- `@Valid`, `@NotBlank`, `@Email`, `@DecimalMin("0.0")`, `@DecimalMax("100.0")`

## 3. Source Code
- `exception/GlobalExceptionHandler.java`
- `exception/StudentNotFoundException.java`, `DuplicateStudentException.java`, `InvalidMarksException.java`
- `entity/Student.java`, `service/StudentService.java`, `controller/StudentController.java`

## 4. Steps to Execute
```powershell
mvn spring-boot:run
```
Port: `8094`. Test:
- `GET http://localhost:8094/students/999` → HTTP 404 `STUDENT_NOT_FOUND`
- `POST http://localhost:8094/students` with invalid email/blank name/marks 150 → HTTP 400 `VALIDATION_FAILED`
- `PATCH http://localhost:8094/students/1/marks?marks=120` → HTTP 400 `INVALID_MARKS`

## 5. Expected Output
Consistent JSON error bodies with `timestamp`, `status`, `error`, and `message`/`details`.

## 6. Actual Execution / Testing Status
- Maven build succeeded; live validation error responses verified in Stage 9.

## 7. Screenshots
See `../Screenshots/`.

## 8. Simple Explanation for Evaluation
"`@ControllerAdvice` centralizes error handling across all controllers. Instead of crashing with a stack trace, Spring intercepts custom exceptions and validation failures and returns clean JSON with the right HTTP status code (400, 404, 409)."
