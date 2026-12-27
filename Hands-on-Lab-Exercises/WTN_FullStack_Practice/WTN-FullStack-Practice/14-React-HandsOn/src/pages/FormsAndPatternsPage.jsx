import React, { useRef, useState } from 'react'
import { DataTracker, withLogger } from '../components/Patterns'

function SimpleBanner({ text }) {
  return <p style={{ marginTop: 4 }}>{text}</p>
}
const LoggedBanner = withLogger(SimpleBanner, 'SimpleBanner')

// Topics 12, 13, 14, 15, 16: Controlled, Uncontrolled, Validation, HOC, Render Props
export function FormsAndPatternsPage() {
  // Controlled Form state
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [marks, setMarks] = useState('')
  const [errors, setErrors] = useState({})
  const [controlledResult, setControlledResult] = useState('')

  // Uncontrolled Form refs
  const refName = useRef(null)
  const refDept = useRef(null)
  const [uncontrolledResult, setUncontrolledResult] = useState('')

  const handleControlledSubmit = (e) => {
    e.preventDefault()
    const errs = {}
    if (!name.trim()) errs.name = 'Name is required'
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) errs.email = 'Valid email is required'
    const num = Number(marks)
    if (marks === '' || Number.isNaN(num) || num < 0 || num > 100) errs.marks = 'Marks must be 0–100'
    setErrors(errs)
    if (Object.keys(errs).length === 0) {
      setControlledResult(`Submitted: ${name} (${email}) - ${num} marks`)
      setName(''); setEmail(''); setMarks('')
    }
  }

  const handleUncontrolledSubmit = (e) => {
    e.preventDefault()
    setUncontrolledResult(`Read from DOM refs: ${refName.current.value} (${refDept.current.value})`)
  }

  return (
    <div className="grid-2">
      <div className="card">
        <h3>Controlled Form + Validation</h3>
        <form onSubmit={handleControlledSubmit}>
          <label>Name</label>
          <input value={name} onChange={(e) => setName(e.target.value)} />
          {errors.name && <small style={{ color: '#dc2626' }}>{errors.name}</small>}
          <label>Email</label>
          <input value={email} onChange={(e) => setEmail(e.target.value)} />
          {errors.email && <small style={{ color: '#dc2626' }}>{errors.email}</small>}
          <label>Marks (0–100)</label>
          <input type="number" value={marks} onChange={(e) => setMarks(e.target.value)} />
          {errors.marks && <small style={{ color: '#dc2626' }}>{errors.marks}</small>}
          <button className="btn" style={{ marginTop: 12 }}>Validate & Submit</button>
        </form>
        {controlledResult && <div className="info-box">{controlledResult}</div>}
      </div>

      <div className="card">
        <h3>Uncontrolled Form (useRef)</h3>
        <form onSubmit={handleUncontrolledSubmit}>
          <label>Student Name</label>
          <input ref={refName} defaultValue="Aarav Sharma" />
          <label>Department</label>
          <input ref={refDept} defaultValue="CSE" />
          <button className="btn" style={{ marginTop: 12 }}>Read Ref Values</button>
        </form>
        {uncontrolledResult && <div className="info-box">{uncontrolledResult}</div>}
      </div>

      <div className="card">
        <h3>Higher Order Component (withLogger)</h3>
        <LoggedBanner text="Check browser console for [withLogger HOC] mount/unmount lifecycle logs." />
      </div>

      <div className="card">
        <h3>Render Props Pattern</h3>
        <DataTracker
          render={({ count, increment, reset }) => (
            <div>
              <p style={{ marginBottom: 8 }}>Tracked Clicks: <strong>{count}</strong></p>
              <button className="btn" onClick={increment}>Increment</button>{' '}
              <button className="btn btn-outline" onClick={reset}>Reset</button>
            </div>
          )}
        />
      </div>
    </div>
  )
}
