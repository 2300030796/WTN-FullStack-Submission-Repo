# GenAI Code Review Notes (Task 5)

**Prompt:** *"Review this Spring Boot controller for maintainability, security, and REST best practices."*

| Issue Found | Risk | Recommended Fix |
|---|---|---|
| Field injection (`@Autowired` on field) | Hard to unit test without reflection | Use constructor injection |
| Returning JPA Entity directly | May leak internal fields / lazy load errors | Use request/response DTOs |
| Missing `@Valid` annotation | Invalid data reaches DB layer | Add Jakarta Bean Validation |
| Catching `Exception` and returning `null` | Hides failures & sends HTTP 200 | Use `@ControllerAdvice` with proper 4xx/5xx codes |
| String concatenation in JPQL/SQL | SQL injection vulnerability | Use named parameters (`:param`) |
