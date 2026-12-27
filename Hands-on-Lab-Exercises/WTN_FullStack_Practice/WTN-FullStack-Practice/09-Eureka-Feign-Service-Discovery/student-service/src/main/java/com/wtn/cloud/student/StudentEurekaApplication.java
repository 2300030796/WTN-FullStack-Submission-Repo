package com.wtn.cloud.student;

import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@SpringBootApplication
@EnableDiscoveryClient
public class StudentEurekaApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentEurekaApplication.class, args);
    }
}

@Entity
@Table(name = "students")
class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;
    @Column(name = "student_name")
    private String studentName;
    private String department;
    private String email;
    private Double marks;
    public Student() {}
    public Long getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }
}

interface StudentRepo extends JpaRepository<Student, Long> {}

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "*")
class StudentController {
    private final StudentRepo repo;
    @Value("${server.port}") private String port;
    StudentController(StudentRepo repo) { this.repo = repo; }

    @GetMapping public List<Student> all() { return repo.findAll(); }
    @GetMapping("/{id}") public Student byId(@PathVariable Long id) { return repo.findById(id).orElseThrow(); }
    @PostMapping public Student create(@RequestBody Student s) { return repo.save(s); }
    @GetMapping("/info") public Map<String, String> info() {
        return Map.of("service", "STUDENT-SERVICE", "port", port);
    }
}
