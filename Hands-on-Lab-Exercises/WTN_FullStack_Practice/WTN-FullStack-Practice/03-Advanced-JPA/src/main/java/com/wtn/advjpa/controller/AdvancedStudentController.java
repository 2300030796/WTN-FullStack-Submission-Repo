package com.wtn.advjpa.controller;

import com.wtn.advjpa.entity.Department;
import com.wtn.advjpa.entity.Student;
import com.wtn.advjpa.repository.DepartmentRepository;
import com.wtn.advjpa.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/adv-students")
@CrossOrigin(origins = "*")
public class AdvancedStudentController {
    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;

    public AdvancedStudentController(StudentRepository studentRepository, DepartmentRepository departmentRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
    }

    // Pagination + Sorting + Optional Department Filter
    @GetMapping
    public Page<Student> getStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(defaultValue = "studentName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String department
    ) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        if (department != null && !department.isBlank()) {
            return studentRepository.findByDepartment_NameIgnoreCase(department, pageable);
        }
        return studentRepository.findAll(pageable);
    }

    // JPQL Top Scorers
    @GetMapping("/top-scorers")
    public List<Student> getTopScorers(@RequestParam(defaultValue = "85") Double minMarks) {
        return studentRepository.findTopScorers(minMarks);
    }

    // JPQL by City (One-to-One Address join)
    @GetMapping("/city/{city}")
    public List<Student> getByCity(@PathVariable String city) {
        return studentRepository.findByCity(city);
    }

    // JPQL by Course Code (Many-to-Many join)
    @GetMapping("/course/{code}")
    public List<Student> getByCourse(@PathVariable String code) {
        return studentRepository.findByCourseCode(code);
    }

    // JPQL Aggregation Summary
    @GetMapping("/department-summary")
    public List<Map<String, Object>> getDepartmentSummary() {
        return studentRepository.getDepartmentSummary().stream()
                .map(row -> Map.<String, Object>of(
                        "department", row[0],
                        "studentCount", row[1],
                        "averageMarks", Math.round(((Double) row[2]) * 100.0) / 100.0
                )).toList();
    }

    @GetMapping("/departments")
    public List<Department> getDepartments() {
        return departmentRepository.findAll();
    }
}
