# Exercise 11: Resilience4J Circuit Breaker

## 1. Objective
Protect inter-service calls to Course Service (`:8082`) using a Resilience4J Circuit Breaker with failure threshold, wait duration, automatic half-open transition, and fallback responses.

## 2. Concepts Used
- `@CircuitBreaker(name = "courseServiceCB", fallbackMethod = "courseFallback")`
- Failure rate threshold: `50%`, Sliding window: `4`, Min calls: `2`, Wait duration: `10s`
- Actuator endpoints: `/actuator/health`, `/actuator/circuitbreakers`
- States: `CLOSED` → `OPEN` → `HALF_OPEN` → `CLOSED`

## 3. Source Code
- `src/main/resources/application.yml`
- `src/main/java/com/wtn/resilience/Resilience4jApplication.java`

## 4. Steps to Execute
```powershell
mvn spring-boot:run
```
Test endpoints on port `8084`:
- `GET http://localhost:8084/api/resilience/courses/1`
- `GET http://localhost:8084/api/resilience/state`
Stop Course Service (`8082`) and call `/api/resilience/courses/1` 3 times → state transitions from `CLOSED` to `OPEN`, returning fallback JSON. Wait 10 seconds → state transitions to `HALF_OPEN`.

## 5. Expected Output
Clean fallback JSON when Course Service fails instead of cascading HTTP 500 errors.

## 6. Actual Execution / Testing Status
- Maven build succeeded (`EXIT 0`); live `CLOSED` → `OPEN` fallback behavior tested in Stage 9.

## 7. Screenshots
See `../Screenshots/`.

## 8. Simple Explanation for Evaluation
"A Circuit Breaker prevents a failing downstream service from slowing down or crashing the whole system. After enough failures (`50%`), it opens to fail fast with a fallback response, then periodically tests recovery in `HALF_OPEN` state."
