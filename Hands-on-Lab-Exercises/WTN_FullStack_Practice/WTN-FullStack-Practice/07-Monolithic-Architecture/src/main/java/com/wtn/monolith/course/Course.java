package com.wtn.monolith.course;

import jakarta.persistence.*;

@Entity
@Table(name = "mono_courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String code;
    private String title;
    private int credits;
    private String departmentCode;

    public Course() {}
    public Course(String code, String title, int credits, String departmentCode) {
        this.code = code; this.title = title; this.credits = credits; this.departmentCode = departmentCode;
    }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }
}
