package com.wtn.monolith.department;

import jakarta.persistence.*;

@Entity
@Table(name = "mono_departments")
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String code;
    private String name;
    private String hod;

    public Department() {}
    public Department(String code, String name, String hod) {
        this.code = code; this.name = name; this.hod = hod;
    }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getHod() { return hod; }
    public void setHod(String hod) { this.hod = hod; }
}
