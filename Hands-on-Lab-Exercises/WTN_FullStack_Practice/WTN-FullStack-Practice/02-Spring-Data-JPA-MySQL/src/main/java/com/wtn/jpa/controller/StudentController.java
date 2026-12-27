package com.wtn.jpa.controller;

import com.wtn.jpa.entity.Student;
import com.wtn.jpa.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "*")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.save(student));
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return studentService.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Student not found: " + id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Student updated) {
        return studentService.findById(id).map(existing -> {
            existing.setStudentName(updated.getStudentName());
            existing.setDepartment(updated.getDepartment());
            existing.setEmail(updated.getEmail());
            existing.setMarks(updated.getMarks());
            return ResponseEntity.ok(studentService.save(existing));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteById(@PathVariable Long id) {
        studentService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Deleted student with id " + id));
    }

    @GetMapping("/department/{dept}")
    public List<Student> getByDepartment(@PathVariable String dept) {
        return studentService.findByDepartment(dept);
    }

    @GetMapping("/name/{name}")
    public List<Student> getByName(@PathVariable String name) {
        return studentService.findByStudentName(name);
    }

    @GetMapping("/marks-above/{marks}")
    public List<Student> getByMarksGreaterThan(@PathVariable Double marks) {
        return studentService.findByMarksGreaterThan(marks);
    }
}
