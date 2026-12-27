# Exercise 12: Apache Kafka Event-Driven Communication

## 1. Objective
Publish student registration events from `student-producer` (`:8085`) to the Kafka topic `student-events` and consume them asynchronously in `marks-consumer` (`:8086`).

## 2. Concepts Used
- Apache Kafka 3.9.0 KRaft mode (`docker-compose.yml`)
- `NewTopic` creation (`student-events`)
- `KafkaTemplate.send(...)` Producer
- `@KafkaListener(topics = "student-events", groupId = "marks-service-group")` Consumer

## 3. Source Code
- `docker-compose.yml`
- `student-producer/src/main/java/com/wtn/kafka/producer/StudentProducerApplication.java`
- `marks-consumer/src/main/java/com/wtn/kafka/consumer/MarksConsumerApplication.java`

## 4. Steps to Execute
```powershell
docker compose up -d
# Start producer (:8085) and consumer (:8086)
# Publish event:
Invoke-RestMethod -Method POST -Uri http://localhost:8085/api/students/register -ContentType "application/json" -Body '{"studentId":101,"studentName":"Meera Krishnan","department":"IT","email":"meera@wtn.edu"}'
# Inspect consumed events:
Invoke-RestMethod http://localhost:8086/api/events
```

## 5. Expected Output
Consumer logs `[KAFKA CONSUMER - MARKS SERVICE] Received: ...` and `GET /api/events` returns the consumed event.

## 6. Actual Execution / Testing Status
- Live Apache Kafka 3.9.0 container running; end-to-end publish & consume tested in Stage 9.

## 7. Screenshots
See `../Screenshots/`.

## 8. Simple Explanation for Evaluation
"Kafka decouples microservices through asynchronous events. When a student registers, Student Service immediately publishes to `student-events` without waiting for Marks Service; Marks Service consumes the event whenever it is ready."
