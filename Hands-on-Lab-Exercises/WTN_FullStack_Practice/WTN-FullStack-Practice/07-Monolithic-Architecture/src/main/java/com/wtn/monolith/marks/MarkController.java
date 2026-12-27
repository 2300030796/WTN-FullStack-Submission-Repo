package com.wtn.monolith.marks;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

interface MarkRepository extends JpaRepository<Mark, Long> {
    List<Mark> findByStudentId(Long studentId);
}

@RestController
@RequestMapping("/api/marks")
@CrossOrigin(origins = "*")
public class MarkController {
    private final MarkRepository repo;
    public MarkController(MarkRepository repo) { this.repo = repo; }
    @GetMapping public List<Mark> all() { return repo.findAll(); }
    @GetMapping("/student/{studentId}") public List<Mark> byStudent(@PathVariable Long studentId) { return repo.findByStudentId(studentId); }
    @PostMapping public Mark create(@RequestBody Mark m) { return repo.save(new Mark(m.getStudentId(), m.getCourseId(), m.getScore())); }
}
