package com.wtn.genai;

/**
 * GenAI Exercise Task 3: Debugging a buggy StudentService class.
 * Shows the original bugs found via AI-assisted review and the corrected logic.
 */
public class BuggyVsFixedStudentService {

    // BUGGY VERSION (for reference):
    // 1. Fails with NullPointerException when marks is null
    // 2. Boundary error: marks > 90 misses exact score 90
    // 3. Uses == instead of .equals() for String comparison
    public static String calculateGradeBuggy(Double marks, String dept) {
        if (dept == "CSE" && marks > 90) return "A+";
        if (marks > 80) return "A";
        return "B";
    }

    // FIXED VERSION:
    public static String calculateGradeFixed(Double marks, String dept) {
        if (marks == null || marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
        String normalizedDept = dept == null ? "" : dept.trim().toUpperCase();
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return normalizedDept.equals("CSE") ? "B+" : "B";
        if (marks >= 60) return "C";
        if (marks >= 40) return "D";
        return "F";
    }

    public static void main(String[] args) {
        System.out.println("Fixed grade for (90.0, CSE): " + calculateGradeFixed(90.0, "CSE"));
        System.out.println("Fixed grade for (75.0, cse): " + calculateGradeFixed(75.0, "cse"));
        System.out.println("Fixed grade for (82.5, ECE): " + calculateGradeFixed(82.5, "ECE"));
        try {
            calculateGradeFixed(null, "CSE");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught null marks cleanly: " + e.getMessage());
        }
    }
}
