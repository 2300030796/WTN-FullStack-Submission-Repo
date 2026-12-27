package com.wtn.monolith.config;

import com.wtn.monolith.course.Course;
import com.wtn.monolith.department.Department;
import com.wtn.monolith.marks.Mark;
import com.wtn.monolith.student.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class MonolithDataLoader implements CommandLineRunner {
    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void run(String... args) {
        Long count = em.createQuery("SELECT COUNT(d) FROM Department d", Long.class).getSingleResult();
        if (count > 0) return;

        em.persist(new Department("CSE", "Computer Science & Engineering", "Dr. Rajesh Kumar"));
        em.persist(new Department("ECE", "Electronics & Communication", "Dr. Lakshmi Narayanan"));

        Student s1 = new Student("Aarav Sharma", "CSE", "aarav.mono@wtn.edu");
        Student s2 = new Student("Priya Nair", "ECE", "priya.mono@wtn.edu");
        em.persist(s1);
        em.persist(s2);

        Course c1 = new Course("CS301", "Spring Boot Fundamentals", 4, "CSE");
        Course c2 = new Course("CS302", "Frontend Frameworks", 3, "CSE");
        em.persist(c1);
        em.persist(c2);

        em.persist(new Mark(s1.getId(), c1.getId(), 91.0));
        em.persist(new Mark(s1.getId(), c2.getId(), 84.0));
        em.persist(new Mark(s2.getId(), c1.getId(), 88.0));
    }
}
