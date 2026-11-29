package com.nibm.mothercare.controller;

import com.nibm.mothercare.entity.Reminder;
import com.nibm.mothercare.repository.ReminderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    private final ReminderRepository reminderRepository;

    public ReminderController(ReminderRepository reminderRepository) {
        this.reminderRepository = reminderRepository;
    }

    @GetMapping("/mother/{motherId}")
    public ResponseEntity<List<Reminder>> getMotherReminders(@PathVariable int motherId) {
        return ResponseEntity.ok(reminderRepository.findByMotherId(motherId));
    }

    @GetMapping("/mother/{motherId}/type/{type}")
    public ResponseEntity<List<Reminder>> getRemindersByType(
            @PathVariable int motherId,
            @PathVariable String type) {
        List<Reminder> filtered = reminderRepository.findByMotherId(motherId).stream()
                .filter(r -> r.getType() != null && r.getType().equalsIgnoreCase(type))
                .toList();
        return ResponseEntity.ok(filtered);
    }

    @PostMapping("/save")
    public ResponseEntity<Reminder> saveReminder(@RequestBody Reminder reminder) {
        if (reminder.getStatus() == null || reminder.getStatus().isEmpty()) {
            reminder.setStatus("Pending");
        }
        return ResponseEntity.ok(reminderRepository.save(reminder));
    }

    @PutMapping("/status/{reminderId}")
    public ResponseEntity<?> updateReminderStatus(
            @PathVariable int reminderId,
            @RequestParam String status) {
        Optional<Reminder> opt = reminderRepository.findById(reminderId);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Reminder not found");
        }
        Reminder r = opt.get();
        r.setStatus(status);
        return ResponseEntity.ok(reminderRepository.save(r));
    }

    @DeleteMapping("/delete/{reminderId}")
    public ResponseEntity<Map<String, Object>> deleteReminder(@PathVariable int reminderId) {
        reminderRepository.deleteById(reminderId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Reminder deleted"));
    }
}
