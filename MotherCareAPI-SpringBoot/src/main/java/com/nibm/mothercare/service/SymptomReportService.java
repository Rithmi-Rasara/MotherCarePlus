package com.nibm.mothercare.service;

import com.nibm.mothercare.dto.SymptomReportRequest;
import com.nibm.mothercare.dto.SymptomReportViewDto;
import com.nibm.mothercare.entity.Midwife;
import com.nibm.mothercare.entity.MotherAssignment;
import com.nibm.mothercare.entity.Notification;
import com.nibm.mothercare.entity.Pregnancy;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.entity.SymptomReport;
import com.nibm.mothercare.repository.MotherAssignmentRepository;
import com.nibm.mothercare.repository.NotificationRepository;
import com.nibm.mothercare.repository.PregnancyRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import com.nibm.mothercare.repository.SymptomReportRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SymptomReportService {

    private final SymptomReportRepository symptomReportRepository;
    private final PregnantMotherRepository motherRepository;
    private final PregnancyRepository pregnancyRepository;
    private final MotherAssignmentRepository assignmentRepository;
    private final NotificationRepository notificationRepository;
    private final AccessControlService accessControlService;
    private final MidwifeNotificationService midwifeNotificationService;

    public SymptomReportService(
            SymptomReportRepository symptomReportRepository,
            PregnantMotherRepository motherRepository,
            PregnancyRepository pregnancyRepository,
            MotherAssignmentRepository assignmentRepository,
            NotificationRepository notificationRepository,
            AccessControlService accessControlService,
            MidwifeNotificationService midwifeNotificationService) {
        this.symptomReportRepository = symptomReportRepository;
        this.motherRepository = motherRepository;
        this.pregnancyRepository = pregnancyRepository;
        this.assignmentRepository = assignmentRepository;
        this.notificationRepository = notificationRepository;
        this.accessControlService = accessControlService;
        this.midwifeNotificationService = midwifeNotificationService;
    }

    @Transactional
    public Map<String, Object> submitSymptom(SymptomReportRequest request) {
        PregnantMother currentMother = accessControlService.resolveCurrentMother();
        if (request.getMotherId() != null && request.getMotherId() > 0
                && !currentMother.getMotherId().equals(request.getMotherId())) {
            throw new AccessDeniedException("You can only submit symptom reports under your own account");
        }

        if (request.getSymptomName() == null || request.getSymptomName().trim().isEmpty()) {
            throw new IllegalArgumentException("Symptom selection is required");
        }

        String severity = normalizeSeverity(request.getSeverity());
        String description = request.getDescription() != null ? request.getDescription().trim() : "";
        if (description.isEmpty()) {
            throw new IllegalArgumentException("Symptom description is required");
        }
        if (description.length() > 1000) {
            throw new IllegalArgumentException("Description must be 1000 characters or fewer");
        }

        String reportedDate = (request.getReportedDate() != null && !request.getReportedDate().trim().isEmpty())
                ? request.getReportedDate().trim()
                : LocalDate.now().toString();
        validateDate(reportedDate);

        SymptomReport report = new SymptomReport();
        report.setMotherId(currentMother.getMotherId());
        report.setSymptomName(request.getSymptomName().trim());
        report.setDescription(description);
        report.setSeverity(severity);
        report.setReportedDate(reportedDate);
        report.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        report.setStatus("Submitted");

        SymptomReport saved = symptomReportRepository.save(report);

        String advisoryMessage = "Symptom recorded. This app does not replace professional medical care — contact your midwife or doctor if symptoms worsen.";
        if ("Severe".equalsIgnoreCase(severity)) {
            advisoryMessage = "URGENT: You reported a severe symptom (" + saved.getSymptomName()
                    + "). Please seek immediate medical attention at the nearest hospital or call 1990 Suwa Seriya right away. Do not rely on this app as a substitute for medical care.";

            Notification urgentAlert = new Notification();
            urgentAlert.setMotherId(currentMother.getMotherId());
            urgentAlert.setTitle("Urgent Medical Attention Advised");
            urgentAlert.setMessage("Severe symptom reported: " + saved.getSymptomName()
                    + ". Please seek immediate medical care or call 1990.");
            urgentAlert.setType("Urgent Alert");
            urgentAlert.setCreatedAt(saved.getCreatedAt());
            urgentAlert.setIsRead(false);
            notificationRepository.save(urgentAlert);
        }

        if ("Severe".equalsIgnoreCase(severity) || "Moderate".equalsIgnoreCase(severity)) {
            midwifeNotificationService.notifySymptomAlert(
                    currentMother.getMotherId(),
                    currentMother.getName(),
                    saved.getSymptomName(),
                    severity
            );
        }

        return Map.of(
                "success", true,
                "message", "Symptom report submitted successfully",
                "advisoryMessage", advisoryMessage,
                "symptomReport", saved
        );
    }

    public List<SymptomReport> getMotherSymptoms(int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);
        return symptomReportRepository.findByMotherIdOrderByReportedDateDescSymptomIdDesc(motherId);
    }

    public List<SymptomReportViewDto> getAssignedMidwifeSymptoms() {
        if (accessControlService.hasRole("ADMIN")) {
            return enrichSymptoms(symptomReportRepository.findAllByOrderByReportedDateDescSymptomIdDesc());
        }
        Midwife midwife = accessControlService.resolveCurrentMidwife();
        List<Integer> assignedMotherIds = assignmentRepository.findByMidwifeId(midwife.getMidwifeId())
                .stream()
                .filter(accessControlService::isAssignmentActive)
                .map(MotherAssignment::getMotherId)
                .distinct()
                .collect(Collectors.toList());

        if (assignedMotherIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<SymptomReport> reports = symptomReportRepository
                .findByMotherIdInOrderByReportedDateDescSymptomIdDesc(assignedMotherIds);
        return enrichSymptoms(reports);
    }

    public List<SymptomReportViewDto> getDoctorSymptoms(Integer motherId) {
        List<SymptomReport> reports = (motherId != null && motherId > 0)
                ? symptomReportRepository.findByMotherIdOrderByReportedDateDescSymptomIdDesc(motherId)
                : symptomReportRepository.findAllByOrderByReportedDateDescSymptomIdDesc();
        return enrichSymptoms(reports);
    }

    @Transactional
    public SymptomReport markReviewed(int symptomId, String notes) {
        SymptomReport report = symptomReportRepository.findById(symptomId)
                .orElseThrow(() -> new RuntimeException("Symptom report not found: " + symptomId));

        accessControlService.verifyMotherReadAccess(report.getMotherId());

        if (accessControlService.hasRole("MIDWIFE")) {
            Midwife midwife = accessControlService.resolveCurrentMidwife();
            report.setReviewedByMidwifeId(midwife.getMidwifeId());
        }
        report.setStatus("Reviewed");
        report.setReviewedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        if (notes != null && !notes.trim().isEmpty()) {
            report.setMidwifeNotes(notes.trim());
        }
        return symptomReportRepository.save(report);
    }

    private List<SymptomReportViewDto> enrichSymptoms(List<SymptomReport> reports) {
        Map<Integer, PregnantMother> motherMap = motherRepository.findAll().stream()
                .collect(Collectors.toMap(PregnantMother::getMotherId, m -> m, (a, b) -> a));
        Map<Integer, Pregnancy> pregnancyMap = pregnancyRepository.findAll().stream()
                .collect(Collectors.toMap(Pregnancy::getMotherId, p -> p, (a, b) -> a));

        return reports.stream().map(sr -> {
            SymptomReportViewDto dto = new SymptomReportViewDto();
            dto.setSymptomId(sr.getSymptomId());
            dto.setMotherId(sr.getMotherId());
            dto.setSymptomName(sr.getSymptomName());
            dto.setDescription(sr.getDescription());
            dto.setSeverity(sr.getSeverity());
            dto.setReportedDate(sr.getReportedDate());
            dto.setCreatedAt(sr.getCreatedAt());
            dto.setStatus(sr.getStatus());
            dto.setMidwifeNotes(sr.getMidwifeNotes());

            PregnantMother mother = motherMap.get(sr.getMotherId());
            if (mother != null) {
                dto.setMotherName(mother.getName());
                dto.setMotherPhone(mother.getPhone());
            }
            Pregnancy preg = pregnancyMap.get(sr.getMotherId());
            if (preg != null) {
                dto.setCurrentWeek(preg.getCurrentWeek());
                dto.setPregnancyStatus(preg.getStatus());
            }
            return dto;
        }).collect(Collectors.toList());
    }

    private String normalizeSeverity(String severity) {
        if (severity == null) {
            throw new IllegalArgumentException("Severity level is required (Mild, Moderate, or Severe)");
        }
        String trimmed = severity.trim().toLowerCase(Locale.ROOT);
        return switch (trimmed) {
            case "mild" -> "Mild";
            case "moderate" -> "Moderate";
            case "severe" -> "Severe";
            default -> throw new IllegalArgumentException("Invalid severity level. Choose Mild, Moderate, or Severe");
        };
    }

    private void validateDate(String dateStr) {
        try {
            LocalDate.parse(dateStr);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid reportedDate format. Expected yyyy-MM-dd");
        }
    }
}
