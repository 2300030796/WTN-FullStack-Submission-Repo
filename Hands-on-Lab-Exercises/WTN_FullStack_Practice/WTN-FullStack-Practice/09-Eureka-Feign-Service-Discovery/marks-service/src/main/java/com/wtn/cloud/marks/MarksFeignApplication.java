package com.wtn.cloud.marks;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class MarksFeignApplication {
    public static void main(String[] args) {
        SpringApplication.run(MarksFeignApplication.class, args);
    }
}

@FeignClient(name = "STUDENT-SERVICE")
interface StudentClient {
    @GetMapping("/students/{id}")
    Map<String, Object> getStudent(@PathVariable("id") Long id);
}

@FeignClient(name = "COURSE-SERVICE")
interface CourseClient {
    @GetMapping("/courses/{id}")
    Map<String, Object> getCourse(@PathVariable("id") Long id);
}

@Entity
@Table(name = "marks")
class Mark {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mark_id")
    private Long markId;
    @Column(name = "student_id")
    private Long studentId;
    @Column(name = "course_id")
    private Long courseId;
    private Double score;
    private String grade;
    @Column(name = "exam_type")
    private String examType;

    public Mark() {}
    public Long getMarkId() { return markId; }
    public Long getStudentId() { return studentId; }
    public Long getCourseId() { return courseId; }
    public Double getScore() { return score; }
    public String getGrade() { return grade; }
    public String getExamType() { return examType; }
}

interface MarkRepo extends JpaRepository<Mark, Long> {
    List<Mark> findByStudentId(Long studentId);
}

@RestController
@RequestMapping("/marks")
@CrossOrigin(origins = "*")
class MarksController {
    private final MarkRepo repo;
    private final StudentClient studentClient;
    private final CourseClient courseClient;

    MarksController(MarkRepo repo, StudentClient studentClient, CourseClient courseClient) {
        this.repo = repo;
        this.studentClient = studentClient;
        this.courseClient = courseClient;
    }

    @GetMapping public List<Mark> all() { return repo.findAll(); }

    // OpenFeign + LoadBalancer aggregated student report card
    @GetMapping("/report/{studentId}")
    public Map<String, Object> getReport(@PathVariable Long studentId) {
        Map<String, Object> student = studentClient.getStudent(studentId);
        List<Mark> marks = repo.findByStudentId(studentId);
        List<Map<String, Object>> details = new ArrayList<>();
        for (Mark m : marks) {
            Map<String, Object> course = courseClient.getCourse(m.getCourseId());
            details.add(Map.of("mark", m, "course", course));
        }
        return Map.of("student", student, "results", details);
    }
}
