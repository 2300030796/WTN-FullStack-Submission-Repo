import React, { useState } from 'react'
import { Navigate, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export function LoginPage() {
  const [username, setUsername] = useState('student_user')
  const [role, setRole] = useState('STUDENT')
  const { login } = useAuth()
  const navigate = useNavigate()

  const handleLogin = (e) => {
    e.preventDefault()
    login(username, role)
    navigate('/protected/overview')
  }

  return (
    <div className="card" style={{ maxWidth: 420, margin: '20px auto' }}>
      <h2>Login (AuthContext Demo)</h2>
      <form onSubmit={handleLogin}>
        <label>Username</label>
        <input value={username} onChange={(e) => setUsername(e.target.value)} required />
        <label>Role</label>
        <select value={role} onChange={(e) => setRole(e.target.value)}>
          <option>STUDENT</option><option>FACULTY</option><option>ADMIN</option>
        </select>
        <button className="btn" style={{ marginTop: 14, width: '100%' }}>Sign In</button>
      </form>
    </div>
  )
}

// Topic 20: Protected Route wrapper
export function ProtectedRoute({ children }) {
  const { isAuthenticated } = useAuth()
  if (!isAuthenticated) return <Navigate to="/login" replace />
  return children
}

// Topic 21: Nested Routes layout
export function ProtectedLayout() {
  return (
    <div className="card">
      <h2>Protected Area (Nested Routes + AuthContext)</h2>
      <div className="sub-nav">
        <NavLink to="/protected/overview">Overview</NavLink>
        <NavLink to="/protected/profile">Profile</NavLink>
      </div>
      <Outlet />
    </div>
  )
}

export function ProtectedOverview() {
  const { user } = useAuth()
  return (
    <div className="info-box">
      Welcome <strong>{user?.username}</strong>! You accessed a protected nested route as <strong>{user?.role}</strong>.
    </div>
  )
}

export function ProtectedProfile() {
  const { user } = useAuth()
  return (
    <table>
      <tbody>
        <tr><th>Username</th><td>{user?.username}</td></tr>
        <tr><th>Role</th><td><span className="badge">{user?.role}</span></td></tr>
        <tr><th>Logged In At</th><td>{user?.loggedInAt}</td></tr>
      </tbody>
    </table>
  )
}
