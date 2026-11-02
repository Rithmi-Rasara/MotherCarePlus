package com.nibm.mothercare.controller;

import com.nibm.mothercare.dto.DashboardResponse;
import com.nibm.mothercare.entity.HealthAdvice;
import com.nibm.mothercare.entity.HomeVisit;
import com.nibm.mothercare.entity.Midwife;
import com.nibm.mothercare.entity.MidwifeNotification;
import com.nibm.mothercare.entity.Pregnancy;
import com.nibm.mothercare.repository.PregnancyRepository;
import com.nibm.mothercare.service.AccessControlService;
import com.nibm.mothercare.service.MidwifeNotificationService;
import com.nibm.mothercare.service.MidwifeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controller handling Midwife endpoints.
 * Endpoint: /api/midwife
 */
@RestController
@RequestMapping("/api/midwife")
public class MidwifeController {

    private final MidwifeService midwifeService;
    private final MidwifeNotificationService midwifeNotificationService;
    private final PregnancyRepository pregnancyRepository;
    private final AccessControlService accessControlService;

    public MidwifeController(
            MidwifeService midwifeService,
            MidwifeNotificationService midwifeNotificationService,
            PregnancyRepository pregnancyRepository,
            AccessControlService accessControlService) {
        this.midwifeService = midwifeService;
        this.midwifeNotificationService = midwifeNotificationService;
        this.pregnancyRepository = pregnancyRepository;
        this.accessControlService = accessControlService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(@RequestParam(value = "user_id", required = false) Integer userId) {
        DashboardResponse response = midwifeService.getDashboard(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile() {
        return ResponseEntity.ok(midwifeService.getMidwifeProfile());
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(midwifeService.updateMidwifeProfile(body));
    }

    @GetMapping("/patients")
    public ResponseEntity<List<Map<String, Object>>> getAssignedPatients(
            @RequestParam(value = "user_id", required = false) Integer userId) {
        return ResponseEntity.ok(midwifeService.getAssignedPatients(userId));
    }

    @GetMapping("/patients/{motherId}")
    public ResponseEntity<Map<String, Object>> getPatientDetail(@PathVariable int motherId) {
        return ResponseEntity.ok(midwifeService.getPatientDetail(motherId));
    }

    @DeleteMapping("/patients/{motherId}")
    public ResponseEntity<Map<String, Object>> unassignPatient(@PathVariable int motherId) {
        midwifeService.unassignPatient(motherId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Mother unassigned from your register"));
    }

    @GetMapping("/patients/{motherId}/pregnancy-progress")
    public ResponseEntity<Map<String, Object>> getPregnancyProgress(@PathVariable int motherId) {
        return ResponseEntity.ok(midwifeService.getPregnancyProgress(motherId));
    }

    @PostMapping("/patients/{motherId}/pregnancy-progress")
    public ResponseEntity<Map<String, Object>> addPregnancyProgress(
            @PathVariable int motherId,
            @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(midwifeService.addPregnancyProgress(motherId, body));
    }

    @GetMapping("/patients/{motherId}/health-records-summary")
    public ResponseEntity<Map<String, Object>> getHealthRecordsSummary(@PathVariable int motherId) {
        return ResponseEntity.ok(midwifeService.getHealthRecordsSummary(motherId));
    }

    @GetMapping("/patients/{motherId}/visits")
    public ResponseEntity<List<Map<String, Object>>> getMotherVisits(@PathVariable int motherId) {
        return ResponseEntity.ok(midwifeService.getVisitsForMother(motherId));
    }

    @PostMapping("/visits")
    public ResponseEntity<?> recordVisit(
            @RequestParam int assignmentId,
            @RequestParam(required = false) String visitDate,
            @RequestParam(required = false) String visitTime,
            @RequestParam(required = false) String observations,
            @RequestParam(required = false) String healthInfo,
            @RequestParam(required = false) String advice,
            @RequestParam(required = false) String followUp,
            @RequestParam(required = false) String pregnancyProgress) {
        HomeVisit saved = midwifeService.recordVisit(
                assignmentId, visitDate, visitTime, observations, healthInfo, advice, followUp, pregnancyProgress);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Visit recorded successfully",
                "visitId", saved.getVisitId()
        ));
    }

    @PostMapping(value = "/visits", consumes = "application/json")
    public ResponseEntity<?> recordVisitJson(@RequestBody Map<String, Object> body) {
        int assignmentId = body.get("assignmentId") instanceof Number
                ? ((Number) body.get("assignmentId")).intValue()
                : Integer.parseInt(String.valueOf(body.get("assignmentId")));
        String visitDate = str(body.get("visitDate"));
        String visitTime = str(body.get("visitTime"));
        String observations = str(body.get("observations"));
        String healthInfo = str(body.get("healthInfo"));
        String advice = str(body.get("advice"));
        String followUp = str(body.get("followUp"));
        String pregnancyProgress = str(body.get("pregnancyProgress"));

        HomeVisit saved = midwifeService.recordVisit(
                assignmentId, visitDate, visitTime, observations, healthInfo, advice, followUp, pregnancyProgress);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Visit recorded successfully",
                "visitId", saved.getVisitId()
        ));
    }

    @GetMapping("/visits")
    public ResponseEntity<List<Map<String, Object>>> getMyVisits() {
        return ResponseEntity.ok(midwifeService.getVisitsForMidwife(null));
    }

    @GetMapping("/visits/{midwifeId}")
    public ResponseEntity<List<Map<String, Object>>> getVisits(@PathVariable int midwifeId) {
        return ResponseEntity.ok(midwifeService.getVisitsForMidwife(midwifeId));
    }

    @PutMapping("/visits/{visitId}")
    public ResponseEntity<?> updateVisit(
            @PathVariable int visitId,
            @RequestBody HomeVisit req) {
        midwifeService.updateVisit(visitId, req);
        return ResponseEntity.ok(Map.of("success", true, "message", "Visit updated successfully"));
    }

    @PutMapping("/pregnancy/{pregnancyId}")
    public ResponseEntity<?> updatePregnancy(
            @PathVariable int pregnancyId,
            @RequestParam(required = false) Integer currentWeek,
            @RequestParam(required = false) String status) {
        Optional<Pregnancy> opt = pregnancyRepository.findById(pregnancyId);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Pregnancy record not found");
        }
        Pregnancy p = opt.get();
        accessControlService.verifyMotherReadAccess(p.getMotherId());
        if (currentWeek != null) p.setCurrentWeek(currentWeek);
        if (status != null && !status.isEmpty()) p.setStatus(status);
        pregnancyRepository.save(p);
        return ResponseEntity.ok(Map.of("success", true, "message", "Pregnancy progress updated"));
    }

    @GetMapping("/deliveries")
    public ResponseEntity<List<Map<String, Object>>> getExpectedDeliveries(
            @RequestParam(value = "user_id", required = false) Integer userId) {
        return ResponseEntity.ok(midwifeService.getExpectedDeliveries(userId));
    }

    @PutMapping("/deliveries/{pregnancyId}")
    public ResponseEntity<Map<String, Object>> updateDeliveryInfo(
            @PathVariable int pregnancyId,
            @RequestBody Map<String, Object> body) {
        Pregnancy updated = midwifeService.updateDeliveryInfo(pregnancyId, body);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Delivery information updated",
                "dueDate", updated.getDueDate() != null ? updated.getDueDate() : "",
                "status", updated.getStatus() != null ? updated.getStatus() : ""
        ));
    }

    @GetMapping("/health-advice")
    public ResponseEntity<List<HealthAdvice>> getHealthAdvice(
            @RequestParam(value = "motherId", required = false) Integer motherId) {
        return ResponseEntity.ok(midwifeService.getMidwifeHealthAdvice(motherId));
    }

    @PostMapping("/health-advice")
    public ResponseEntity<HealthAdvice> postHealthAdvice(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(midwifeService.createHealthAdvice(body));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<MidwifeNotification>> getNotifications() {
        Midwife midwife = midwifeService.resolveMidwife(null);
        return ResponseEntity.ok(midwifeNotificationService.syncAndGetNotifications(midwife.getMidwifeId()));
    }

    @PutMapping("/notifications/{notificationId}/read")
    public ResponseEntity<MidwifeNotification> markNotificationRead(@PathVariable int notificationId) {
        Midwife midwife = midwifeService.resolveMidwife(null);
        return ResponseEntity.ok(midwifeNotificationService.markAsRead(midwife.getMidwifeId(), notificationId));
    }

    @PutMapping("/notifications/read-all")
    public ResponseEntity<Map<String, Object>> markAllNotificationsRead() {
        Midwife midwife = midwifeService.resolveMidwife(null);
        midwifeNotificationService.markAllAsRead(midwife.getMidwifeId());
        return ResponseEntity.ok(Map.of("success", true, "message", "All notifications marked as read"));
    }

    private String str(Object obj) {
        return obj != null ? obj.toString() : null;
    }
}
