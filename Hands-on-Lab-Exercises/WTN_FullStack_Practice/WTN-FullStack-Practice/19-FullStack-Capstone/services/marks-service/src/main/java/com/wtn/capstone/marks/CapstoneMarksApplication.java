package com.wtn.capstone.marks;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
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
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@SpringBootApplication
@EnableDiscoveryClient
public class CapstoneMarksApplication {
    public static void main(String[] args) {
        SpringApplication.run(CapstoneMarksApplication.class, args);
    }

    @Bean
    RestTemplate restTemplate() { return new RestTemplate(); }

    @Bean
    CommandLineRunner seed(MarkRepo repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.saveAll(List.of(
                        new Mark(1L, 1L, 91.0, "SEM-6"),
                        new Mark(1L, 2L, 86.0, "SEM-6"),
                        new Mark(2L, 1L, 94.0, "SEM-6"),
                        new Mark(3L, 2L, 78.0, "SEM-6")
                ));
            }
        };
    }
}

@Configuration
class MarksSecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, @Value("${app.jwt.secret}") String secret) throws Exception {
        Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/marks/**").hasAnyRole("ADMIN", "FACULTY", "STUDENT")
                        .requestMatchers(HttpMethod.POST, "/marks/**").hasAnyRole("ADMIN", "FACULTY")
                        .requestMatchers(HttpMethod.DELETE, "/marks/**").hasRole("ADMIN")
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
@Table(name = "marks")
class Mark {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mark_id")
    private Long markId;
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    private Double score;
    private String grade;
    private String semester;

    public Mark() {}
    public Mark(Long studentId, Long courseId, Double score, String semester) {
        this.studentId = studentId; this.courseId = courseId; setScore(score); this.semester = semester;
    }
    public Long getMarkId() { return markId; }
    public void setMarkId(Long markId) { this.markId = markId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Double getScore() { return score; }
    public void setScore(Double score) {
        this.score = score;
        if (score != null) {
            this.grade = score >= 90 ? "A+" : score >= 80 ? "A" : score >= 70 ? "B+" : score >= 60 ? "B" : score >= 40 ? "C" : "F";
        }
    }
    public String getGrade() { return grade; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
}

interface MarkRepo extends JpaRepository<Mark, Long> {}

@Service
class NotificationConsumer {
    private final List<Map<String, Object>> notifications = new CopyOnWriteArrayList<>();

    @KafkaListener(topics = "student-events", groupId = "capstone-marks-group")
    public void onStudentRegistered(String payload) {
        notifications.add(Map.of("receivedAt", LocalDateTime.now().toString(), "event", payload));
    }

    public List<Map<String, Object>> getNotifications() { return notifications; }
}

@Service
class CourseFallbackClient {
    private final RestTemplate restTemplate;
    CourseFallbackClient(RestTemplate restTemplate) { this.restTemplate = restTemplate; }

    @CircuitBreaker(name = "capstoneCourseCB", fallbackMethod = "courseFallback")
    public Object fetchCourseSummary(Long id) {
        return restTemplate.getForObject("http://localhost:9082/courses/" + id, Object.class);
    }

    public Object courseFallback(Long id, Throwable ex) {
        return Map.of("fallback", true, "courseId", id, "message", "Course service unavailable (Resilience4J fallback)");
    }
}

@RestController
@RequestMapping("/marks")
class MarksController {
    private final MarkRepo repo;
    private final NotificationConsumer notifications;
    private final CourseFallbackClient courseClient;

    MarksController(MarkRepo repo, NotificationConsumer notifications, CourseFallbackClient courseClient) {
        this.repo = repo; this.notifications = notifications; this.courseClient = courseClient;
    }

    @GetMapping public List<Mark> all() { return repo.findAll(); }

    @GetMapping("/notifications")
    public List<Map<String, Object>> getNotifications() { return notifications.getNotifications(); }

    @GetMapping("/course-check/{courseId}")
    public Object checkCourse(@PathVariable Long courseId) { return courseClient.fetchCourseSummary(courseId); }

    @PostMapping
    public ResponseEntity<Mark> create(@RequestBody Mark m) {
        m.setMarkId(null); m.setScore(m.getScore());
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(m));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        repo.deleteById(id); return ResponseEntity.ok(Map.of("deleted", id));
    }
}
