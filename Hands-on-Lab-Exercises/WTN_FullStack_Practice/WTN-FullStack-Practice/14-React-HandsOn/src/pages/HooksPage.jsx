import React, { useEffect, useRef, useState } from 'react'

// Topics 5, 6, 7, 9, 10, 11: useState, Counter, Marks Calculator, Events, useRef, useEffect
export function HooksPage() {
  const [count, setCount] = useState(0)
  const [scores, setScores] = useState({ java: 85, react: 90, sql: 82 })
  const [seconds, setSeconds] = useState(0)
  const [running, setRunning] = useState(false)
  const inputRef = useRef(null)
  const prevCountRef = useRef(0)

  useEffect(() => {
    prevCountRef.current = count
  }, [count])

  useEffect(() => {
    if (!running) return
    const timer = setInterval(() => setSeconds((s) => s + 1), 1000)
    return () => clearInterval(timer) // cleanup mimics componentWillUnmount
  }, [running])

  const total = Number(scores.java) + Number(scores.react) + Number(scores.sql)
  const percentage = (total / 3).toFixed(2)
  const grade = percentage >= 90 ? 'A+' : percentage >= 80 ? 'A' : percentage >= 70 ? 'B+' : percentage >= 60 ? 'B' : 'C'

  return (
    <div className="grid-2">
      <div className="card">
        <h3>Counter App (useState + Event Handling)</h3>
        <p style={{ fontSize: '2.2rem', fontWeight: 700, margin: '10px 0' }}>{count}</p>
        <p style={{ color: '#64748b', marginBottom: 10 }}>Previous value (useRef): {prevCountRef.current}</p>
        <div style={{ display: 'flex', gap: 8 }}>
          <button className="btn" onClick={() => setCount((c) => c + 1)}>+1</button>
          <button className="btn btn-outline" onClick={() => setCount((c) => c - 1)}>-1</button>
          <button className="btn btn-danger" onClick={() => setCount(0)}>Reset</button>
        </div>
      </div>

      <div className="card">
        <h3>Marks Calculator</h3>
        <label>Java & Spring Boot</label>
        <input type="number" min="0" max="100" value={scores.java} onChange={(e) => setScores({ ...scores, java: e.target.value })} />
        <label>React.js</label>
        <input type="number" min="0" max="100" value={scores.react} onChange={(e) => setScores({ ...scores, react: e.target.value })} />
        <label>MySQL & JPA</label>
        <input type="number" min="0" max="100" value={scores.sql} onChange={(e) => setScores({ ...scores, sql: e.target.value })} />
        <div className="info-box" style={{ marginTop: 12 }}>
          Total: <strong>{total}/300</strong> • Avg: <strong>{percentage}%</strong> • Grade: <span className="badge badge-success">{grade}</span>
        </div>
      </div>

      <div className="card">
        <h3>useRef DOM Focus Demo</h3>
        <input ref={inputRef} placeholder="Click button to focus me using useRef" />
        <button className="btn" style={{ marginTop: 10 }} onClick={() => inputRef.current?.focus()}>
          Focus Input
        </button>
      </div>

      <div className="card">
        <h3>useEffect Lifecycle Timer</h3>
        <p style={{ fontSize: '2rem', fontWeight: 700, margin: '8px 0' }}>{seconds}s</p>
        <div style={{ display: 'flex', gap: 8 }}>
          <button className="btn btn-success" onClick={() => setRunning(true)}>Start</button>
          <button className="btn btn-outline" onClick={() => setRunning(false)}>Pause</button>
          <button className="btn btn-danger" onClick={() => { setRunning(false); setSeconds(0) }}>Reset</button>
        </div>
      </div>
    </div>
  )
}
