# Exercise 17: Angular & Angular Material Hands-On

## 1. Objective
Build an Angular 18 + Angular Material **Student Management Dashboard** demonstrating all 19 syllabus topics including modern (`@if`, `@for`, `@switch`) and classic (`*ngIf`, `*ngFor`, `*ngSwitch`) directives, `ngClass`, `ngStyle`, custom Pipes, `@Input`/`@Output`, lifecycle hooks, Services/DI, Routing, `HttpClient`, Template-driven & Reactive forms with validation, and live Spring Boot CRUD.

## 2. Steps to Execute
```powershell
# Start Exercise 06 Swagger Student API on port 8096, then:
cd 17-Angular-HandsOn
npm install --legacy-peer-deps
npm start
```
Open **http://localhost:4200**.

## 3. Actual Execution / Testing Status
- Production build (`ng build`): **Passed (29.39 s)**.
- Live UI rendered & screenshot captured in Stage 9.

## 4. Screenshots
See `../Screenshots/angular_dashboard.png`.

## 5. Simple Explanation for Evaluation
"Angular organizes apps into standalone components, injectable services, pipes, and routes. `HttpClient` communicates with the Spring Boot backend using RxJS Observables, while Angular Material provides accessible UI tables, cards, toolbars, and form controls."
