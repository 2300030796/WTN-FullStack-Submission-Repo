package com.wtn.kafka.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@SpringBootApplication
public class StudentProducerApplication {
    public static final String TOPIC = "student-events";

    public static void main(String[] args) {
        SpringApplication.run(StudentProducerApplication.class, args);
    }

    @Bean
    public NewTopic studentEventsTopic() {
        return TopicBuilder.name(TOPIC).partitions(1).replicas(1).build();
    }
}

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
class StudentEventProducerController {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    StudentEventProducerController(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping("/register")
    public Map<String, Object> registerStudent(@RequestBody Map<String, Object> student) throws Exception {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("eventType", "STUDENT_REGISTERED");
        event.put("studentId", student.getOrDefault("studentId", System.currentTimeMillis()));
        event.put("studentName", student.get("studentName"));
        event.put("department", student.get("department"));
        event.put("email", student.get("email"));
        event.put("timestamp", LocalDateTime.now().toString());

        String payload = objectMapper.writeValueAsString(event);
        kafkaTemplate.send(StudentProducerApplication.TOPIC, String.valueOf(event.get("studentId")), payload);
        System.out.println("[KAFKA PRODUCER] Published to student-events: " + payload);

        return Map.of("status", "PUBLISHED", "topic", StudentProducerApplication.TOPIC, "event", event);
    }
}
