package com.wtn.advjpa.config;

import com.wtn.advjpa.entity.Address;
import com.wtn.advjpa.entity.Course;
import com.wtn.advjpa.entity.Department;
import com.wtn.advjpa.entity.Student;
import com.wtn.advjpa.repository.CourseRepository;
import com.wtn.advjpa.repository.DepartmentRepository;
import com.wtn.advjpa.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataLoader implements CommandLineRunner {
    private final DepartmentRepository deptRepo;
    private final CourseRepository courseRepo;
    private final StudentRepository studentRepo;

    public DataLoader(DepartmentRepository deptRepo, CourseRepository courseRepo, StudentRepository studentRepo) {
        this.deptRepo = deptRepo;
        this.courseRepo = courseRepo;
        this.studentRepo = studentRepo;
    }

    @Override
    public void run(String... args) {
        if (studentRepo.count() > 0) return;

        Department cse = deptRepo.save(new Department("CSE", "Dr. Rajesh Kumar"));
        Department ece = deptRepo.save(new Department("ECE", "Dr. Lakshmi Narayanan"));
        Department it = deptRepo.save(new Department("IT", "Prof. Kavitha Rao"));

        Course c1 = courseRepo.save(new Course("CS301", "Spring Boot", 4));
        Course c2 = courseRepo.save(new Course("CS302", "React & TypeScript", 3));
        Course c3 = courseRepo.save(new Course("CS303", "Microservices & Cloud", 4));

        Student s1 = new Student("Aarav Sharma", "aarav@wtn.edu", 88.5, new Address("12 MG Road", "Bengaluru", "KA", "560001"), cse);
        s1.setCourses(Set.of(c1, c3));
        Student s2 = new Student("Priya Nair", "priya@wtn.edu", 94.0, new Address("45 Anna Salai", "Chennai", "TN", "600002"), ece);
        s2.setCourses(Set.of(c1, c2));
        Student s3 = new Student("Rohan Verma", "rohan@wtn.edu", 76.0, new Address("8 FC Road", "Pune", "MH", "411004"), cse);
        s3.setCourses(Set.of(c2));
        Student s4 = new Student("Sneha Reddy", "sneha@wtn.edu", 85.0, new Address("22 Banjara Hills", "Hyderabad", "TS", "500034"), it);
        s4.setCourses(Set.of(c1, c2, c3));
        Student s5 = new Student("Karthik Iyer", "karthik@wtn.edu", 69.5, new Address("15 Indiranagar", "Bengaluru", "KA", "560038"), ece);
        s5.setCourses(Set.of(c3));
        Student s6 = new Student("Ananya Gupta", "ananya@wtn.edu", 96.0, new Address("90 Park Street", "Kolkata", "WB", "700016"), cse);
        s6.setCourses(Set.of(c1, c2, c3));

        studentRepo.saveAll(Set.of(s1, s2, s3, s4, s5, s6));
    }
}
