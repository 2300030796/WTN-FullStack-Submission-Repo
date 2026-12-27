import React, { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8096'

// Topic 3 & 22: StudentDetails component via Dynamic Route /students/:id
export function StudentDetailsPage() {
  const { id } = useParams()
  const [student, setStudent] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    fetch(`${API_BASE}/students/${id}`)
      .then((res) => {
        if (!res.ok) throw new Error(`Student #${id} not found (HTTP ${res.status})`)
        return res.json()
      })
      .then(setStudent)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [id])

  if (loading) return <div className="card">Loading student details...</div>
  if (error) return <div className="card"><div className="error-box">{error}</div><Link to="/students" className="btn">Back</Link></div>

  return (
    <div className="card">
      <h2>Student Details (Dynamic Route: /students/{id})</h2>
      <table>
        <tbody>
          <tr><th>Student ID</th><td>{student.studentId}</td></tr>
          <tr><th>Name</th><td>{student.studentName}</td></tr>
          <tr><th>Department</th><td><span className="badge">{student.department}</span></td></tr>
          <tr><th>Email</th><td>{student.email}</td></tr>
          <tr><th>Marks</th><td><strong>{student.marks} / 100</strong></td></tr>
        </tbody>
      </table>
      <div style={{ marginTop: 14 }}>
        <Link to="/students" className="btn" style={{ textDecoration: 'none' }}>Back to Student List</Link>
      </div>
    </div>
  )
}
