# Exercise 18: Backend Mini-Project – Student Management System

## 1. Objective
Assemble the complete event-driven Student Management microservices backend combining Student Service, Course Service, Marks Service (OpenFeign), Eureka Server, Spring Cloud Gateway, Resilience4J Circuit Breaker, Apache Kafka, MySQL, Swagger/OpenAPI, and JUnit/Mockito tests.

## 2. Components Orchestrated
| Service | Port | Source Folder |
|---|---|---|
| Eureka Server | `8761` | `../09-Eureka-Feign-Service-Discovery/eureka-server` |
| API Gateway | `8080` | `../10-Spring-Cloud-Gateway` |
| Student Service | `8081` | `../09-Eureka-Feign-Service-Discovery/student-service` |
| Course Service | `8082` | `../09-Eureka-Feign-Service-Discovery/course-service` |
| Marks Service (Feign) | `8083` | `../09-Eureka-Feign-Service-Discovery/marks-service` |
| Resilience4J Service | `8084` | `../11-Resilience4J` |
| Kafka Producer | `8085` | `../12-Kafka/student-producer` |
| Kafka Consumer | `8086` | `../12-Kafka/marks-consumer` |
| Swagger Student API | `8096` | `../06-Swagger-OpenAPI` |
| Apache Kafka Broker | `9092` | `../12-Kafka/docker-compose.yml` |

## 3. Steps to Execute
```powershell
# 1. Start Kafka
cd ..\12-Kafka; docker compose up -d; cd ..\18-Backend-Mini-Project
# 2. Launch all built JARs
.\start-mini-project.ps1
# 3. When finished
.\stop-mini-project.ps1
```

## 4. Actual Execution / Testing Status
- All referenced service JARs built with `EXIT 0`; live smoke-tested in Stage 9.
- Postman collection: `../Postman-Collections/WTN-FullStack-Lab.postman_collection.json`.
- Architecture diagram: `../Architecture-Diagrams/ARCHITECTURE.md`.
- SQL scripts: `../SQL-Scripts/`.
