package com.nibm.mothercare.controller;

import com.nibm.mothercare.entity.ExercisePlan;
import com.nibm.mothercare.repository.ExercisePlanRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exercise-plans")
@CrossOrigin(origins = "*")
public class ExercisePlanController {

    private final ExercisePlanRepository repository;

    public ExercisePlanController(ExercisePlanRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<List<ExercisePlan>> getAll() {
        return ResponseEntity.ok(repository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExercisePlan> getById(@PathVariable Integer id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ExercisePlan> create(@RequestBody ExercisePlan plan) {
        if (plan.getCreatedAt() == null || plan.getCreatedAt().isEmpty()) {
            plan.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        if (plan.getAdminId() == null) {
            plan.setAdminId(1);
        }
        return ResponseEntity.ok(repository.save(plan));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExercisePlan> update(@PathVariable Integer id, @RequestBody ExercisePlan update) {
        return repository.findById(id).map(existing -> {
            existing.setTitle(update.getTitle());
            existing.setDescription(update.getDescription());
            existing.setImageUrl(update.getImageUrl());
            return ResponseEntity.ok(repository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        repository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Exercise plan deleted"));
    }
}
