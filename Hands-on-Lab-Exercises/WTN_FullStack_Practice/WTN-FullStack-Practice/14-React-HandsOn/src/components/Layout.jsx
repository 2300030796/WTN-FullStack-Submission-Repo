import React from 'react'
import { NavLink } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export function Header() {
  const { user, logout } = useAuth()
  return (
    <header className="header">
      <h1>WTN React.js Hands-On Lab</h1>
      <nav>
        <NavLink to="/" end>Home</NavLink>
        <NavLink to="/students">Students (API CRUD)</NavLink>
        <NavLink to="/hooks">Hooks & Calc</NavLink>
        <NavLink to="/forms">Forms & Patterns</NavLink>
        <NavLink to="/protected">Protected</NavLink>
        {user ? (
          <button className="btn btn-danger" style={{ padding: '4px 10px' }} onClick={logout}>
            Logout ({user.username})
          </button>
        ) : (
          <NavLink to="/login">Login</NavLink>
        )}
      </nav>
    </header>
  )
}

export function Footer() {
  return (
    <footer className="footer">
      Wipro TalentNext Full Stack Hands-On • React.js + Vite + Spring Boot REST API
    </footer>
  )
}
