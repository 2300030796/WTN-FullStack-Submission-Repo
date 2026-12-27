package com.wtn.monolith.marks;

import jakarta.persistence.*;

@Entity
@Table(name = "mono_marks")
public class Mark {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long studentId;
    private Long courseId;
    private Double score;
    private String grade;

    public Mark() {}
    public Mark(Long studentId, Long courseId, Double score) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.score = score;
        this.grade = score >= 90 ? "A+" : score >= 80 ? "A" : score >= 70 ? "B" : score >= 60 ? "C" : "D";
    }
    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Double getScore() { return score; }
    public void setScore(Double score) {
        this.score = score;
        this.grade = score >= 90 ? "A+" : score >= 80 ? "A" : score >= 70 ? "B" : score >= 60 ? "C" : "D";
    }
    public String getGrade() { return grade; }
}
