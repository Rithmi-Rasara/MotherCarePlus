package com.nibm.mothercare.service;

import com.nibm.mothercare.entity.HomeVisit;
import com.nibm.mothercare.entity.MidwifeNotification;
import com.nibm.mothercare.entity.MotherAssignment;
import com.nibm.mothercare.entity.Pregnancy;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.repository.HomeVisitRepository;
import com.nibm.mothercare.repository.MidwifeNotificationRepository;
import com.nibm.mothercare.repository.MotherAssignmentRepository;
import com.nibm.mothercare.repository.PregnancyRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MidwifeNotificationService {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final MidwifeNotificationRepository notificationRepository;
    private final MotherAssignmentRepository assignmentRepository;
    private final PregnantMotherRepository motherRepository;
    private final PregnancyRepository pregnancyRepository;
    private final HomeVisitRepository homeVisitRepository;
    private final AccessControlService accessControlService;

    public MidwifeNotificationService(
            MidwifeNotificationRepository notificationRepository,
            MotherAssignmentRepository assignmentRepository,
            PregnantMotherRepository motherRepository,
            PregnancyRepository pregnancyRepository,
            HomeVisitRepository homeVisitRepository,
            AccessControlService accessControlService) {
        this.notificationRepository = notificationRepository;
        this.assignmentRepository = assignmentRepository;
        this.motherRepository = motherRepository;
        this.pregnancyRepository = pregnancyRepository;
        this.homeVisitRepository = homeVisitRepository;
        this.accessControlService = accessControlService;
    }

    @Transactional
    public void notifyNewAssignment(int midwifeId, int motherId, String motherName) {
        String now = LocalDateTime.now().format(TS_FMT);
        String key = "ASSIGN_MOTHER_" + midwifeId + "_" + motherId + "_" + LocalDate.now();
        if (notificationRepository.existsByMidwifeIdAndDedupeKey(midwifeId, key)) {
            return;
        }
        MidwifeNotification n = new MidwifeNotification();
        n.setMidwifeId(midwifeId);
        n.setMotherId(motherId);
        n.setTitle("New Mother Assigned");
        n.setMessage((motherName != null ? motherName : "A pregnant mother") + " has been assigned to your care list.");
        n.setType("ASSIGNMENT");
        n.setDedupeKey(key);
        n.setRead(false);
        n.setCreatedAt(now);
        notificationRepository.save(n);
    }

    @Transactional
    public void notifySymptomAlert(int motherId, String motherName, String symptomName, String severity) {
        Optional<MotherAssignment> assignmentOpt = assignmentRepository.findByMotherIdAndStatus(motherId, "Active");
        if (assignmentOpt.isEmpty()) {
            assignmentOpt = assignmentRepository.findByMotherId(motherId)
                    .filter(accessControlService::isAssignmentActive);
        }
        if (assignmentOpt.isEmpty()) {
            return;
        }
        MotherAssignment assignment = assignmentOpt.get();
        MidwifeNotification n = new MidwifeNotification();
        n.setMidwifeId(assignment.getMidwifeId());
        n.setMotherId(motherId);
        n.setTitle(severity + " Symptom Reported");
        n.setMessage((motherName != null ? motherName : "Assigned mother") + " reported " + severity + " symptom: " + symptomName);
        n.setType("SYMPTOM_ALERT");
        n.setRead(false);
        n.setCreatedAt(LocalDateTime.now().format(TS_FMT));
        notificationRepository.save(n);
    }

    @Transactional
    public List<MidwifeNotification> syncAndGetNotifications(int midwifeId) {
        List<MotherAssignment> activeAssignments = assignmentRepository.findByMidwifeId(midwifeId).stream()
                .filter(accessControlService::isAssignmentActive)
                .toList();

        Map<Integer, PregnantMother> motherMap = motherRepository.findAll().stream()
                .collect(Collectors.toMap(PregnantMother::getMotherId, m -> m, (a, b) -> a));

        LocalDate today = LocalDate.now();
        String nowStr = LocalDateTime.now().format(TS_FMT);

        // 1. Ensure assignment notification exists for each active assignment
        for (MotherAssignment ma : activeAssignments) {
            PregnantMother mother = motherMap.get(ma.getMotherId());
            if (mother == null) continue;
            String assignKey = "ASSIGN_" + ma.getAssignmentId();
            if (!notificationRepository.existsByMidwifeIdAndDedupeKey(midwifeId, assignKey)) {
                MidwifeNotification n = new MidwifeNotification();
                n.setMidwifeId(midwifeId);
                n.setMotherId(mother.getMotherId());
                n.setTitle("Assigned Mother: " + mother.getName());
                n.setMessage(mother.getName() + " is under your maternal care register"
                        + (ma.getAssignedDate() != null ? " (assigned " + ma.getAssignedDate() + ")" : "") + ".");
                n.setType("ASSIGNMENT");
                n.setDedupeKey(assignKey);
                n.setRead(false);
                n.setCreatedAt(nowStr);
                notificationRepository.save(n);
            }

            // 2. Approaching Expected Delivery alerts (<= 14 days or >= 37 weeks)
            Optional<Pregnancy> pregOpt = pregnancyRepository.findByMotherId(mother.getMotherId());
            if (pregOpt.isPresent()) {
                Pregnancy p = pregOpt.get();
                String status = p.getStatus() != null ? p.getStatus() : "";
                if (!"Delivered".equalsIgnoreCase(status)) {
                    LocalDate due = parseDatePrefix(p.getDueDate());
                    Integer week = p.getCurrentWeek();
                    boolean dueSoon = due != null && ChronoUnit.DAYS.between(today, due) <= 14;
                    boolean lateWeek = week != null && week >= 37;
                    if (dueSoon || lateWeek) {
                        String dueKey = "DUE_" + p.getPregnancyId() + "_" + (p.getDueDate() != null ? p.getDueDate() : week);
                        if (!notificationRepository.existsByMidwifeIdAndDedupeKey(midwifeId, dueKey)) {
                            MidwifeNotification n = new MidwifeNotification();
                            n.setMidwifeId(midwifeId);
                            n.setMotherId(mother.getMotherId());
                            n.setTitle("Approaching Delivery Date");
                            String detail = due != null
                                    ? "Expected delivery date is " + due + " (Week " + (week != null ? week : "--") + ")."
                                    : "Mother is in Week " + week + ".";
                            n.setMessage(mother.getName() + ": " + detail);
                            n.setType("DELIVERY_DUE");
                            n.setDedupeKey(dueKey);
                            n.setRead(false);
                            n.setCreatedAt(nowStr);
                            notificationRepository.save(n);
                        }
                    }
                }
            }
        }

        // 3. Upcoming home visits (today through next 3 days)
        List<Integer> assignmentIds = activeAssignments.stream()
                .map(MotherAssignment::getAssignmentId)
                .toList();
        if (!assignmentIds.isEmpty()) {
            Map<Integer, Integer> assignmentToMother = activeAssignments.stream()
                    .collect(Collectors.toMap(MotherAssignment::getAssignmentId, MotherAssignment::getMotherId, (a, b) -> a));

            List<HomeVisit> visits = homeVisitRepository.findByAssignmentIdInOrderByVisitDateDescVisitIdDesc(assignmentIds);
            for (HomeVisit v : visits) {
                LocalDate visitDate = parseDatePrefix(v.getVisitDate());
                if (visitDate != null) {
                    long daysUntil = ChronoUnit.DAYS.between(today, visitDate);
                    if (daysUntil >= 0 && daysUntil <= 3) {
                        String progress = v.getPregnancyProgress() != null ? v.getPregnancyProgress() : "";
                        if (!progress.toLowerCase().contains("completed")) {
                            Integer motherId = assignmentToMother.get(v.getAssignmentId());
                            PregnantMother m = motherId != null ? motherMap.get(motherId) : null;
                            String visitKey = "VISIT_" + v.getVisitId() + "_" + visitDate;
                            if (!notificationRepository.existsByMidwifeIdAndDedupeKey(midwifeId, visitKey)) {
                                MidwifeNotification n = new MidwifeNotification();
                                n.setMidwifeId(midwifeId);
                                n.setMotherId(motherId);
                                n.setTitle("Upcoming Home Visit");
                                String when = daysUntil == 0 ? "today" : ("on " + visitDate);
                                n.setMessage("Home visit for " + (m != null ? m.getName() : "assigned mother")
                                        + " scheduled " + when
                                        + (v.getVisitTime() != null && !v.getVisitTime().isEmpty() ? " at " + v.getVisitTime() : "") + ".");
                                n.setType("HOME_VISIT");
                                n.setDedupeKey(visitKey);
                                n.setRead(false);
                                n.setCreatedAt(nowStr);
                                notificationRepository.save(n);
                            }
                        }
                    }
                }
            }
        }

        return notificationRepository.findByMidwifeIdOrderByNotificationIdDesc(midwifeId);
    }

    @Transactional
    public MidwifeNotification markAsRead(int midwifeId, int notificationId) {
        MidwifeNotification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        if (!n.getMidwifeId().equals(midwifeId)) {
            throw new AccessDeniedException("You can only update your own notifications");
        }
        n.setRead(true);
        return notificationRepository.save(n);
    }

    @Transactional
    public void markAllAsRead(int midwifeId) {
        List<MidwifeNotification> list = notificationRepository.findByMidwifeIdOrderByNotificationIdDesc(midwifeId);
        for (MidwifeNotification n : list) {
            if (!n.isRead()) {
                n.setRead(true);
            }
        }
        notificationRepository.saveAll(list);
    }

    public long getUnreadCount(int midwifeId) {
        return notificationRepository.countByMidwifeIdAndIsReadFalse(midwifeId);
    }

    public static LocalDate parseDatePrefix(String raw) {
        if (raw == null || raw.trim().length() < 10) return null;
        try {
            return LocalDate.parse(raw.trim().substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }
}
