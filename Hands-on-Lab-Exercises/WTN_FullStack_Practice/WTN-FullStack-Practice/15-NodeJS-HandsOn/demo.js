/**
 * Exercise 15: Node.js Hands-On
 * Covers: Custom modules, Buffers, File System (fs), Streams
 */
const fs = require("fs");
const path = require("path");
const { calculateGrade, formatStudentSummary } = require("./studentUtils");

console.log("=== 1. Custom Node.js Module ===");
const students = [
  { id: 1, name: "Aarav Sharma", dept: "CSE", marks: 88.5 },
  { id: 2, name: "Priya Nair", dept: "ECE", marks: 94.0 },
  { id: 3, name: "Rohan Verma", dept: "IT", marks: 73.0 },
];
students.forEach((s) => console.log(formatStudentSummary(s)));

console.log("\n=== 2. Buffers ===");
const buf = Buffer.from("Wipro TalentNext Full Stack", "utf8");
console.log("UTF-8 Text :", buf.toString("utf8"));
console.log("Hex Encoded:", buf.toString("hex"));
console.log("Base64     :", buf.toString("base64"));
console.log("Byte Length:", buf.length);

console.log("\n=== 3. File System (fs) Operations ===");
const outDir = path.join(__dirname, "output");
if (!fs.existsSync(outDir)) fs.mkdirSync(outDir, { recursive: true });
const reportPath = path.join(outDir, "students_report.txt");
const content = students.map(formatStudentSummary).join("\n") + "\n";
fs.writeFileSync(reportPath, content, "utf8");
fs.appendFileSync(reportPath, "Generated via Node.js fs module\n", "utf8");
console.log("File written & read back:");
console.log(fs.readFileSync(reportPath, "utf8").trim());

console.log("\n=== 4. Streams (Readable -> Writable Pipe) ===");
const copyPath = path.join(outDir, "students_report_copy.txt");
const readStream = fs.createReadStream(reportPath, "utf8");
const writeStream = fs.createWriteStream(copyPath, "utf8");
readStream.on("data", (chunk) => {
  console.log(`Stream chunk received (${chunk.length} chars)`);
});
readStream.pipe(writeStream);
writeStream.on("finish", () => {
  console.log("Stream pipe completed ->", copyPath);
});
