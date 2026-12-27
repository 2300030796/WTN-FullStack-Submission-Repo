package com.wtn.jpa.service;

import com.wtn.jpa.entity.Student;
import com.wtn.jpa.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student save(Student student) {
        return studentRepository.save(student);
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public Optional<Student> findById(Long id) {
        return studentRepository.findById(id);
    }

    public void deleteById(Long id) {
        studentRepository.deleteById(id);
    }

    public List<Student> findByDepartment(String department) {
        return studentRepository.findByDepartment(department);
    }

    public List<Student> findByStudentName(String name) {
        return studentRepository.findByStudentName(name);
    }

    public List<Student> findByMarksGreaterThan(Double marks) {
        return studentRepository.findByMarksGreaterThan(marks);
    }
}
