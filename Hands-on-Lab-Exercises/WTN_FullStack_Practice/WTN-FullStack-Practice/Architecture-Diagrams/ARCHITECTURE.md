# Architecture Diagrams (Mermaid)

## 1. Monolithic Architecture (Exercise 07)
```mermaid
flowchart TB
    Client["Browser / Postman"] --> App["Single Spring Boot Application (:8097)"]
    subgraph App["Monolith: monolith-student-system"]
        Dept["Department Module"]
        Stu["Student Module"]
        Crs["Course Module"]
        Mrk["Marks Module"]
        Stu --> Dept
        Crs --> Dept
        Mrk --> Stu
        Mrk --> Crs
    end
    App --> DB[("Single MySQL DB: wtn_monolith_db")]
```

## 2. Microservices + Spring Cloud + Kafka (Exercises 08-12 & 18)
```mermaid
flowchart LR
    Client["Client / React / Angular / Postman"] --> GW["Spring Cloud Gateway (:8080)"]
    GW -.->|Discovery| Eureka["Eureka Server (:8761)"]
    GW -->|/api/students/**| SS["Student Service (:8081)"]
    GW -->|/api/courses/**| CS["Course Service (:8082)"]
    GW -->|/api/marks/**| MS["Marks Service + OpenFeign (:8083)"]
    MS -->|Feign + LoadBalancer| SS
    MS -->|Feign + LoadBalancer| CS
    R4J["Resilience4J Demo (:8084)"] -->|CircuitBreaker| CS
    KP["Student Producer (:8085)"] -->|student-events| Kafka["Apache Kafka (:9092)"]
    Kafka -->|Subscribe| KC["Marks Consumer (:8086)"]
    SS --> SDB[("wtn_student_db")]
    CS --> CDB[("wtn_course_db")]
    MS --> MDB[("wtn_marks_db")]
```

## 3. Full Stack Capstone with JWT & RBAC (Exercise 19)
```mermaid
flowchart LR
    UI["React + Vite Capstone UI (:5174)"] --> GW["Capstone Gateway (:9080)"]
    GW -.-> Eureka["Capstone Eureka (:9761)"]
    GW -->|/api/auth/**| Auth["Auth Service (:9084) - BCrypt & JWT"]
    GW -->|/api/students/**| Stu["Student Service (:9081) - JWT RBAC"]
    GW -->|/api/courses/**| Crs["Course Service (:9082) - JWT RBAC"]
    GW -->|/api/marks/**| Mrk["Marks Service (:9083) - JWT RBAC + R4J"]
    Stu -->|student-events| Kafka["Apache Kafka (:9092)"]
    Kafka --> Mrk
    Auth --> ADB[("wtn_capstone_auth_db")]
    Stu --> SDB[("wtn_capstone_student_db")]
    Crs --> CDB[("wtn_capstone_course_db")]
    Mrk --> MDB[("wtn_capstone_marks_db")]
```
