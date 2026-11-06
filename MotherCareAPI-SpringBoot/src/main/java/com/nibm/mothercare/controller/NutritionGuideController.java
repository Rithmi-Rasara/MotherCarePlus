package com.nibm.mothercare.controller;

import com.nibm.mothercare.entity.NutritionGuide;
import com.nibm.mothercare.repository.NutritionGuideRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nutrition-guides")
@CrossOrigin(origins = "*")
public class NutritionGuideController {

    private final NutritionGuideRepository repository;

    public NutritionGuideController(NutritionGuideRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<List<NutritionGuide>> getAll() {
        return ResponseEntity.ok(repository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NutritionGuide> getById(@PathVariable Integer id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<NutritionGuide> create(@RequestBody NutritionGuide guide) {
        if (guide.getCreatedAt() == null || guide.getCreatedAt().isEmpty()) {
            guide.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        if (guide.getAdminId() == null) {
            guide.setAdminId(1);
        }
        return ResponseEntity.ok(repository.save(guide));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NutritionGuide> update(@PathVariable Integer id, @RequestBody NutritionGuide update) {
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
        return ResponseEntity.ok(Map.of("success", true, "message", "Nutrition guide deleted"));
    }
}
