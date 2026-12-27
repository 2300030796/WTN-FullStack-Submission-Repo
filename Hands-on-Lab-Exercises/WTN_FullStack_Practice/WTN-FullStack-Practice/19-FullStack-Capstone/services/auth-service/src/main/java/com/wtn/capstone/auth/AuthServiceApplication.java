package com.wtn.capstone.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.*;

@SpringBootApplication
@EnableDiscoveryClient
public class AuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    CommandLineRunner seedUsers(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByUsername("admin").isEmpty()) {
                repo.save(new AppUser("admin", "admin@wtn.edu", encoder.encode("admin123"), "WTN Administrator", "ADMIN"));
            }
            if (repo.findByUsername("faculty").isEmpty()) {
                repo.save(new AppUser("faculty", "faculty@wtn.edu", encoder.encode("faculty123"), "Dr. Rajesh Kumar", "FACULTY"));
            }
            if (repo.findByUsername("student").isEmpty()) {
                repo.save(new AppUser("student", "student@wtn.edu", encoder.encode("student123"), "Aarav Sharma", "STUDENT"));
            }
        };
    }
}

@Configuration
class SecurityConfig {
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }
}

@Entity
@Table(name = "users")
class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(name = "full_name", nullable = false)
    private String fullName;
    @Column(nullable = false)
    private String role; // ADMIN, FACULTY, STUDENT

    public AppUser() {}
    public AppUser(String username, String email, String password, String fullName, String role) {
        this.username = username; this.email = email; this.password = password; this.fullName = fullName; this.role = role;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
}

interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    boolean existsByUsernameOrEmail(String username, String email);
}

@Component
class JwtTokenProvider {
    private final Key key;
    private final long expirationMs;

    JwtTokenProvider(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(AppUser user) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("role", user.getRole())
                .claim("fullName", user.getFullName())
                .claim("email", user.getEmail())
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expirationMs))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
    }
}

@RestController
@RequestMapping("/auth")
class AuthController {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtTokenProvider jwt;

    AuthController(UserRepository repo, PasswordEncoder encoder, JwtTokenProvider jwt) {
        this.repo = repo; this.encoder = encoder; this.jwt = jwt;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        String username = req.getOrDefault("username", "").trim();
        String password = req.getOrDefault("password", "");
        Optional<AppUser> userOpt = repo.findByUsername(username);
        if (userOpt.isEmpty() || !encoder.matches(password, userOpt.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid username or password"));
        }
        AppUser user = userOpt.get();
        String token = jwt.generateToken(user);
        return ResponseEntity.ok(Map.of(
                "token", token,
                "username", user.getUsername(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "role", user.getRole()
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        String username = req.getOrDefault("username", "").trim();
        String email = req.getOrDefault("email", "").trim();
        String password = req.getOrDefault("password", "");
        String fullName = req.getOrDefault("fullName", username).trim();
        // Self-registration defaults to STUDENT role for security
        if (username.isBlank() || email.isBlank() || password.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "Valid username, email, and password (6+ chars) required"));
        }
        if (repo.existsByUsernameOrEmail(username, email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Username or email already registered"));
        }
        AppUser saved = repo.save(new AppUser(username, email, encoder.encode(password), fullName, "STUDENT"));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "token", jwt.generateToken(saved),
                "username", saved.getUsername(),
                "fullName", saved.getFullName(),
                "email", saved.getEmail(),
                "role", saved.getRole()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = "Authorization", required = false) String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Missing Bearer token"));
        }
        try {
            Claims claims = jwt.parseToken(header.substring(7));
            return ResponseEntity.ok(Map.of(
                    "username", claims.getSubject(),
                    "role", claims.get("role"),
                    "fullName", claims.get("fullName"),
                    "email", claims.get("email")
            ));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid or expired token"));
        }
    }
}
