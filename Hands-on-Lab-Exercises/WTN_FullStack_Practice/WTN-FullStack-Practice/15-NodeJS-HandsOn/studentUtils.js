/**
 * Exercise 15: Node.js Modules - Custom reusable student helper module
 */
function calculateGrade(marks) {
  if (marks >= 90) return "A+";
  if (marks >= 80) return "A";
  if (marks >= 70) return "B+";
  if (marks >= 60) return "B";
  return marks >= 40 ? "C" : "F";
}

function formatStudentSummary(student) {
  return `${student.name} (${student.dept}) - Marks: ${student.marks} | Grade: ${calculateGrade(student.marks)}`;
}

module.exports = { calculateGrade, formatStudentSummary };
