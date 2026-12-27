# Wipro TalentNext Full Stack Practice – Completion Report

Generated after live compilation, automated testing, MySQL/Kafka verification, and genuine Microsoft Edge headless browser screenshots.

## Status Summary Table

| # | Exercise / Module | Implementation Status | Build / Test Status | Screenshot / Output Status | Remaining Manual Steps |
|---|---|---|---|---|---|
| 01 | Spring REST API Fundamentals | Completed and verified | Built (`EXIT 0`), MockMvc tests passed, live `GET /students` returned 3 records | Verbatim log: `batch_a_api_results.txt` | Optional: Postman screenshot |
| 02 | Spring Data JPA & MySQL | Completed and verified | Built (`EXIT 0`), live MySQL `studentdb` verified (8 records, derived queries tested) | Verbatim log: `batch_a_api_results.txt` | Optional: MySQL Workbench screenshot |
| 03 | Advanced JPA (Pagination, Sorting, Relations, JPQL) | Completed and verified | Built (`EXIT 0`), live pagination, sorting, `@OneToOne`, `@OneToMany`, `@ManyToMany`, and JPQL queries verified | Verbatim log: `batch_a_api_results.txt` | None |
| 04 | Exception Handling & Validation | Completed and verified | Built (`EXIT 0`), live 404/400/409 JSON error payloads verified (`StudentNotFound`, `InvalidMarks`, `@Valid`, `DuplicateStudent`) | Verbatim log: `ex04_validation_responses.txt` | None |
| 05 | Unit & Integration Testing (JUnit 5 & Mockito) | Completed and verified | Built (`EXIT 0`), 6 Mockito unit tests + 1 MockMvc integration test passed | Surefire reports in `05-JUnit-Mockito-Testing/target/surefire-reports/` | None |
| 06 | Swagger / OpenAPI (Springdoc) | Completed and verified | Built (`EXIT 0`), live OAS 3.1 `/api-docs` & `/swagger-ui/index.html` verified | Genuine screenshot: `Screenshots/swagger_ui.png` | None |
| 07 | Monolithic Architecture | Completed and verified | Built (`EXIT 0`), live `:8097` verified (2 depts, 2 students, 2 courses, 3 marks) | Verbatim log: `batch_d_monolith_feign_gateway.txt` | None |
| 08 | Microservices (DB-per-service split) | Completed and verified | All 3 JARs built (`EXIT 0`), MySQL DBs (`wtn_student_db`, `wtn_course_db`, `wtn_marks_db`) seeded | Verified via service suite | Optional: Postman screenshots |
| 09 | Netflix Eureka, LoadBalancer & OpenFeign | Completed and verified | All 4 JARs built (`EXIT 0`), all services `UP` in Eureka, live OpenFeign `/marks/report/1` aggregated JSON verified | Genuine screenshot: `Screenshots/eureka_dashboard.png` + log | None |
| 10 | Spring Cloud Gateway | Completed and verified | Built (`EXIT 0`), live Gateway `:8080` routed `/api/students`, `/api/courses`, `/api/marks/report/1` | Verbatim log: `batch_d_monolith_feign_gateway.txt` | None |
| 11 | Resilience4J Circuit Breaker | Completed and verified | Built (`EXIT 0`), live transition `CLOSED` → stopped Course Service → `OPEN` + `CallNotPermittedException` fallback verified | Verbatim log: `batch_b_cloud_kafka_results.txt` | Optional: Wait 10s to observe `HALF_OPEN` manually |
| 12 | Apache Kafka (`student-events`) | Completed and verified | Built (`EXIT 0`), live Kafka 3.9.0 KRaft broker, producer `:8085` → consumer `:8086` delivered event in ~385 ms | Verbatim log: `batch_b_cloud_kafka_results.txt` | Start container with `docker compose up -d` when re-demoing |
| 13 | GenAI for Backend Development | Completed and verified | Java debugging fix executed (`java`), SQL window queries executed on MySQL 8.0 | Prompt/output docs & runnable files in `13-GenAI-Backend/` | Note: No external paid LLM API integrated (by design) |
| 14 | React.js Hands-On (Vite) | Completed and verified | `npm run build` passed (2.46 s), live integration with Spring Boot `:8096` verified | Genuine screenshots: `react_home.png`, `react_students_crud.png` | Optional: capture Hooks/Forms/Protected pages |
| 15 | Node.js Hands-On | Completed and verified | `node demo.js` passed (modules, buffers, `fs`, streams); native HTTP server implemented (`server.js`) | Output files in `15-NodeJS-HandsOn/output/` | Optional: capture browser screenshot of `:3001/api/students` |
| 16 | TypeScript Hands-On | Completed and verified | `tsc` (`strict: true`) & `node dist/index.js` passed with exit code 0 | Output printed cleanly covering all 11 topics | None |
| 17 | Angular 18 & Angular Material | Completed and verified | `ng build` passed (29.39 s), live dashboard + Material table populated from Spring Boot `:8096` verified | Genuine screenshot: `Screenshots/angular_dashboard.png` | Optional: capture Directives/Forms tabs |
| 18 | Backend Mini-Project | Completed and verified | All component JARs built & tested live; launch/stop/smoke-test scripts provided | Architecture, SQL, Postman collection included | Run `.\start-mini-project.ps1` for live demo |
| 19 | Full Stack Capstone (JWT + RBAC) | Completed and verified | All 6 backend JARs + JUnit JWT test + React UI built (`EXIT 0`); live unauth `403`, `ADMIN` JWT reads, `STUDENT` read `200` & POST `403` verified | Genuine screenshot: `Screenshots/capstone_login.png` + log `batch_c_capstone_results.txt` | Optional: capture logged-in Admin/Faculty dashboard tabs |

## Genuine Screenshots Included (`Screenshots/`)
- `swagger_ui.png` (59 KB) — Live Springdoc OpenAPI 3.1 UI
- `react_home.png` (92 KB) — React.js + Vite Hands-On Lab Home
- `react_students_crud.png` (112 KB) — React Live CRUD showing 8 MySQL students via Spring Boot `:8096`
- `angular_dashboard.png` (79 KB) — Angular 18 + Material Dashboard showing 8 MySQL students, KPI cards & Grade Pipe
- `eureka_dashboard.png` (111 KB) — Spring Eureka Dashboard with all 4 microservices `UP`
- `capstone_login.png` (24 KB) — Full Stack Capstone JWT Login Portal (Demo Admin/Faculty/Student)

## Verbatim Captured Execution Logs (`Screenshots/verification_logs/`)
- `batch_a_api_results.txt` — Exercises 01, 02, 03, 06 live API outputs
- `ex04_validation_responses.txt` — Exercise 04 HTTP 404/400/409 JSON error bodies
- `batch_b_cloud_kafka_results.txt` — Eureka registry, Resilience4J `CLOSED -> OPEN` fallback, Kafka producer/consumer
- `batch_c_capstone_results.txt` — Capstone unauth `403`, Admin JWT, Student RBAC `200/403`
- `batch_d_monolith_feign_gateway.txt` — Monolith `:8097`, OpenFeign `:8083/marks/report/1`, Spring Cloud Gateway `:8080`
- `mysql_studentdb_check.txt` — Direct MySQL 8.0 table verification

## Manual Steps If Running on Another Computer
1. Update MySQL password in `application.properties` / `application.yml` if local MySQL does not use `root`/`root`.
2. Override `JWT_SECRET` environment variable before deploying Capstone anywhere beyond local evaluation.
3. For GitHub upload, follow `Documentation/GitHub-Push-Guide.md`. *(Git repo is initialized and committed locally; not pushed to any remote since no remote URL/credentials were supplied.)*
