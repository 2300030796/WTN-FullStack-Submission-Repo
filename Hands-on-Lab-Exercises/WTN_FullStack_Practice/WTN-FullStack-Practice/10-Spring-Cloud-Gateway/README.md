# Exercise 10: Spring Cloud Gateway

## 1. Objective
Configure a single API Gateway entry point on port **8080** routing requests to Eureka-registered microservices using discovery-based `lb://` URIs.

## 2. Concepts Used
- Spring Cloud Gateway (`spring-cloud-starter-gateway`)
- `lb://STUDENT-SERVICE`, `lb://COURSE-SERVICE`, `lb://MARKS-SERVICE`
- `Path` predicates and `StripPrefix=1` filter
- Discovery Locator & Global CORS configuration

## 3. Source Code
- `src/main/resources/application.yml`
- `src/main/java/com/wtn/cloud/gateway/ApiGatewayApplication.java`

## 4. Direct vs Gateway Access
| Service | Direct URL | Gateway URL |
|---|---|---|
| Student Service | `http://localhost:8081/students` | `http://localhost:8080/api/students` |
| Course Service | `http://localhost:8082/courses` | `http://localhost:8080/api/courses` |
| Marks Report | `http://localhost:8083/marks/report/1` | `http://localhost:8080/api/marks/report/1` |

## 5. Steps to Execute
Ensure Eureka (`8761`) and the 3 services are running, then `mvn spring-boot:run`.

## 6. Actual Execution / Testing Status
- Maven build succeeded (`EXIT 0`); live gateway routing verified in Stage 9.

## 7. Screenshots
See `../Screenshots/`.

## 8. Simple Explanation for Evaluation
"The API Gateway is the single front door for all microservices. Clients only need to know port 8080 — the gateway strips `/api`, looks up the target service in Eureka, handles CORS, and forwards the request."
