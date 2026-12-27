package com.wtn.ms.marks;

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
public class MarksServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MarksServiceApplication.class, args);
    }
}

@Entity
@Table(name = "marks")
class Mark {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mark_id")
    private Long markId;
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    @Column(nullable = false)
    private Double score;
    @Column(nullable = false)
    private String grade;
    @Column(name = "exam_type")
    private String examType = "FINAL";

    public Mark() {}
    public Long getMarkId() { return markId; }
    public void setMarkId(Long markId) { this.markId = markId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Double getScore() { return score; }
    public void setScore(Double score) {
        this.score = score;
        if (score != null) {
            this.grade = score >= 90 ? "A+" : score >= 80 ? "A" : score >= 70 ? "B+" : score >= 60 ? "B" : score >= 50 ? "C" : "F";
        }
    }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }
}

interface MarkRepository extends JpaRepository<Mark, Long> {
    List<Mark> findByStudentId(Long studentId);
    List<Mark> findByCourseId(Long courseId);
}

@RestController
@RequestMapping("/marks")
@CrossOrigin(origins = "*")
class MarksController {
    private final MarkRepository repo;
    MarksController(MarkRepository repo) { this.repo = repo; }

    @GetMapping public List<Mark> all() { return repo.findAll(); }
    @GetMapping("/student/{studentId}") public List<Mark> byStudent(@PathVariable Long studentId) { return repo.findByStudentId(studentId); }
    @GetMapping("/course/{courseId}") public List<Mark> byCourse(@PathVariable Long courseId) { return repo.findByCourseId(courseId); }

    @PostMapping
    public ResponseEntity<Mark> create(@RequestBody Mark m) {
        m.setMarkId(null);
        m.setScore(m.getScore()); // compute grade
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(m));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("deleted", id));
    }
}
