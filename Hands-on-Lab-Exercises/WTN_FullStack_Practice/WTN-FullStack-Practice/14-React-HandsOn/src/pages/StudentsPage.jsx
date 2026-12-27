import React, { useEffect, useState } from 'react'
import { StudentList } from '../components/StudentComponents'

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8096'

const emptyForm = { studentName: '', department: 'CSE', email: '', marks: '' }

// Topic 28: Real Spring Boot REST API CRUD + Search + Loading + Error Handling
export function StudentsPage() {
  const [students, setStudents] = useState([])
  const [search, setSearch] = useState('')
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  const loadStudents = async (query = '') => {
    setLoading(true)
    setError('')
    try {
      const url = query.trim()
        ? `${API_BASE}/students?q=${encodeURIComponent(query.trim())}`
        : `${API_BASE}/students`
      const res = await fetch(url)
      if (!res.ok) throw new Error(`API returned HTTP ${res.status}`)
      const data = await res.json()
      setStudents(data)
    } catch (err) {
      setError(`Could not reach Spring Boot API at ${API_BASE}/students (${err.message}). Start Exercise 06 Swagger API on port 8096.`)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadStudents()
  }, [])

  const handleSearch = (e) => {
    const val = e.target.value
    setSearch(val)
    loadStudents(val)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setMessage('')
    const marksNum = Number(form.marks)
    if (!form.studentName.trim() || !form.email.includes('@') || Number.isNaN(marksNum) || marksNum < 0 || marksNum > 100) {
      setError('Please enter a valid name, email, and marks between 0 and 100.')
      return
    }
    try {
      const payload = { ...form, marks: marksNum }
      const url = editingId ? `${API_BASE}/students/${editingId}` : `${API_BASE}/students`
      const method = editingId ? 'PUT' : 'POST'
      const res = await fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      })
      if (!res.ok) {
        const text = await res.text()
        throw new Error(`HTTP ${res.status}: ${text}`)
      }
      setMessage(editingId ? 'Student updated in MySQL!' : 'Student created in MySQL!')
      setForm(emptyForm)
      setEditingId(null)
      loadStudents(search)
    } catch (err) {
      setError(err.message)
    }
  }

  const handleEdit = (student) => {
    setEditingId(student.studentId)
    setForm({
      studentName: student.studentName,
      department: student.department,
      email: student.email,
      marks: String(student.marks)
    })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const handleDelete = async (id) => {
    setError('')
    try {
      const res = await fetch(`${API_BASE}/students/${id}`, { method: 'DELETE' })
      if (!res.ok) throw new Error(`HTTP ${res.status}`)
      setMessage(`Deleted student #${id}`)
      loadStudents(search)
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div>
      <div className="card">
        <h2>{editingId ? `Edit Student #${editingId}` : 'Add Student (Spring Boot API)'}</h2>
        <p style={{ color: '#64748b', fontSize: '0.88rem' }}>Connected to: <code>{API_BASE}/students</code></p>
        {error && <div className="error-box">{error}</div>}
        {message && <div className="info-box">{message}</div>}
        <form onSubmit={handleSubmit} className="grid-2" style={{ gap: 12 }}>
          <div>
            <label>Student Name</label>
            <input value={form.studentName} onChange={(e) => setForm({ ...form, studentName: e.target.value })} placeholder="e.g. Kavya Menon" />
          </div>
          <div>
            <label>Department</label>
            <select value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })}>
              <option>CSE</option><option>ECE</option><option>IT</option><option>MECH</option>
            </select>
          </div>
          <div>
            <label>Email</label>
            <input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} placeholder="kavya@wtn.edu" />
          </div>
          <div>
            <label>Marks (0 - 100)</label>
            <input type="number" step="0.5" value={form.marks} onChange={(e) => setForm({ ...form, marks: e.target.value })} placeholder="88.5" />
          </div>
          <div style={{ display: 'flex', gap: 10, alignItems: 'end' }}>
            <button type="submit" className="btn">{editingId ? 'Update Student' : 'Create Student'}</button>
            {editingId && (
              <button type="button" className="btn btn-outline" onClick={() => { setEditingId(null); setForm(emptyForm) }}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10, marginBottom: 14 }}>
          <h2>Student List ({students.length})</h2>
          <input style={{ maxWidth: 280, marginTop: 0 }} placeholder="Search by name or department..." value={search} onChange={handleSearch} />
        </div>
        {loading ? <p>Loading students from Spring Boot API...</p> : (
          <StudentList students={students} onEdit={handleEdit} onDelete={handleDelete} />
        )}
      </div>
    </div>
  )
}
