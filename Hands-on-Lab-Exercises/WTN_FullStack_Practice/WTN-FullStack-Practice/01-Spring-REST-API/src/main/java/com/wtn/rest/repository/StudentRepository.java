package com.wtn.rest.repository;

import com.wtn.rest.model.Student;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory repository for pure REST API fundamentals (Exercise 1).
 * Database persistence with Spring Data JPA & MySQL is introduced in Exercise 2.
 */
@Repository
public class StudentRepository {
    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public StudentRepository() {
        save(new Student(null, "Aarav Sharma", "CSE", "aarav.sharma@wtn.edu", 88.5));
        save(new Student(null, "Priya Nair", "ECE", "priya.nair@wtn.edu", 92.0));
        save(new Student(null, "Rohan Verma", "IT", "rohan.verma@wtn.edu", 76.5));
    }

    public List<Student> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Student save(Student student) {
        if (student.getStudentId() == null) {
            student.setStudentId(idGenerator.incrementAndGet());
        }
        store.put(student.getStudentId(), student);
        return student;
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    public void deleteById(Long id) {
        store.remove(id);
    }
}
