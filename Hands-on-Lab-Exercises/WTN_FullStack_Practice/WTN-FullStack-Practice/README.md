# Wipro TalentNext – Complete Full Stack Hands-on Lab Submission

Complete, runnable, practical-ready submission covering **Spring Boot, Spring Data JPA & MySQL, Advanced JPA, Validation & Exceptions, JUnit/Mockito, Swagger/OpenAPI, Monolith & Microservices, Netflix Eureka, OpenFeign, Spring Cloud Gateway, Resilience4J, Apache Kafka, GenAI Backend Workflows, React.js (Vite), Node.js, TypeScript, Angular 18 + Angular Material, Backend Mini-Project, and Full Stack Capstone (JWT + RBAC)**.

## Technologies Used
- **Backend**: Java 21, Spring Boot 3.4.5, Spring Cloud 2024.0.1, Maven 3.9, Spring Data JPA, Hibernate, MySQL 8.0, JUnit 5, Mockito, MockMvc, Springdoc OpenAPI 2.8.6, Netflix Eureka, OpenFeign, LoadBalancer, Spring Cloud Gateway, Resilience4J 2.2, Apache Kafka 3.9, Spring Security, JJWT 0.11.5
- **Frontend & JS**: React 18 + Vite 6, React Router 6, Angular 18 + Angular Material, TypeScript 5, Node.js 24

## Prerequisites
- Java 21 (`java -version`)
- Apache Maven 3.9+ (`mvn -version`)
- MySQL Server 8.0 running locally (`root` / `root` — adjust `application.properties`/`application.yml` if yours differs)
- Node.js 18+ & npm
- Docker Desktop (for Apache Kafka 3.9.0 container in Exercise 12, 18, and 19)

## Quick Database Setup
```powershell
Get-Content ".\SQL-Scripts\00_create_all_databases.sql" | mysql -u root -proot
Get-Content ".\SQL-Scripts\01_studentdb_setup.sql" | mysql -u root -proot
Get-Content ".\SQL-Scripts\02_microservices_dbs_setup.sql" | mysql -u root -proot
Get-Content ".\SQL-Scripts\03_capstone_dbs_setup.sql" | mysql -u root -proot
```

## Folder Structure
```text
WTN-FullStack-Practice/
├── 01-Spring-REST-API/                  (Port 8091 - In-memory Student CRUD)
├── 02-Spring-Data-JPA-MySQL/            (Port 8092 - MySQL studentdb + derived queries)
├── 03-Advanced-JPA/                     (Port 8093 - Pagination, Sorting, Relations, JPQL)
├── 04-Exception-Handling-Validation/    (Port 8094 - @ControllerAdvice, @Valid, custom exceptions)
├── 05-JUnit-Mockito-Testing/            (Port 8095 - Mockito unit + MockMvc integration tests)
├── 06-Swagger-OpenAPI/                  (Port 8096 - Swagger UI + Live React/Angular API)
├── 07-Monolithic-Architecture/          (Port 8097 - Student/Course/Marks/Department monolith)
├── 08-Microservices/                    (Ports 8081/8082/8083 - DB-per-service split)
├── 09-Eureka-Feign-Service-Discovery/   (Eureka 8761 + OpenFeign + LoadBalancer)
├── 10-Spring-Cloud-Gateway/             (Port 8080 - Discovery-based API Gateway)
├── 11-Resilience4J/                     (Port 8084 - Circuit Breaker + Fallback)
├── 12-Kafka/                            (Kafka 9092 + Producer 8085 + Consumer 8086)
├── 13-GenAI-Backend/                    (Prompts, debugging, SQL, code review examples)
├── 14-React-HandsOn/                    (Port 5173 - All React topics + live API CRUD)
├── 15-NodeJS-HandsOn/                   (Port 3001 - HTTP server, modules, buffers, streams, fs)
├── 16-TypeScript-HandsOn/               (Variables, loops, OOP, inheritance, interfaces)
├── 17-Angular-HandsOn/                  (Port 4200 - Angular 18 + Material dashboard & CRUD)
├── 18-Backend-Mini-Project/             (Full microservices orchestrator scripts)
├── 19-FullStack-Capstone/               (Eureka 9761, Gateway 9080, JWT/RBAC, React UI 5174)
├── SQL-Scripts/                         (Master MySQL setup & seed scripts)
├── Postman-Collections/                 (Importable Postman v2.1 collection)
├── Architecture-Diagrams/               (Mermaid diagrams for monolith, cloud, capstone)
├── Documentation/                       (Monolith vs Microservices, GitHub push guide)
├── Screenshots/                         (Genuine browser screenshots & verbatim test logs)
├── README.md
└── COMPLETION-REPORT.md
```

## Quick Run Guide
- **Any Spring Boot Exercise (01–12)**: `cd <folder>` then `mvn spring-boot:run`
- **Unit & Integration Tests (01, 05, 19-auth)**: `mvn test`
- **React Hands-On**: Start `06-Swagger-OpenAPI` (:8096), then `cd 14-React-HandsOn && npm install && npm run dev` (`http://localhost:5173`)
- **Node.js Hands-On**: `cd 15-NodeJS-HandsOn && npm run demo` (or `npm start` for `:3001`)
- **TypeScript Hands-On**: `cd 16-TypeScript-HandsOn && npm install && npm start`
- **Angular Hands-On**: Start `06-Swagger-OpenAPI` (:8096), then `cd 17-Angular-HandsOn && npm install --legacy-peer-deps && npm start` (`http://localhost:4200`)
- **Apache Kafka**: `cd 12-Kafka && docker compose up -d`
- **Backend Mini-Project**: `cd 18-Backend-Mini-Project && .\start-mini-project.ps1`
- **Full Stack Capstone**: `cd 19-FullStack-Capstone && .\start-capstone.ps1`, then `cd frontend && npm install && npm run dev` (`http://localhost:5174`)
  - Demo logins: `admin/admin123` (`ADMIN`), `faculty/faculty123` (`FACULTY`), `student/student123` (`STUDENT`)

## Postman Testing
Import `Postman-Collections/WTN-FullStack-Lab.postman_collection.json` into Postman. For Capstone endpoints, run **Login Admin** first to auto-populate the `{{jwtToken}}` variable.

## GitHub & Final ZIP
See `Documentation/GitHub-Push-Guide.md`. Final archive: `WTN_FullStack_Practice.zip`.
