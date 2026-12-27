package com.wtn.genai;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * GenAI Task 6: Minimal Study Task Tracker REST Controller (generated & refined via GenAI workflow).
 */
@RestController
@RequestMapping("/api/study-tasks")
public class TaskNoteController {
    public record StudyTask(Long id, String title, String topic, boolean completed) {}

    private final Map<Long, StudyTask> tasks = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    @GetMapping
    public Collection<StudyTask> getAll() {
        return tasks.values();
    }

    @PostMapping
    public StudyTask create(@RequestBody StudyTask input) {
        long id = seq.incrementAndGet();
        StudyTask task = new StudyTask(id, input.title(), input.topic(), input.completed());
        tasks.put(id, task);
        return task;
    }

    @PutMapping("/{id}/toggle")
    public StudyTask toggle(@PathVariable Long id) {
        StudyTask current = tasks.get(id);
        if (current == null) throw new NoSuchElementException("Task not found: " + id);
        StudyTask updated = new StudyTask(id, current.title(), current.topic(), !current.completed());
        tasks.put(id, updated);
        return updated;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        tasks.remove(id);
        return Map.of("deleted", id);
    }
}
