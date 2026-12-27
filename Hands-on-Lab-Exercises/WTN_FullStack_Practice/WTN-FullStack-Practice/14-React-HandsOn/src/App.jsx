import React from 'react'
import { Link, Navigate, Route, Routes } from 'react-router-dom'
import { Footer, Header } from './components/Layout'
import { StudentsPage } from './pages/StudentsPage'
import { StudentDetailsPage } from './pages/StudentDetailsPage'
import { HooksPage } from './pages/HooksPage'
import { FormsAndPatternsPage } from './pages/FormsAndPatternsPage'
import { LoginPage, ProtectedLayout, ProtectedOverview, ProtectedProfile, ProtectedRoute } from './pages/ProtectedPages'

function HomePage() {
  const topics = [
    '1. Vite Project Setup', '2-4. Components, JSX & Props', '5-9. useState, Counter, Calc, Search & Events',
    '10-11. useRef & useEffect Lifecycle', '12-14. Controlled, Uncontrolled & Validation',
    '15-16. withLogger HOC & Render Props', '17-18. Context API & AuthContext',
    '19-22. Router, Protected, Nested & Dynamic Routes', '28. Live Spring Boot REST API CRUD'
  ]
  return (
    <div>
      <div className="card">
        <h2>Wipro TalentNext – React.js Hands-On Dashboard</h2>
        <p style={{ color: '#475569', margin: '8px 0 14px' }}>
          Interactive lab covering all React.js syllabus topics plus live integration with the Spring Boot Student REST API.
        </p>
        <div className="grid-3">
          {topics.map((t) => (
            <div key={t} className="info-box" style={{ margin: 0 }}>{t}</div>
          ))}
        </div>
        <div style={{ marginTop: 16, display: 'flex', gap: 10, flexWrap: 'wrap' }}>
          <Link to="/students" className="btn" style={{ textDecoration: 'none' }}>Open Live Student CRUD</Link>
          <Link to="/hooks" className="btn btn-outline" style={{ textDecoration: 'none' }}>Hooks & Marks Calc</Link>
          <Link to="/forms" className="btn btn-outline" style={{ textDecoration: 'none' }}>Forms, HOC & Render Props</Link>
        </div>
      </div>
    </div>
  )
}

export default function App() {
  return (
    <div className="app-shell">
      <Header />
      <main className="main">
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/students" element={<StudentsPage />} />
          <Route path="/students/:id" element={<StudentDetailsPage />} />
          <Route path="/hooks" element={<HooksPage />} />
          <Route path="/forms" element={<FormsAndPatternsPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/protected" element={<ProtectedRoute><ProtectedLayout /></ProtectedRoute>}>
            <Route index element={<Navigate to="overview" replace />} />
            <Route path="overview" element={<ProtectedOverview />} />
            <Route path="profile" element={<ProtectedProfile />} />
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      <Footer />
    </div>
  )
}
