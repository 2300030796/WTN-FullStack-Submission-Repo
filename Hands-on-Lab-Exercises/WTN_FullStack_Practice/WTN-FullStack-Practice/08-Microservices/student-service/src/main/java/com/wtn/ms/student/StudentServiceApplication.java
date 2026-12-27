package com.wtn.ms.student;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class StudentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentServiceApplication.class, args);
    }
}

@Entity
@Table(name = "students")
class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;
    @Column(name = "student_name", nullable = false)
    private String studentName;
    @Column(nullable = false)
    private String department;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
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

interface StudentRepository extends JpaRepository<Student, Long> {}

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "*")
class StudentController {
    private final StudentRepository repo;
    StudentController(StudentRepository repo) { this.repo = repo; }

    @GetMapping public List<Student> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<?> byId(@PathVariable Long id) {
        return repo.findById(id).<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found: " + id)));
    }

    @PostMapping
    public ResponseEntity<Student> create(@RequestBody Student s) {
        s.setStudentId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(s));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Student updated) {
        return repo.findById(id).map(e -> {
            e.setStudentName(updated.getStudentName());
            e.setDepartment(updated.getDepartment());
            e.setEmail(updated.getEmail());
            e.setMarks(updated.getMarks());
            return ResponseEntity.ok(repo.save(e));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("deleted", id));
    }
}
