package com.wtn.swagger.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "students")
@Schema(description = "Student entity representing a registered learner")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    @Schema(description = "Auto-generated unique student ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long studentId;

    @NotBlank(message = "Student name is required")
    @Column(name = "student_name", nullable = false)
    @Schema(description = "Full name of the student", example = "Aarav Sharma")
    private String studentName;

    @NotBlank(message = "Department is required")
    @Schema(description = "Academic department code", example = "CSE")
    private String department;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Column(unique = true)
    @Schema(description = "Unique student email address", example = "aarav.sharma@wtn.edu")
    private String email;

    @NotNull(message = "Marks are required")
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    @Schema(description = "Student marks between 0 and 100", example = "88.5")
    private Double marks;

    public Student() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }
}
