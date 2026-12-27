package com.wtn.validation.controller;

import com.wtn.validation.entity.Student;
import com.wtn.validation.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "*")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Student> getAll() {
        return service.getAllStudents();
    }

    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return service.getStudentById(id);
    }

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createStudent(student));
    }

    // Triggers custom InvalidMarksException directly (bypasses @Valid DTO) when marks < 0 or > 100
    @PatchMapping("/{id}/marks")
    public Student updateMarks(@PathVariable Long id, @RequestParam Double marks) {
        return service.updateMarks(id, marks);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        service.deleteStudent(id);
        return Map.of("message", "Student deleted", "studentId", id);
    }
}
