import React, { useEffect, useState } from 'react'

const GATEWAY = import.meta.env.VITE_GATEWAY_URL || 'http://localhost:9080'

export default function App() {
  const [session, setSession] = useState(() => {
    const saved = localStorage.getItem('wtn_capstone_session')
    return saved ? JSON.parse(saved) : null
  })
  const [authMode, setAuthMode] = useState('login')
  const [creds, setCreds] = useState({ username: '', password: '', email: '', fullName: '' })
  const [tab, setTab] = useState('dashboard')
  const [students, setStudents] = useState([])
  const [courses, setCourses] = useState([])
  const [marks, setMarks] = useState([])
  const [notifications, setNotifications] = useState([])
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  const [studentForm, setStudentForm] = useState({ studentName: '', department: 'CSE', email: '', marks: 85 })
  const [courseForm, setCourseForm] = useState({ courseCode: '', courseName: '', credits: 3, department: 'CSE', instructor: '' })
  const [markForm, setMarkForm] = useState({ studentId: 1, courseId: 1, score: 85, semester: 'SEM-6' })

  const authHeaders = () => ({
    'Content-Type': 'application/json',
    Authorization: `Bearer ${session?.token || ''}`
  })

  const loadAll = async () => {
    if (!session) return
    setError('')
    try {
      const [sRes, cRes, mRes, nRes] = await Promise.all([
        fetch(`${GATEWAY}/api/students`, { headers: authHeaders() }),
        fetch(`${GATEWAY}/api/courses`, { headers: authHeaders() }),
        fetch(`${GATEWAY}/api/marks`, { headers: authHeaders() }),
        fetch(`${GATEWAY}/api/marks/notifications`, { headers: authHeaders() })
      ])
      if (sRes.status === 401) { logout(); return }
      setStudents(sRes.ok ? await sRes.json() : [])
      setCourses(cRes.ok ? await cRes.json() : [])
      setMarks(mRes.ok ? await mRes.json() : [])
      setNotifications(nRes.ok ? await nRes.json() : [])
    } catch (err) {
      setError(`Gateway unreachable at ${GATEWAY}. Start Capstone services (Eureka 9761, Gateway 9080, Auth 9084, Student 9081, Course 9082, Marks 9083).`)
    }
  }

  useEffect(() => { loadAll() }, [session])

  const handleAuth = async (e) => {
    e.preventDefault()
    setError('')
    try {
      const url = authMode === 'login' ? `${GATEWAY}/api/auth/login` : `${GATEWAY}/api/auth/register`
      const res = await fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(creds)
      })
      const data = await res.json()
      if (!res.ok) throw new Error(data.error || `HTTP ${res.status}`)
      localStorage.setItem('wtn_capstone_session', JSON.stringify(data))
      setSession(data)
    } catch (err) { setError(err.message) }
  }

  const logout = () => {
    localStorage.removeItem('wtn_capstone_session')
    setSession(null)
  }

  const postItem = async (path, body, okMsg, resetFn) => {
    setError(''); setNotice('')
    try {
      const res = await fetch(`${GATEWAY}${path}`, { method: 'POST', headers: authHeaders(), body: JSON.stringify(body) })
      if (res.status === 403) throw new Error(`Access Denied (HTTP 403): Role ${session.role} does not have permission for this action.`)
      if (!res.ok) throw new Error(`Request failed (HTTP ${res.status})`)
      setNotice(okMsg); resetFn(); loadAll()
    } catch (err) { setError(err.message) }
  }

  const deleteItem = async (path) => {
    setError(''); setNotice('')
    const res = await fetch(`${GATEWAY}${path}`, { method: 'DELETE', headers: authHeaders() })
    if (res.status === 403) { setError(`HTTP 403 Forbidden: Role ${session.role} cannot delete records.`); return }
    if (res.ok) { setNotice('Record deleted.'); loadAll() }
  }

  if (!session) {
    return (
      <div className="login-wrap">
        <div className="card">
          <h2 style={{ color: '#60a5fa', marginBottom: 6 }}>WTN Full Stack Capstone</h2>
          <p style={{ color: '#94a3b8', fontSize: '0.88rem', marginBottom: 14 }}>
            JWT Authentication + RBAC (Admin / Faculty / Student) via Spring Cloud Gateway
          </p>
          {error && <div className="alert">{error}</div>}
          <form onSubmit={handleAuth}>
            <label>Username</label>
            <input value={creds.username} onChange={(e) => setCreds({ ...creds, username: e.target.value })} required />
            {authMode === 'register' && (
              <>
                <label>Full Name</label>
                <input value={creds.fullName} onChange={(e) => setCreds({ ...creds, fullName: e.target.value })} required />
                <label>Email</label>
                <input type="email" value={creds.email} onChange={(e) => setCreds({ ...creds, email: e.target.value })} required />
              </>
            )}
            <label>Password</label>
            <input type="password" value={creds.password} onChange={(e) => setCreds({ ...creds, password: e.target.value })} required />
            <button className="btn" style={{ width: '100%', marginTop: 14 }}>
              {authMode === 'login' ? 'Sign In with JWT' : 'Register as Student'}
            </button>
          </form>
          <div style={{ marginTop: 14, display: 'flex', gap: 6, flexWrap: 'wrap' }}>
            <button className="btn btn-ghost" style={{ fontSize: '0.78rem' }} onClick={() => setCreds({ ...creds, username: 'admin', password: 'admin123' })}>Demo Admin</button>
            <button className="btn btn-ghost" style={{ fontSize: '0.78rem' }} onClick={() => setCreds({ ...creds, username: 'faculty', password: 'faculty123' })}>Demo Faculty</button>
            <button className="btn btn-ghost" style={{ fontSize: '0.78rem' }} onClick={() => setCreds({ ...creds, username: 'student', password: 'student123' })}>Demo Student</button>
          </div>
          <p style={{ marginTop: 14, fontSize: '0.85rem', textAlign: 'center', color: '#94a3b8' }}>
            {authMode === 'login' ? 'New student? ' : 'Already have an account? '}
            <a href="#" style={{ color: '#60a5fa' }} onClick={(e) => { e.preventDefault(); setAuthMode(authMode === 'login' ? 'register' : 'login') }}>
              {authMode === 'login' ? 'Create Account' : 'Sign In'}
            </a>
          </p>
        </div>
      </div>
    )
  }

  const avgScore = marks.length ? (marks.reduce((a, b) => a + b.score, 0) / marks.length).toFixed(1) : '0.0'
  const roleClass = session.role === 'ADMIN' ? 'badge badge-admin' : session.role === 'FACULTY' ? 'badge badge-faculty' : 'badge badge-student'

  return (
    <div>
      <header className="topbar">
        <span className="brand">WTN Capstone – Student Management System</span>
        <div style={{ display: 'flex', gap: 12, alignItems: 'center' }}>
          <span>{session.fullName}</span>
          <span className={roleClass}>{session.role}</span>
          <button className="btn btn-ghost" onClick={logout}>Logout</button>
        </div>
      </header>

      <main className="shell">
        <div className="tabs">
          {['dashboard', 'students', 'courses', 'marks', 'kafka'].map((t) => (
            <button key={t} className={`tab ${tab === t ? 'active' : ''}`} onClick={() => setTab(t)}>
              {t === 'kafka' ? `Kafka Events (${notifications.length})` : t.charAt(0).toUpperCase() + t.slice(1)}
            </button>
          ))}
        </div>

        {error && <div className="alert">{error}</div>}
        {notice && <div className="ok">{notice}</div>}

        {tab === 'dashboard' && (
          <>
            <div className="kpi-grid">
              <div className="kpi"><div className="label">Registered Students</div><div className="val">{students.length}</div></div>
              <div className="kpi"><div className="label">Active Courses</div><div className="val">{courses.length}</div></div>
              <div className="kpi"><div className="label">Marks Entries</div><div className="val">{marks.length}</div></div>
              <div className="kpi"><div className="label">Average Score</div><div className="val">{avgScore}%</div></div>
            </div>
            <div className="card">
              <h3>Role-Based Access Control Matrix (Enforced by Spring Security JWT Filters)</h3>
              <table>
                <thead><tr><th>Module</th><th>ADMIN</th><th>FACULTY</th><th>STUDENT</th></tr></thead>
                <tbody>
                  <tr><td>Students</td><td>GET / POST / PUT / DELETE</td><td>GET / PUT</td><td>GET (read-only)</td></tr>
                  <tr><td>Courses</td><td>GET / POST / DELETE</td><td>GET / POST</td><td>GET (read-only)</td></tr>
                  <tr><td>Marks</td><td>GET / POST / DELETE</td><td>GET / POST</td><td>GET (read-only)</td></tr>
                </tbody>
              </table>
            </div>
          </>
        )}

        {tab === 'students' && (
          <div className="card">
            <h3>Students Management</h3>
            {session.role === 'ADMIN' && (
              <div className="form-grid" style={{ margin: '12px 0' }}>
                <div><label>Name</label><input value={studentForm.studentName} onChange={(e) => setStudentForm({ ...studentForm, studentName: e.target.value })} /></div>
                <div><label>Dept</label><input value={studentForm.department} onChange={(e) => setStudentForm({ ...studentForm, department: e.target.value })} /></div>
                <div><label>Email</label><input value={studentForm.email} onChange={(e) => setStudentForm({ ...studentForm, email: e.target.value })} /></div>
                <div><label>Marks</label><input type="number" value={studentForm.marks} onChange={(e) => setStudentForm({ ...studentForm, marks: Number(e.target.value) })} /></div>
                <button className="btn" onClick={() => postItem('/api/students', studentForm, 'Student registered & Kafka event emitted!', () => setStudentForm({ studentName: '', department: 'CSE', email: '', marks: 85 }))}>
                  Add Student
                </button>
              </div>
            )}
            <table>
              <thead><tr><th>ID</th><th>Name</th><th>Department</th><th>Email</th><th>Marks</th><th>Action</th></tr></thead>
              <tbody>
                {students.map((s) => (
                  <tr key={s.studentId}>
                    <td>{s.studentId}</td><td>{s.studentName}</td><td>{s.department}</td><td>{s.email}</td><td>{s.marks}</td>
                    <td>{session.role === 'ADMIN' ? <button className="btn btn-danger" style={{ padding: '4px 10px' }} onClick={() => deleteItem(`/api/students/${s.studentId}`)}>Delete</button> : '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {tab === 'courses' && (
          <div className="card">
            <h3>Courses Management</h3>
            {(session.role === 'ADMIN' || session.role === 'FACULTY') && (
              <div className="form-grid" style={{ margin: '12px 0' }}>
                <div><label>Code</label><input value={courseForm.courseCode} onChange={(e) => setCourseForm({ ...courseForm, courseCode: e.target.value })} placeholder="CS401" /></div>
                <div><label>Course Name</label><input value={courseForm.courseName} onChange={(e) => setCourseForm({ ...courseForm, courseName: e.target.value })} /></div>
                <div><label>Credits</label><input type="number" value={courseForm.credits} onChange={(e) => setCourseForm({ ...courseForm, credits: Number(e.target.value) })} /></div>
                <div><label>Instructor</label><input value={courseForm.instructor} onChange={(e) => setCourseForm({ ...courseForm, instructor: e.target.value })} /></div>
                <button className="btn" onClick={() => postItem('/api/courses', courseForm, 'Course added!', () => setCourseForm({ courseCode: '', courseName: '', credits: 3, department: 'CSE', instructor: '' }))}>
                  Add Course
                </button>
              </div>
            )}
            <table>
              <thead><tr><th>ID</th><th>Code</th><th>Title</th><th>Credits</th><th>Department</th><th>Instructor</th></tr></thead>
              <tbody>
                {courses.map((c) => (
                  <tr key={c.courseId}><td>{c.courseId}</td><td>{c.courseCode}</td><td>{c.courseName}</td><td>{c.credits}</td><td>{c.department}</td><td>{c.instructor}</td></tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {tab === 'marks' && (
          <div className="card">
            <h3>Marks Management</h3>
            {(session.role === 'ADMIN' || session.role === 'FACULTY') && (
              <div className="form-grid" style={{ margin: '12px 0' }}>
                <div><label>Student ID</label><input type="number" value={markForm.studentId} onChange={(e) => setMarkForm({ ...markForm, studentId: Number(e.target.value) })} /></div>
                <div><label>Course ID</label><input type="number" value={markForm.courseId} onChange={(e) => setMarkForm({ ...markForm, courseId: Number(e.target.value) })} /></div>
                <div><label>Score (0-100)</label><input type="number" value={markForm.score} onChange={(e) => setMarkForm({ ...markForm, score: Number(e.target.value) })} /></div>
                <div><label>Semester</label><input value={markForm.semester} onChange={(e) => setMarkForm({ ...markForm, semester: e.target.value })} /></div>
                <button className="btn" onClick={() => postItem('/api/marks', markForm, 'Marks recorded!', () => {})}>Record Marks</button>
              </div>
            )}
            <table>
              <thead><tr><th>ID</th><th>Student ID</th><th>Course ID</th><th>Score</th><th>Grade</th><th>Semester</th></tr></thead>
              <tbody>
                {marks.map((m) => (
                  <tr key={m.markId}><td>{m.markId}</td><td>{m.studentId}</td><td>{m.courseId}</td><td>{m.score}</td><td><span className="badge">{m.grade}</span></td><td>{m.semester}</td></tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {tab === 'kafka' && (
          <div className="card">
            <h3>Live Kafka Student Registration Events (Consumed by Marks Service)</h3>
            {!notifications.length ? <p style={{ color: '#94a3b8', marginTop: 8 }}>No new Kafka events consumed yet. Register a student as ADMIN to trigger `student-events`.</p> : (
              <table>
                <thead><tr><th>Received At</th><th>Event JSON</th></tr></thead>
                <tbody>{notifications.map((n, i) => <tr key={i}><td>{n.receivedAt}</td><td><code>{n.event}</code></td></tr>)}</tbody>
              </table>
            )}
          </div>
        )}
      </main>
    </div>
  )
}
