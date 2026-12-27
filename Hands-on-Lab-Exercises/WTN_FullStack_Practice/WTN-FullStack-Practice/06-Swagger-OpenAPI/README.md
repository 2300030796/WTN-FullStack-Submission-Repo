# Exercise 06: Swagger / OpenAPI Documentation

## 1. Objective
Integrate Springdoc OpenAPI to generate interactive Swagger UI documentation for all Student CRUD endpoints.

## 2. Concepts Used
- `springdoc-openapi-starter-webmvc-ui:2.8.6`
- `@OpenAPIDefinition`, `@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`, `@Schema`

## 3. Source Code
- `src/main/java/com/wtn/swagger/SwaggerOpenApiApplication.java`
- `src/main/java/com/wtn/swagger/controller/StudentController.java`
- `src/main/java/com/wtn/swagger/entity/Student.java`

## 4. Steps to Execute
```powershell
mvn spring-boot:run
```
- Swagger UI URL: **http://localhost:8096/swagger-ui.html**
- OpenAPI JSON URL: **http://localhost:8096/api-docs**

*(Note: This service also acts as the live Student CRUD backend for `14-React-HandsOn` and `17-Angular-HandsOn` with `@CrossOrigin(origins = "*")`.)*

## 5. Expected Output
Interactive browser UI displaying all Student CRUD operations, request schemas, and response codes (200, 201, 400, 404).

## 6. Actual Execution / Testing Status
- **Completed and verified**: Built, started on port 8096, Swagger UI & OpenAPI JSON verified live, and genuine screenshot captured.

## 7. Screenshots
See `../Screenshots/swagger_ui.png`.

## 8. Simple Explanation for Evaluation
"Springdoc inspects my Spring MVC annotations and OpenAPI metadata (`@Operation`, `@Schema`) to automatically publish an interactive API portal where reviewers can inspect and test every endpoint directly in the browser."
