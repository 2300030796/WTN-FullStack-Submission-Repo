package com.wtn.capstone.course;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.*;

@SpringBootApplication
@EnableDiscoveryClient
public class CapstoneCourseApplication {
    public static void main(String[] args) {
        SpringApplication.run(CapstoneCourseApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(CourseRepo repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.saveAll(List.of(
                        new Course("CS301", "Spring Boot & Microservices", 4, "CSE", "Dr. Rajesh Kumar"),
                        new Course("CS302", "React & TypeScript", 3, "CSE", "Prof. Divya Menon"),
                        new Course("EC301", "Cloud & Apache Kafka", 3, "ECE", "Prof. Kavitha Rao")
                ));
            }
        };
    }
}

@Configuration
class CourseSecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, @Value("${app.jwt.secret}") String secret) throws Exception {
        Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/courses/**").hasAnyRole("ADMIN", "FACULTY", "STUDENT")
                        .requestMatchers(HttpMethod.POST, "/courses/**").hasAnyRole("ADMIN", "FACULTY")
                        .requestMatchers(HttpMethod.DELETE, "/courses/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                            throws ServletException, IOException {
                        String header = req.getHeader("Authorization");
                        if (header != null && header.startsWith("Bearer ")) {
                            try {
                                Claims claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(header.substring(7)).getBody();
                                String role = String.valueOf(claims.get("role"));
                                SecurityContextHolder.getContext().setAuthentication(
                                        new UsernamePasswordAuthenticationToken(claims.getSubject(), null,
                                                List.of(new SimpleGrantedAuthority("ROLE_" + role))));
                            } catch (Exception ignored) { SecurityContextHolder.clearContext(); }
                        }
                        chain.doFilter(req, res);
                    }
                }, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}

@Entity
@Table(name = "courses")
class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Long courseId;
    @Column(name = "course_code", unique = true, nullable = false)
    private String courseCode;
    @Column(name = "course_name", nullable = false)
    private String courseName;
    private int credits;
    private String department;
    private String instructor;

    public Course() {}
    public Course(String courseCode, String courseName, int credits, String department, String instructor) {
        this.courseCode = courseCode; this.courseName = courseName; this.credits = credits;
        this.department = department; this.instructor = instructor;
    }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
}

interface CourseRepo extends JpaRepository<Course, Long> {}

@RestController
@RequestMapping("/courses")
class CourseController {
    private final CourseRepo repo;
    CourseController(CourseRepo repo) { this.repo = repo; }
    @GetMapping public List<Course> all() { return repo.findAll(); }
    @GetMapping("/{id}") public ResponseEntity<?> byId(@PathVariable Long id) {
        return repo.findById(id).<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @PostMapping public ResponseEntity<Course> create(@RequestBody Course c) {
        c.setCourseId(null); return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(c));
    }
    @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable Long id) {
        repo.deleteById(id); return ResponseEntity.ok(Map.of("deleted", id));
    }
}
