package com.wtn.monolith.course;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

interface CourseRepository extends JpaRepository<Course, Long> {}

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "*")
public class CourseController {
    private final CourseRepository repo;
    public CourseController(CourseRepository repo) { this.repo = repo; }
    @GetMapping public List<Course> all() { return repo.findAll(); }
    @PostMapping public Course create(@RequestBody Course c) { return repo.save(c); }
}
