package com.wtn.capstone.student;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.kafka.core.KafkaTemplate;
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
import java.time.LocalDate;
import java.util.*;

@SpringBootApplication
@EnableDiscoveryClient
public class CapstoneStudentApplication {
    public static void main(String[] args) {
        SpringApplication.run(CapstoneStudentApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(StudentRepo repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.saveAll(List.of(
                        new Student("Aarav Sharma", "CSE", "aarav@wtn.edu", 88.5),
                        new Student("Priya Nair", "ECE", "priya@wtn.edu", 92.0),
                        new Student("Rohan Verma", "IT", "rohan@wtn.edu", 78.0),
                        new Student("Ananya Gupta", "CSE", "ananya@wtn.edu", 95.0)
                ));
            }
        };
    }
}

@Configuration
class JwtSecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, @Value("${app.jwt.secret}") String secret) throws Exception {
        Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/students/**").hasAnyRole("ADMIN", "FACULTY", "STUDENT")
                        .requestMatchers(HttpMethod.POST, "/students/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/students/**").hasAnyRole("ADMIN", "FACULTY")
                        .requestMatchers(HttpMethod.DELETE, "/students/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(new JwtAuthFilter(key), UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}

class JwtAuthFilter extends OncePerRequestFilter {
    private final Key key;
    JwtAuthFilter(Key key) { this.key = key; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(header.substring(7)).getBody();
                String role = String.valueOf(claims.get("role"));
                var auth = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception ignored) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(req, res);
    }
}

@Entity
@Table(name = "students")
class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;
    @Column(name = "student_name", nullable = false)
    private String studentName;
    @Column(nullable = false)
    private String department;
    @Column(nullable = false, unique = true)
    private String email;
    private Double marks;
    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate = LocalDate.now();

    public Student() {}
    public Student(String studentName, String department, String email, Double marks) {
        this.studentName = studentName; this.department = department; this.email = email; this.marks = marks;
    }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
}

interface StudentRepo extends JpaRepository<Student, Long> {}

@RestController
@RequestMapping("/students")
class StudentController {
    private final StudentRepo repo;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper = new ObjectMapper();

    StudentController(StudentRepo repo, KafkaTemplate<String, String> kafka) {
        this.repo = repo; this.kafka = kafka;
    }

    @GetMapping public List<Student> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<?> byId(@PathVariable Long id) {
        return repo.findById(id).<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Not found")));
    }

    @PostMapping
    public ResponseEntity<Student> create(@RequestBody Student s) {
        s.setStudentId(null);
        Student saved = repo.save(s);
        try {
            String event = mapper.writeValueAsString(Map.of(
                    "eventType", "STUDENT_REGISTERED",
                    "studentId", saved.getStudentId(),
                    "studentName", saved.getStudentName(),
                    "department", saved.getDepartment()
            ));
            kafka.send("student-events", String.valueOf(saved.getStudentId()), event);
        } catch (Exception ex) {
            System.err.println("[WARN] Kafka publish skipped: " + ex.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Student updated) {
        return repo.findById(id).map(e -> {
            e.setStudentName(updated.getStudentName());
            e.setDepartment(updated.getDepartment());
            e.setEmail(updated.getEmail());
            e.setMarks(updated.getMarks());
            return ResponseEntity.ok(repo.save(e));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("deleted", id));
    }
}
