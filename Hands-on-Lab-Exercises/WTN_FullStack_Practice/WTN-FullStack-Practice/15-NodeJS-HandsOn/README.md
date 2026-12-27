# Exercise 15: Node.js Hands-On

## 1. Objective
Demonstrate core Node.js runtime features required by the syllabus (Topics 23–27): HTTP Server, Custom Modules, Buffers, Streams, and File System (`fs`) operations.

## 2. Source Code
- `studentUtils.js` (custom module)
- `demo.js` (modules, Buffers, `fs` read/write/append, Readable→Writable stream piping)
- `server.js` (native `http` server on port `3001`)

## 3. Steps to Execute
```powershell
cd 15-NodeJS-HandsOn
npm run demo
npm start
```
Endpoints: `http://localhost:3001/`, `/api/students`, `/health`.

## 4. Actual Execution / Testing Status
- **Completed and verified**: `demo.js` executed cleanly with Node v24.4.1 (outputs in `output/students_report.txt` and `output/students_report_copy.txt`).

## 5. Simple Explanation for Evaluation
"Node.js runs JavaScript outside the browser using built-in modules like `http`, `fs`, `Buffer`, and `stream`. Streams process files chunk-by-chunk efficiently instead of loading the entire file into memory."
