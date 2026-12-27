# Exercise 09: Netflix OSS and Spring Cloud (Eureka, LoadBalancer & OpenFeign)

## 1. Objective
Run a Netflix Eureka Discovery Server, register Student, Course, and Marks services, and enable declarative inter-service communication with OpenFeign and LoadBalancer.

## 2. Concepts Used
- `@EnableEurekaServer` (Dashboard on port **8761**)
- `@EnableDiscoveryClient`
- `@EnableFeignClients` and `@FeignClient(name = "STUDENT-SERVICE")`
- Client-side load balancing via `spring-cloud-starter-loadbalancer`

## 3. Source Code
- `eureka-server/` (port 8761)
- `student-service/` (port 8081, registers as `STUDENT-SERVICE`)
- `course-service/` (port 8082, registers as `COURSE-SERVICE`)
- `marks-service/` (port 8083, Feign endpoint `GET /marks/report/{studentId}`)

## 4. Steps to Execute
Start in order: `eureka-server` → `student-service` → `course-service` → `marks-service`.
Open **http://localhost:8761** and call **http://localhost:8083/marks/report/1**.

## 5. Expected Output
Eureka dashboard displays `STUDENT-SERVICE`, `COURSE-SERVICE`, and `MARKS-SERVICE` as `UP`. `/marks/report/1` aggregates Student, Course, and Marks JSON via OpenFeign.

## 6. Actual Execution / Testing Status
- All 4 Maven builds succeeded; live Eureka dashboard + OpenFeign report verified & screenshot captured in Stage 9.

## 7. Screenshots
See `../Screenshots/eureka_dashboard.png`.

## 8. Simple Explanation for Evaluation
"Instead of hardcoding hostnames and ports, services register with Eureka. Marks Service calls `STUDENT-SERVICE` and `COURSE-SERVICE` by logical name using OpenFeign, and Spring Cloud LoadBalancer resolves available instances automatically."
