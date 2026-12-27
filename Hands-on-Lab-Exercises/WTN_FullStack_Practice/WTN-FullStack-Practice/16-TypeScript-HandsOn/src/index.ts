/**
 * Exercise 16: TypeScript Hands-On
 * Covers ALL 11 required topics:
 * 1. Variables & data types   2. Arrays           3. Functions
 * 4. Loops                    5. Conditionals     6. Student class
 * 7. Constructors             8. Class methods    9. Inheritance
 * 10. Interfaces              11. Creating & displaying Student objects
 */

// 1. Variables and Data Types
const batchName: string = "Wipro TalentNext 2026";
const passingMarks: number = 40;
let isLabActive: boolean = true;
console.log("=== 1. Variables & Data Types ===");
console.log({ batchName, passingMarks, isLabActive });

// 2. Arrays
const departments: string[] = ["CSE", "ECE", "IT", "MECH"];
const sampleMarks: number[] = [88, 92, 76, 69, 95];
console.log("\n=== 2. Arrays ===");
console.log("Departments:", departments.join(", "));
console.log("Sample Marks:", sampleMarks);

// 3. Functions
function calculateAverage(scores: number[]): number {
  const total = scores.reduce((sum, val) => sum + val, 0);
  return Number((total / scores.length).toFixed(2));
}

function getGrade(marks: number): string {
  // 5. Conditional statements
  if (marks >= 90) return "A+";
  else if (marks >= 80) return "A";
  else if (marks >= 70) return "B+";
  else if (marks >= 60) return "B";
  else if (marks >= passingMarks) return "C";
  return "F";
}

console.log("\n=== 3, 4 & 5. Functions, Loops & Conditionals ===");
console.log("Average Marks:", calculateAverage(sampleMarks));
for (let i = 0; i < sampleMarks.length; i++) {
  const m = sampleMarks[i];
  const status = m >= passingMarks ? "PASS" : "FAIL";
  console.log(`Score ${i + 1}: ${m} -> Grade ${getGrade(m)} (${status})`);
}

// 10. Interfaces
interface IStudent {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

// Base class for 9. Inheritance
class Person {
  constructor(protected fullName: string, protected email: string) {}

  describe(): string {
    return `${this.fullName} <${this.email}>`;
  }
}

// 6, 7, 8 & 9. Student Class extending Person and implementing IStudent
class Student extends Person implements IStudent {
  public studentId: number;
  public studentName: string;
  public department: string;
  public override email: string;
  public marks: number;

  constructor(studentId: number, studentName: string, department: string, email: string, marks: number) {
    super(studentName, email);
    this.studentId = studentId;
    this.studentName = studentName;
    this.department = department;
    this.email = email;
    this.marks = marks;
  }

  getResult(): string {
    return this.marks >= passingMarks ? "PASS" : "FAIL";
  }

  getGrade(): string {
    return getGrade(this.marks);
  }

  displayInfo(): string {
    return `[#${this.studentId}] ${this.describe()} | Dept: ${this.department} | Marks: ${this.marks} | Grade: ${this.getGrade()} (${this.getResult()})`;
  }
}

// Subclass showing multi-level Inheritance
class GraduateStudent extends Student {
  constructor(
    studentId: number,
    studentName: string,
    department: string,
    email: string,
    marks: number,
    public capstoneTopic: string
  ) {
    super(studentId, studentName, department, email, marks);
  }

  override displayInfo(): string {
    return `${super.displayInfo()} | Capstone: "${this.capstoneTopic}"`;
  }
}

// 11. Creating & Displaying Student Objects
console.log("\n=== 6-11. Classes, Inheritance, Interfaces & Objects ===");
const students: Student[] = [
  new Student(1, "Aarav Sharma", "CSE", "aarav@wtn.edu", 88.5),
  new Student(2, "Priya Nair", "ECE", "priya@wtn.edu", 94.0),
  new Student(3, "Rohan Verma", "IT", "rohan@wtn.edu", 35.0),
  new GraduateStudent(4, "Ananya Gupta", "CSE", "ananya@wtn.edu", 96.0, "Microservices Student Portal"),
];

for (const s of students) {
  console.log(s.displayInfo());
}
