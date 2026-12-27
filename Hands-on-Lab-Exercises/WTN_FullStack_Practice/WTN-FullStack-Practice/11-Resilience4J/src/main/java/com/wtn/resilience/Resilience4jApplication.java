package com.wtn.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;

@SpringBootApplication
public class Resilience4jApplication {
    public static void main(String[] args) {
        SpringApplication.run(Resilience4jApplication.class, args);
    }

    @Bean
    RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

@Service
class CourseIntegrationService {
    private final RestTemplate restTemplate;
    private final String courseServiceUrl;

    CourseIntegrationService(RestTemplate restTemplate, @Value("${course-service.url}") String courseServiceUrl) {
        this.restTemplate = restTemplate;
        this.courseServiceUrl = courseServiceUrl;
    }

    @CircuitBreaker(name = "courseServiceCB", fallbackMethod = "courseFallback")
    public Object fetchCourseById(Long courseId) {
        return restTemplate.getForObject(courseServiceUrl + "/courses/" + courseId, Object.class);
    }

    public Object courseFallback(Long courseId, Throwable ex) {
        return Map.of(
                "fallback", true,
                "courseId", courseId,
                "courseName", "Fallback Course (Service Temporarily Unavailable)",
                "message", "Resilience4J CircuitBreaker triggered fallback",
                "reason", ex.getClass().getSimpleName() + ": " + ex.getMessage(),
                "timestamp", LocalDateTime.now().toString()
        );
    }
}

@RestController
@RequestMapping("/api/resilience")
@CrossOrigin(origins = "*")
class ResilienceController {
    private final CourseIntegrationService service;
    private final CircuitBreakerRegistry registry;

    ResilienceController(CourseIntegrationService service, CircuitBreakerRegistry registry) {
        this.service = service;
        this.registry = registry;
    }

    @GetMapping("/courses/{id}")
    public Map<String, Object> getCourse(@PathVariable Long id) {
        Object result = service.fetchCourseById(id);
        var cb = registry.circuitBreaker("courseServiceCB");
        return Map.of(
                "circuitBreakerState", cb.getState().name(),
                "failureRate", cb.getMetrics().getFailureRate(),
                "bufferedCalls", cb.getMetrics().getNumberOfBufferedCalls(),
                "data", result
        );
    }

    @GetMapping("/state")
    public Map<String, Object> getState() {
        var cb = registry.circuitBreaker("courseServiceCB");
        return Map.of(
                "name", cb.getName(),
                "state", cb.getState().name(),
                "failureRate", cb.getMetrics().getFailureRate(),
                "failedCalls", cb.getMetrics().getNumberOfFailedCalls(),
                "successfulCalls", cb.getMetrics().getNumberOfSuccessfulCalls(),
                "notPermittedCalls", cb.getMetrics().getNumberOfNotPermittedCalls()
        );
    }
}
