import React from 'react'
import { Link } from 'react-router-dom'

// Topic 3 & 4: StudentCard, StudentList, StudentDetails with Props
export function StudentCard({ student, onEdit, onDelete }) {
  const grade = student.marks >= 90 ? 'A+' : student.marks >= 80 ? 'A' : student.marks >= 70 ? 'B+' : 'B'
  return (
    <div className="card" style={{ marginBottom: 0 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h3 style={{ fontSize: '1.05rem' }}>{student.studentName}</h3>
        <span className="badge">{student.department}</span>
      </div>
      <p style={{ color: '#64748b', fontSize: '0.88rem', margin: '6px 0' }}>{student.email}</p>
      <p style={{ fontWeight: 700, marginBottom: 10 }}>
        Marks: {student.marks} / 100 <span className="badge badge-success" style={{ marginLeft: 6 }}>{grade}</span>
      </p>
      <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
        <Link className="btn btn-outline" style={{ textDecoration: 'none', padding: '5px 10px' }} to={`/students/${student.studentId}`}>
          Details
        </Link>
        {onEdit && <button className="btn" style={{ padding: '5px 10px' }} onClick={() => onEdit(student)}>Edit</button>}
        {onDelete && <button className="btn btn-danger" style={{ padding: '5px 10px' }} onClick={() => onDelete(student.studentId)}>Delete</button>}
      </div>
    </div>
  )
}

export function StudentList({ students, onEdit, onDelete }) {
  if (!students.length) return <p style={{ color: '#64748b' }}>No students match your search.</p>
  return (
    <div className="grid-3">
      {students.map((s) => (
        <StudentCard key={s.studentId} student={s} onEdit={onEdit} onDelete={onDelete} />
      ))}
    </div>
  )
}
