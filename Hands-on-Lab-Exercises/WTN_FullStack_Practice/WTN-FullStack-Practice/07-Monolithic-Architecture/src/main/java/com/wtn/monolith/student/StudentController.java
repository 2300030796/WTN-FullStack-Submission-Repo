package com.wtn.monolith.student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

interface StudentRepository extends JpaRepository<Student, Long> {}

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {
    private final StudentRepository repo;
    public StudentController(StudentRepository repo) { this.repo = repo; }
    @GetMapping public List<Student> all() { return repo.findAll(); }
    @GetMapping("/{id}") public Student byId(@PathVariable Long id) { return repo.findById(id).orElseThrow(); }
    @PostMapping public Student create(@RequestBody Student s) { return repo.save(s); }
}
