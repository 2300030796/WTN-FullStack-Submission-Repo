# Exercise 14: React.js Hands-On Lab (Vite)

## 1. Objective
Build an interactive React.js + Vite application covering all syllabus React topics (Components, JSX, Props, Hooks, Forms, HOC, Render Props, Context API, React Router, Protected/Nested/Dynamic Routes) plus **live CRUD integration with the Spring Boot Student REST API (`:8096`)**.

*(Note: Node.js topics 23–27 are implemented separately in `../15-NodeJS-HandsOn/`.)*

## 2. Topics Implemented
- Vite setup, JSX, `Header`, `Footer`, `StudentList`, `StudentCard`, `StudentDetails`
- Props, `useState`, Counter, Marks Calculator, Student Search, Event handling
- `useRef` (DOM focus & previous counter value) & `useEffect` (lifecycle timer & cleanup)
- Controlled & Uncontrolled forms with validation
- Higher Order Component (`withLogger`) & Render Props (`DataTracker`)
- Context API & `AuthContext`
- React Router v6: Protected routes, Nested routes (`/protected/overview`, `/protected/profile`), Dynamic routes (`/students/:id`)
- Live Spring Boot API CRUD with loading state & error handling

## 3. Steps to Execute
```powershell
# 1. Start Spring Boot backend (Exercise 06 on port 8096)
# 2. Run React app:
cd 14-React-HandsOn
npm install
npm run dev
```
Open **http://localhost:5173**.

## 4. Actual Execution / Testing Status
- Production build (`npm run build`): **Passed (2.46 s)**.
- Live UI rendered & screenshot captured in Stage 9.

## 5. Screenshots
See `../Screenshots/react_home.png` and `../Screenshots/react_students_crud.png`.

## 6. Simple Explanation for Evaluation
"React breaks UI into reusable components managed by props and state. Hooks (`useState`, `useEffect`, `useRef`) manage local state and side effects, Context shares auth state globally, and `fetch()` connects the UI directly to the Spring Boot MySQL backend."
