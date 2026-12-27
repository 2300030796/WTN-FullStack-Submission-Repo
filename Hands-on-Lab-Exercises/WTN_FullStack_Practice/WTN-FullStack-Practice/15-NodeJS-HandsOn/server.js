/**
 * Exercise 15: Basic Node.js HTTP Server (no Express required)
 * Run: node server.js  (http://localhost:3001)
 */
const http = require("http");
const { calculateGrade } = require("./studentUtils");

const students = [
  { id: 1, name: "Aarav Sharma", department: "CSE", marks: 88.5, grade: calculateGrade(88.5) },
  { id: 2, name: "Priya Nair", department: "ECE", marks: 94.0, grade: calculateGrade(94.0) },
  { id: 3, name: "Rohan Verma", department: "IT", marks: 73.0, grade: calculateGrade(73.0) },
];

const server = http.createServer((req, res) => {
  res.setHeader("Access-Control-Allow-Origin", "*");

  if (req.url === "/" && req.method === "GET") {
    res.writeHead(200, { "Content-Type": "text/plain" });
    res.end("Welcome to WTN Node.js HTTP Server! Try GET /api/students or GET /health");
  } else if (req.url === "/api/students" && req.method === "GET") {
    res.writeHead(200, { "Content-Type": "application/json" });
    res.end(JSON.stringify(students, null, 2));
  } else if (req.url === "/health" && req.method === "GET") {
    res.writeHead(200, { "Content-Type": "application/json" });
    res.end(JSON.stringify({ status: "UP", nodeVersion: process.version }));
  } else {
    res.writeHead(404, { "Content-Type": "application/json" });
    res.end(JSON.stringify({ error: "Route not found" }));
  }
});

const PORT = 3001;
server.listen(PORT, () => {
  console.log(`Node.js HTTP Server running at http://localhost:${PORT}`);
});
