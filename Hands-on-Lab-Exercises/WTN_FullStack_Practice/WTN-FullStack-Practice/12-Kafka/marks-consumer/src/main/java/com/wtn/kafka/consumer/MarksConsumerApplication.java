package com.wtn.kafka.consumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@SpringBootApplication
public class MarksConsumerApplication {
    public static void main(String[] args) {
        SpringApplication.run(MarksConsumerApplication.class, args);
    }
}

@Service
class StudentEventConsumer {
    private final List<Map<String, Object>> consumedEvents = new CopyOnWriteArrayList<>();

    @KafkaListener(topics = "student-events", groupId = "marks-service-group")
    public void consume(String message) {
        System.out.println("[KAFKA CONSUMER - MARKS SERVICE] Received: " + message);
        consumedEvents.add(Map.of(
                "receivedAt", LocalDateTime.now().toString(),
                "action", "Initialized empty marks profile for newly registered student",
                "payload", message
        ));
    }

    public List<Map<String, Object>> getConsumedEvents() {
        return consumedEvents;
    }
}

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
class EventInspectionController {
    private final StudentEventConsumer consumer;
    EventInspectionController(StudentEventConsumer consumer) { this.consumer = consumer; }

    @GetMapping
    public Map<String, Object> list() {
        List<Map<String, Object>> events = consumer.getConsumedEvents();
        return Map.of("count", events.size(), "events", events);
    }
}
