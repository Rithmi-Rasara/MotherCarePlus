package com.nibm.mothercare.controller;

import com.nibm.mothercare.entity.Feedback;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.repository.FeedbackRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "*")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;
    private final PregnantMotherRepository motherRepository;

    public FeedbackController(FeedbackRepository feedbackRepository,
                              PregnantMotherRepository motherRepository) {
        this.feedbackRepository = feedbackRepository;
        this.motherRepository = motherRepository;
    }

    public static class EnrichedFeedback {
        private Integer feedbackId;
        private Integer motherId;
        private String  motherName;
        private String  motherPhone;
        private Integer rating;
        private String  message;
        private String  createdAt;

        public Integer getFeedbackId() { return feedbackId; }
        public void setFeedbackId(Integer feedbackId) { this.feedbackId = feedbackId; }
        public Integer getMotherId() { return motherId; }
        public void setMotherId(Integer motherId) { this.motherId = motherId; }
        public String getMotherName() { return motherName; }
        public void setMotherName(String motherName) { this.motherName = motherName; }
        public String getMotherPhone() { return motherPhone; }
        public void setMotherPhone(String motherPhone) { this.motherPhone = motherPhone; }
        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }

    @GetMapping
    public ResponseEntity<List<EnrichedFeedback>> getAll() {
        List<Feedback> list = feedbackRepository.findAllByOrderByCreatedAtDesc();
        Map<Integer, PregnantMother> motherMap = motherRepository.findAll().stream()
                .collect(Collectors.toMap(PregnantMother::getMotherId, m -> m, (a, b) -> a));

        List<EnrichedFeedback> result = list.stream().map(f -> {
            EnrichedFeedback ef = new EnrichedFeedback();
            ef.setFeedbackId(f.getFeedbackId());
            ef.setMotherId(f.getMotherId());
            ef.setRating(f.getRating());
            ef.setMessage(f.getMessage());
            ef.setCreatedAt(f.getCreatedAt());

            PregnantMother m = motherMap.get(f.getMotherId());
            if (m != null) {
                ef.setMotherName(m.getName());
                ef.setMotherPhone(m.getPhone());
            } else {
                ef.setMotherName("Anonymous Mother");
            }
            return ef;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Feedback> create(@RequestBody Feedback feedback) {
        if (feedback.getCreatedAt() == null || feedback.getCreatedAt().isEmpty()) {
            feedback.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        return ResponseEntity.ok(feedbackRepository.save(feedback));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        feedbackRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Feedback removed"));
    }
}
