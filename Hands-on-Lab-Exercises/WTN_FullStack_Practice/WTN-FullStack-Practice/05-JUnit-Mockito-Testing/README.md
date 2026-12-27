# Exercise 05: Unit and Integration Testing (JUnit 5 & Mockito)

## 1. Objective
Write isolated service-layer unit tests using Mockito and full controller integration tests using MockMvc.

## 2. Concepts Used
- `@ExtendWith(MockitoExtension.class)`
- `@Mock`, `@InjectMocks`
- `when()`, `thenReturn()`, `verify()`, `never()`
- `@SpringBootTest`, `@AutoConfigureMockMvc`, `MockMvc`
- H2 in-memory database for isolated integration testing

## 3. Source Code
- `src/test/java/com/wtn/testing/StudentServiceMockitoTest.java` (6 unit tests)
- `src/test/java/com/wtn/testing/StudentControllerIntegrationTest.java` (end-to-end MockMvc CRUD flow)

## 4. Steps to Execute
```powershell
mvn test
```

## 5. Expected Output
7 tests run, 0 failures, 0 errors — `BUILD SUCCESS`.

## 6. Actual Execution / Testing Status
- **Completed and verified**: All JUnit 5 + Mockito + MockMvc tests executed and passed during Maven build.

## 7. Screenshots
See `../Screenshots/` and `target/surefire-reports/`.

## 8. Simple Explanation for Evaluation
"In unit tests I mock `StudentRepository` with `@Mock` and inject it into `StudentService` with `@InjectMocks` so I test business logic without hitting a database. `when().thenReturn()` defines fake return values and `verify()` confirms repository methods were called properly. In integration tests I use `MockMvc` to simulate real HTTP requests."
