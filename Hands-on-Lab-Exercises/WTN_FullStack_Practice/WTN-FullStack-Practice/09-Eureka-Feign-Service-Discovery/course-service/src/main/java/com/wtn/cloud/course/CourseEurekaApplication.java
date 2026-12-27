package com.wtn.cloud.course;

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
public class CourseEurekaApplication {
    public static void main(String[] args) {
        SpringApplication.run(CourseEurekaApplication.class, args);
    }
}

@Entity
@Table(name = "courses")
class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Long courseId;
    @Column(name = "course_code")
    private String courseCode;
    @Column(name = "course_name")
    private String courseName;
    private int credits;
    private String instructor;
    public Course() {}
    public Long getCourseId() { return courseId; }
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public int getCredits() { return credits; }
    public String getInstructor() { return instructor; }
}

interface CourseRepo extends JpaRepository<Course, Long> {}

@RestController
@RequestMapping("/courses")
@CrossOrigin(origins = "*")
class CourseController {
    private final CourseRepo repo;
    @Value("${server.port}") private String port;
    CourseController(CourseRepo repo) { this.repo = repo; }

    @GetMapping public List<Course> all() { return repo.findAll(); }
    @GetMapping("/{id}") public Course byId(@PathVariable Long id) { return repo.findById(id).orElseThrow(); }
    @GetMapping("/info") public Map<String, String> info() {
        return Map.of("service", "COURSE-SERVICE", "port", port);
    }
}
