package com.wtn.monolith.department;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

interface DepartmentRepository extends JpaRepository<Department, Long> {}

@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "*")
public class DepartmentController {
    private final DepartmentRepository repo;
    public DepartmentController(DepartmentRepository repo) { this.repo = repo; }
    @GetMapping public List<Department> all() { return repo.findAll(); }
    @PostMapping public Department create(@RequestBody Department d) { return repo.save(d); }
}
