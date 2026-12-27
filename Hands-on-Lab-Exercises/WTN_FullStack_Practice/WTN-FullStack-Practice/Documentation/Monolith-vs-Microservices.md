# Monolithic vs Microservices Comparison (Exercise 07)

| Aspect | Monolithic Architecture | Microservices Architecture |
|---|---|---|
| Deployment | Single JAR (`monolith-student-system`) | Independent JARs (`student`, `course`, `marks`, etc.) |
| Database | Single shared MySQL schema (`wtn_monolith_db`) | Database-per-service (`wtn_student_db`, `wtn_course_db`, `wtn_marks_db`) |
| Scaling | Scale entire app together | Scale only busy services (e.g., Marks during exams) |
| Fault Isolation | One crash can bring down all modules | Circuit Breaker (Resilience4J) isolates failures |
| Communication | In-process Java method calls | REST / OpenFeign / Apache Kafka events |
| Complexity | Very simple for small teams | Higher operational overhead (Eureka, Gateway, monitoring) |
| Best Use Case | Rapid prototyping, small apps | Large systems needing independent team releases |
