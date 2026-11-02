package com.nibm.mothercare.controller;

import com.nibm.mothercare.entity.Notification;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.repository.NotificationRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final PregnantMotherRepository motherRepository;

    public NotificationController(NotificationRepository notificationRepository,
                                  PregnantMotherRepository motherRepository) {
        this.notificationRepository = notificationRepository;
        this.motherRepository = motherRepository;
    }

    @GetMapping
    public ResponseEntity<List<Notification>> getAll() {
        return ResponseEntity.ok(notificationRepository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/mother/{motherId}")
    public ResponseEntity<List<Notification>> getByMother(@PathVariable Integer motherId) {
        return ResponseEntity.ok(notificationRepository.findByMotherIdOrderByCreatedAtDesc(motherId));
    }

    @GetMapping("/{motherId}")
    public ResponseEntity<List<Notification>> getByMotherDirect(@PathVariable Integer motherId) {
        return ResponseEntity.ok(notificationRepository.findByMotherIdOrderByCreatedAtDesc(motherId));
    }

    @PostMapping("/save")
    public ResponseEntity<Notification> saveNotification(
            @RequestParam int motherId,
            @RequestParam String title,
            @RequestParam String message,
            @RequestParam(required = false) String type) {
        Notification n = new Notification();
        n.setMotherId(motherId);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type != null ? type : "General");
        n.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        n.setIsRead(false);
        return ResponseEntity.ok(notificationRepository.save(n));
    }

    @PutMapping("/read/{notificationId}")
    public ResponseEntity<?> markAsRead(@PathVariable Integer notificationId) {
        return notificationRepository.findById(notificationId)
                .map(n -> {
                    n.setIsRead(true);
                    return ResponseEntity.ok((Object) notificationRepository.save(n));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> sendNotification(@RequestBody Notification notification) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        if (notification.getCreatedAt() == null) {
            notification.setCreatedAt(now);
        }
        notification.setIsRead(false);

        // If motherId is null or 0, broadcast to all mothers
        if (notification.getMotherId() == null || notification.getMotherId() <= 0) {
            List<PregnantMother> allMothers = motherRepository.findAll();
            List<Notification> created = new ArrayList<>();
            for (PregnantMother m : allMothers) {
                Notification n = new Notification();
                n.setMotherId(m.getMotherId());
                n.setTitle(notification.getTitle());
                n.setMessage(notification.getMessage());
                n.setType(notification.getType() != null ? notification.getType() : "Broadcast");
                n.setCreatedAt(now);
                n.setIsRead(false);
                created.add(notificationRepository.save(n));
            }
            return ResponseEntity.ok(Map.of("success", true, "count", created.size(), "message", "Broadcast sent to all mothers"));
        } else {
            Notification saved = notificationRepository.save(notification);
            return ResponseEntity.ok(saved);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        notificationRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Notification deleted"));
    }
}
