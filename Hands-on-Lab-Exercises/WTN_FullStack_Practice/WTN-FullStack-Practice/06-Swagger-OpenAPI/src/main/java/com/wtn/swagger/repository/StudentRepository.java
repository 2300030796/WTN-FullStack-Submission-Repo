package com.wtn.swagger.repository;

import com.wtn.swagger.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByStudentNameContainingIgnoreCaseOrDepartmentContainingIgnoreCase(String name, String dept);
}
