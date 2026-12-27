package com.wtn.advjpa.repository;

import com.wtn.advjpa.entity.Course;
import com.wtn.advjpa.entity.Department;
import com.wtn.advjpa.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // Pagination + Filtering by Department
    Page<Student> findByDepartment_NameIgnoreCase(String departmentName, Pageable pageable);

    // JPQL: Top scorers above threshold sorted by marks DESC
    @Query("SELECT s FROM Student s WHERE s.marks >= :minMarks ORDER BY s.marks DESC")
    List<Student> findTopScorers(@Param("minMarks") Double minMarks);

    // JPQL: Search by city via One-to-One Address join
    @Query("SELECT s FROM Student s WHERE LOWER(s.address.city) = LOWER(:city)")
    List<Student> findByCity(@Param("city") String city);

    // JPQL: Find students enrolled in a course code via Many-to-Many join
    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.courseCode = :code")
    List<Student> findByCourseCode(@Param("code") String code);

    // JPQL: Department-wise average marks aggregation
    @Query("SELECT s.department.name, COUNT(s), AVG(s.marks) FROM Student s GROUP BY s.department.name")
    List<Object[]> getDepartmentSummary();
}
