package com.nibm.mothercare.service;

import com.nibm.mothercare.dto.DashboardResponse;
import com.nibm.mothercare.dto.VisitDto;
import com.nibm.mothercare.entity.*;
import com.nibm.mothercare.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MidwifeService {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final MidwifeProfileRepository midwifeProfileRepository;
    private final MidwifeRepository midwifeRepository;
    private final UserRepository userRepository;
    private final PregnantMotherRepository motherRepository;
    private final PregnancyRepository pregnancyRepository;
    private final MotherAssignmentRepository assignmentRepository;
    private final HomeVisitRepository homeVisitRepository;
    private final HealthRecordRepository healthRecordRepository;
    private final PregnancyProgressRepository progressRepository;
    private final HealthAdviceRepository healthAdviceRepository;
    private final MedicalReportRepository medicalReportRepository;
    private final SymptomReportRepository symptomReportRepository;
    private final NotificationRepository notificationRepository;
    private final AccessControlService accessControlService;
    private final MidwifeNotificationService midwifeNotificationService;

    public MidwifeService(
            MidwifeProfileRepository midwifeProfileRepository,
            MidwifeRepository midwifeRepository,
            UserRepository userRepository,
            PregnantMotherRepository motherRepository,
            PregnancyRepository pregnancyRepository,
            MotherAssignmentRepository assignmentRepository,
            HomeVisitRepository homeVisitRepository,
            HealthRecordRepository healthRecordRepository,
            PregnancyProgressRepository progressRepository,
            HealthAdviceRepository healthAdviceRepository,
            MedicalReportRepository medicalReportRepository,
            SymptomReportRepository symptomReportRepository,
            NotificationRepository notificationRepository,
            AccessControlService accessControlService,
            MidwifeNotificationService midwifeNotificationService) {
        this.midwifeProfileRepository = midwifeProfileRepository;
        this.midwifeRepository = midwifeRepository;
        this.userRepository = userRepository;
        this.motherRepository = motherRepository;
        this.pregnancyRepository = pregnancyRepository;
        this.assignmentRepository = assignmentRepository;
        this.homeVisitRepository = homeVisitRepository;
        this.healthRecordRepository = healthRecordRepository;
        this.progressRepository = progressRepository;
        this.healthAdviceRepository = healthAdviceRepository;
        this.medicalReportRepository = medicalReportRepository;
        this.symptomReportRepository = symptomReportRepository;
        this.notificationRepository = notificationRepository;
        this.accessControlService = accessControlService;
        this.midwifeNotificationService = midwifeNotificationService;
    }

    public Midwife resolveMidwife(Integer optionalUserId) {
        if (accessControlService.hasRole("MIDWIFE")) {
            return accessControlService.resolveCurrentMidwife();
        }
        if (optionalUserId != null && optionalUserId > 0) {
            Optional<Midwife> byUser = midwifeRepository.findByUser_UserId(optionalUserId);
            if (byUser.isPresent()) return byUser.get();
            Optional<Integer> profileId = midwifeProfileRepository.findByUserId(optionalUserId)
                    .map(MidwifeProfile::getMidwifeId);
            if (profileId.isPresent()) {
                Optional<Midwife> byId = midwifeRepository.findById(profileId.get());
                if (byId.isPresent()) return byId.get();
            }
            Optional<Midwife> direct = midwifeRepository.findById(optionalUserId);
            if (direct.isPresent()) return direct.get();
        }
        throw new AccessDeniedException("Midwife account could not be resolved");
    }

    public DashboardResponse getDashboard(Integer optionalUserId) {
        Midwife midwife = resolveMidwife(optionalUserId);
        int midwifeId = midwife.getMidwifeId();

        // Sync automated notifications (assignments, upcoming visits, approaching deliveries)
        midwifeNotificationService.syncAndGetNotifications(midwifeId);

        List<MotherAssignment> activeAssignments = assignmentRepository.findByMidwifeId(midwifeId).stream()
                .filter(accessControlService::isAssignmentActive)
                .toList();

        Map<Integer, PregnantMother> motherMap = motherRepository.findAll().stream()
                .collect(Collectors.toMap(PregnantMother::getMotherId, m -> m, (a, b) -> a));

        LocalDate today = LocalDate.now();
        int totalPatients = activeAssignments.size();
        int attentionCount = 0;
        int expectedDeliveriesCount = 0;

        List<Map<String, Object>> attentionList = new ArrayList<>();
        List<Map<String, Object>> recentActivities = new ArrayList<>();

        Map<Integer, MotherAssignment> assignmentById = new HashMap<>();
        List<Integer> assignmentIds = new ArrayList<>();

        for (MotherAssignment ma : activeAssignments) {
            assignmentById.put(ma.getAssignmentId(), ma);
            assignmentIds.add(ma.getAssignmentId());

            PregnantMother mother = motherMap.get(ma.getMotherId());
            if (mother == null) continue;

            Optional<Pregnancy> pregOpt = pregnancyRepository.findByMotherId(mother.getMotherId());
            List<SymptomReport> symptoms = symptomReportRepository
                    .findByMotherIdOrderByReportedDateDescSymptomIdDesc(mother.getMotherId());
            long pendingUrgentSymptoms = symptoms.stream()
                    .filter(s -> !"Reviewed".equalsIgnoreCase(s.getStatus()))
                    .filter(s -> "Severe".equalsIgnoreCase(s.getSeverity()) || "Moderate".equalsIgnoreCase(s.getSeverity()))
                    .count();

            boolean isHighRisk = false;
            Integer currentWeek = null;
            String dueDateStr = null;
            String pregStatus = "Active";
            if (pregOpt.isPresent()) {
                Pregnancy p = pregOpt.get();
                currentWeek = p.getCurrentWeek();
                dueDateStr = p.getDueDate();
                pregStatus = p.getStatus() != null ? p.getStatus() : "Active";
                isHighRisk = pregStatus.toUpperCase(Locale.ROOT).contains("HIGH");

                if (!"Delivered".equalsIgnoreCase(pregStatus)) {
                    LocalDate due = MidwifeNotificationService.parseDatePrefix(dueDateStr);
                    boolean dueWithin30 = due != null && ChronoUnit.DAYS.between(today, due) <= 30;
                    boolean lateWeek = currentWeek != null && currentWeek >= 36;
                    if (dueWithin30 || lateWeek) {
                        expectedDeliveriesCount++;
                    }
                }
            }

            if (isHighRisk || pendingUrgentSymptoms > 0) {
                attentionCount++;
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("mother_id", mother.getMotherId());
                item.put("name", mother.getName());
                item.put("current_week", currentWeek != null ? currentWeek : 0);
                item.put("status", pregStatus);
                item.put("due_date", dueDateStr != null ? dueDateStr : "TBD");
                String reason = isHighRisk && pendingUrgentSymptoms > 0
                        ? "High Risk + " + pendingUrgentSymptoms + " unreviewed symptom(s)"
                        : (isHighRisk ? "High Risk Pregnancy" : pendingUrgentSymptoms + " unreviewed symptom alert(s)");
                item.put("reason", reason);
                attentionList.add(item);
            }

            if (!symptoms.isEmpty()) {
                SymptomReport latestSym = symptoms.get(0);
                Map<String, Object> act = new LinkedHashMap<>();
                act.put("type", "SYMPTOM");
                act.put("mother_id", mother.getMotherId());
                act.put("title", mother.getName() + " reported " + latestSym.getSymptomName());
                act.put("subtitle", latestSym.getSeverity() + " • " + latestSym.getStatus());
                act.put("date", latestSym.getReportedDate() != null ? latestSym.getReportedDate() : "");
                recentActivities.add(act);
            }
        }

        int todayVisits = 0;
        int upcomingVisitsCount = 0;
        List<VisitDto> recentVisits = new ArrayList<>();
        List<Map<String, Object>> upcomingVisits = new ArrayList<>();

        if (!assignmentIds.isEmpty()) {
            List<HomeVisit> visits = homeVisitRepository.findByAssignmentIdInOrderByVisitDateDescVisitIdDesc(assignmentIds);
            for (HomeVisit v : visits) {
                MotherAssignment ma = assignmentById.get(v.getAssignmentId());
                PregnantMother m = ma != null ? motherMap.get(ma.getMotherId()) : null;
                String motherName = m != null ? m.getName() : "Mother";
                Integer motherId = m != null ? m.getMotherId() : null;

                LocalDate vDate = MidwifeNotificationService.parseDatePrefix(v.getVisitDate());
                String progress = v.getPregnancyProgress() != null ? v.getPregnancyProgress() : "";
                boolean completed = progress.toLowerCase(Locale.ROOT).contains("completed");

                if (vDate != null && vDate.equals(today)) {
                    todayVisits++;
                }
                if (vDate != null && !vDate.isBefore(today) && !completed) {
                    upcomingVisitsCount++;
                    if (upcomingVisits.size() < 5) {
                        Map<String, Object> uv = new LinkedHashMap<>();
                        uv.put("visit_id", v.getVisitId());
                        uv.put("mother_id", motherId);
                        uv.put("patient_name", motherName);
                        uv.put("visit_date", v.getVisitDate());
                        uv.put("visit_time", v.getVisitTime() != null ? v.getVisitTime() : "");
                        uv.put("status", !progress.isEmpty() ? progress : "Scheduled Home Visit");
                        uv.put("observations", v.getObservations() != null ? v.getObservations() : "");
                        upcomingVisits.add(uv);
                    }
                }

                if (recentVisits.size() < 3) {
                    String status = !progress.isEmpty()
                            ? progress
                            : ((v.getObservations() == null || v.getObservations().trim().isEmpty()) ? "Scheduled" : "Completed");
                    recentVisits.add(new VisitDto(motherName, v.getVisitDate(), status));
                }

                if (recentActivities.size() < 8) {
                    Map<String, Object> act = new LinkedHashMap<>();
                    act.put("type", "VISIT");
                    act.put("mother_id", motherId);
                    act.put("title", "Home Visit: " + motherName);
                    act.put("subtitle", !progress.isEmpty() ? progress : (v.getObservations() != null ? v.getObservations() : "Visit logged"));
                    act.put("date", v.getVisitDate() != null ? v.getVisitDate() : "");
                    recentActivities.add(act);
                }
            }
        }

        // Add recent pregnancy progress updates to recentActivities
        List<PregnancyProgress> recentProg = progressRepository.findByMidwifeIdOrderByCreatedAtDescProgressIdDesc(midwifeId);
        for (int i = 0; i < Math.min(3, recentProg.size()); i++) {
            PregnancyProgress pp = recentProg.get(i);
            PregnantMother m = motherMap.get(pp.getMotherId());
            Map<String, Object> act = new LinkedHashMap<>();
            act.put("type", "PROGRESS");
            act.put("mother_id", pp.getMotherId());
            act.put("title", "Week " + pp.getWeekNumber() + " Progress: " + (m != null ? m.getName() : "Mother"));
            act.put("subtitle", (pp.getBloodPressure() != null ? "BP " + pp.getBloodPressure() : "")
                    + (pp.getWeight() != null ? " • " + pp.getWeight() + " kg" : ""));
            act.put("date", pp.getRecordedDate() != null ? pp.getRecordedDate() : "");
            recentActivities.add(act);
        }

        recentActivities.sort((a, b) -> String.valueOf(b.get("date")).compareTo(String.valueOf(a.get("date"))));
        if (recentActivities.size() > 6) {
            recentActivities = new ArrayList<>(recentActivities.subList(0, 6));
        }

        DashboardResponse res = new DashboardResponse(true, totalPatients, todayVisits, attentionCount, recentVisits);
        res.setMidwifeId(midwifeId);
        res.setMidwifeName(midwife.getName());
        res.setArea(midwife.getArea());
        res.setEmail(midwife.getEmail());
        res.setPhone(midwife.getPhone());
        res.setUpcomingVisitsCount(upcomingVisitsCount);
        res.setExpectedDeliveriesCount(expectedDeliveriesCount);
        res.setUnreadNotificationsCount(midwifeNotificationService.getUnreadCount(midwifeId));
        res.setUpcomingVisits(upcomingVisits);
        res.setMothersRequiringAttention(attentionList);
        res.setRecentActivities(recentActivities);
        return res;
    }

    public List<Map<String, Object>> getAssignedPatients(Integer optionalUserId) {
        Midwife midwife = resolveMidwife(optionalUserId);
        List<MotherAssignment> assignments = assignmentRepository.findByMidwifeId(midwife.getMidwifeId()).stream()
                .filter(accessControlService::isAssignmentActive)
                .toList();

        Map<Integer, PregnantMother> motherMap = motherRepository.findAll().stream()
                .collect(Collectors.toMap(PregnantMother::getMotherId, m -> m, (a, b) -> a));

        LocalDate today = LocalDate.now();
        List<Map<String, Object>> patients = new ArrayList<>();

        for (MotherAssignment ma : assignments) {
            PregnantMother mother = motherMap.get(ma.getMotherId());
            if (mother == null) continue;

            Pregnancy pregnancy = ensurePregnancy(mother.getMotherId());
            List<HealthRecord> records = healthRecordRepository.findByPregnancyIdOrderByRecordDateDescHealthIdDesc(pregnancy.getPregnancyId());
            HealthRecord latest = records.isEmpty() ? null : records.get(0);

            long unreviewedSymptoms = symptomReportRepository
                    .findByMotherIdOrderByReportedDateDescSymptomIdDesc(mother.getMotherId())
                    .stream()
                    .filter(s -> !"Reviewed".equalsIgnoreCase(s.getStatus()))
                    .count();

            LocalDate due = MidwifeNotificationService.parseDatePrefix(pregnancy.getDueDate());
            Long daysRemaining = due != null ? ChronoUnit.DAYS.between(today, due) : null;

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("mother_id", mother.getMotherId());
            row.put("name", mother.getName());
            row.put("email", mother.getEmail());
            row.put("phone", mother.getPhone());
            row.put("address", mother.getAddress());
            row.put("date_of_birth", mother.getDateOfBirth());
            row.put("pregnancy_id", pregnancy.getPregnancyId());
            row.put("current_week", pregnancy.getCurrentWeek());
            row.put("due_date", pregnancy.getDueDate());
            row.put("start_date", pregnancy.getStartDate());
            row.put("status", pregnancy.getStatus());
            row.put("assignment_id", ma.getAssignmentId());
            row.put("assigned_date", ma.getAssignedDate());
            row.put("days_remaining", daysRemaining);
            row.put("approaching_delivery", (daysRemaining != null && daysRemaining <= 30)
                    || (pregnancy.getCurrentWeek() != null && pregnancy.getCurrentWeek() >= 36));
            row.put("unreviewed_symptoms_count", unreviewedSymptoms);
            row.put("latest_bp", latest != null ? latest.getBloodPressure() : null);
            row.put("latest_weight", latest != null ? latest.getWeight() : null);
            patients.add(row);
        }
        return patients;
    }

    public Map<String, Object> getPatientDetail(int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);
        PregnantMother mother = motherRepository.findById(motherId)
                .orElseThrow(() -> new RuntimeException("Mother not found: " + motherId));
        Pregnancy pregnancy = ensurePregnancy(motherId);

        List<HealthRecord> healthRecords = healthRecordRepository.findByPregnancyIdOrderByRecordDateDescHealthIdDesc(pregnancy.getPregnancyId());
        List<PregnancyProgress> progressHistory = progressRepository.findByMotherIdOrderByRecordedDateDescProgressIdDesc(motherId);
        List<MedicalReport> reports = medicalReportRepository.findByMotherIdOrderByUploadDateDescReportIdDesc(motherId);
        List<SymptomReport> symptoms = symptomReportRepository.findByMotherIdOrderByReportedDateDescSymptomIdDesc(motherId);
        List<HomeVisit> visits = getVisitsForMotherEntities(motherId);

        LocalDate due = MidwifeNotificationService.parseDatePrefix(pregnancy.getDueDate());
        Long daysRemaining = due != null ? ChronoUnit.DAYS.between(LocalDate.now(), due) : null;

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("motherId", mother.getMotherId());
        res.put("name", mother.getName());
        res.put("email", mother.getEmail());
        res.put("phone", mother.getPhone());
        res.put("address", mother.getAddress());
        res.put("dateOfBirth", mother.getDateOfBirth());
        res.put("registeredAt", mother.getRegisteredAt());

        res.put("pregnancyId", pregnancy.getPregnancyId());
        res.put("currentWeek", pregnancy.getCurrentWeek());
        res.put("startDate", pregnancy.getStartDate());
        res.put("dueDate", pregnancy.getDueDate());
        res.put("pregnancyStatus", pregnancy.getStatus());
        res.put("daysRemaining", daysRemaining);

        if (!healthRecords.isEmpty()) {
            HealthRecord latest = healthRecords.get(0);
            res.put("latestWeight", latest.getWeight());
            res.put("latestBloodPressure", latest.getBloodPressure());
            res.put("latestBloodSugar", latest.getBloodSugar());
            res.put("latestRecordDate", latest.getRecordDate());
        }

        res.put("healthRecordsCount", healthRecords.size());
        res.put("progressHistoryCount", progressHistory.size());
        res.put("medicalReportsCount", reports.size());
        res.put("symptomsCount", symptoms.size());
        res.put("visitsCount", visits.size());

        assignmentRepository.findByMotherIdAndStatus(motherId, "Active")
                .ifPresent(ma -> res.put("assignmentId", ma.getAssignmentId()));
        return res;
    }

    @Transactional
    public void unassignPatient(int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);
        if (accessControlService.hasRole("MIDWIFE")) {
            Midwife midwife = accessControlService.resolveCurrentMidwife();
            MotherAssignment assignment = assignmentRepository
                    .findByMotherIdAndMidwifeId(motherId, midwife.getMidwifeId())
                    .orElseThrow(() -> new RuntimeException("Assignment not found"));
            assignment.setStatus("Inactive");
            assignmentRepository.save(assignment);
        } else {
            assignmentRepository.findByMotherId(motherId).ifPresent(ma -> {
                ma.setStatus("Inactive");
                assignmentRepository.save(ma);
            });
        }
    }

    public Map<String, Object> getPregnancyProgress(int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);
        PregnantMother mother = motherRepository.findById(motherId)
                .orElseThrow(() -> new RuntimeException("Mother not found: " + motherId));
        Pregnancy pregnancy = ensurePregnancy(motherId);
        List<PregnancyProgress> history = progressRepository.findByMotherIdOrderByRecordedDateDescProgressIdDesc(motherId);
        List<HealthRecord> healthRecords = healthRecordRepository.findByPregnancyIdOrderByRecordDateDescHealthIdDesc(pregnancy.getPregnancyId());

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("motherId", mother.getMotherId());
        res.put("motherName", mother.getName());
        res.put("pregnancyId", pregnancy.getPregnancyId());
        res.put("currentWeek", pregnancy.getCurrentWeek());
        res.put("startDate", pregnancy.getStartDate());
        res.put("dueDate", pregnancy.getDueDate());
        res.put("status", pregnancy.getStatus());
        res.put("progressHistory", history);
        res.put("healthRecords", healthRecords);
        return res;
    }

