# Exercise 19: Full Stack Capstone – Student Management System (JWT + RBAC)

## 1. Objective
Deliver a complete, secure, full-stack Student Management System combining Spring Boot Microservices, Eureka Server, Spring Cloud Gateway, MySQL, Apache Kafka, Resilience4J, **real Spring Security + BCrypt + HS256 JWT Authentication + Role-Based Access Control (`ADMIN`, `FACULTY`, `STUDENT`)**, and a modern **React + Vite** dashboard.

## 2. Default Demo Accounts (Seeded in `wtn_capstone_auth_db`)
| Username | Password | Role | Permissions |
|---|---|---|---|
| `admin` | `admin123` | `ADMIN` | Full CRUD across Students, Courses, Marks |
| `faculty` | `faculty123` | `FACULTY` | Read Students/Courses, Update Students, Create Courses & Marks |
| `student` | `student123` | `STUDENT` | Read-only access (POST/PUT/DELETE return HTTP `403 Forbidden`) |

## 3. Architecture & Ports
- `capstone-eureka` → `9761`
- `capstone-gateway` → `9080`
- `capstone-auth-service` → `9084` (`wtn_capstone_auth_db`)
- `capstone-student-service` → `9081` (`wtn_capstone_student_db`, Kafka producer)
- `capstone-course-service` → `9082` (`wtn_capstone_course_db`)
- `capstone-marks-service` → `9083` (`wtn_capstone_marks_db`, Kafka consumer + Resilience4J)
- `frontend` (React + Vite) → `5174`

## 4. Security Transparency
- **Implemented for real**: BCrypt password hashing, HS256 JWT signing & verification via `jjwt 0.11.5`, stateless Spring Security `OncePerRequestFilter` on every microservice, server-side RBAC HTTP method restrictions returning real `401 Unauthorized` and `403 Forbidden`.
- **Classroom dev note**: Default fallback JWT secret is provided only for easy local startup; override `JWT_SECRET` environment variable in any shared/production deployment.

## 5. Steps to Execute
```powershell
# Start backend services:
.\start-capstone.ps1
# Start React frontend:
cd frontend
npm install
npm run dev
```
Open **http://localhost:5174**.
