package com.wtn.validation.service;

import com.wtn.validation.entity.Student;
import com.wtn.validation.exception.DuplicateStudentException;
import com.wtn.validation.exception.InvalidMarksException;
import com.wtn.validation.exception.StudentNotFoundException;
import com.wtn.validation.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepository repo;

    public StudentService(StudentRepository repo) {
        this.repo = repo;
    }

    public List<Student> getAllStudents() {
        return repo.findAll();
    }

    public Student getStudentById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
    }

    public Student createStudent(Student student) {
        if (repo.existsByEmail(student.getEmail())) {
            throw new DuplicateStudentException("Student already exists with email: " + student.getEmail());
        }
        validateMarks(student.getMarks());
        return repo.save(student);
    }

    public Student updateMarks(Long id, Double marks) {
        validateMarks(marks);
        Student existing = getStudentById(id);
        existing.setMarks(marks);
        return repo.save(existing);
    }

    public void deleteStudent(Long id) {
        Student existing = getStudentById(id);
        repo.delete(existing);
    }

    private void validateMarks(Double marks) {
        if (marks == null || marks < 0 || marks > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100. Received: " + marks);
        }
    }
}
