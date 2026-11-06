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

    @Transactional
    public Map<String, Object> addPregnancyProgress(int motherId, Map<String, Object> body) {
        accessControlService.verifyMotherReadAccess(motherId);
        Midwife midwife = resolveMidwife(null);
        Pregnancy pregnancy = ensurePregnancy(motherId);

        Integer week = parseInteger(body.get("weekNumber"));
        if (week == null) week = parseInteger(body.get("currentWeek"));
        if (week == null || week < 1 || week > 45) {
            throw new IllegalArgumentException("Pregnancy week must be between 1 and 45");
        }

        String bloodPressure = body.get("bloodPressure") != null ? body.get("bloodPressure").toString().trim() : "";
        Double weight = parseDouble(body.get("weight"));
        Double bloodSugar = parseDouble(body.get("bloodSugar"));
        String observations = body.get("observations") != null ? body.get("observations").toString().trim() : "";
        String status = body.get("status") != null && !body.get("status").toString().trim().isEmpty()
                ? body.get("status").toString().trim()
                : (pregnancy.getStatus() != null ? pregnancy.getStatus() : "Active");
        String dueDate = body.get("dueDate") != null ? body.get("dueDate").toString().trim() : "";
        String recordedDate = body.get("recordedDate") != null && !body.get("recordedDate").toString().trim().isEmpty()
                ? body.get("recordedDate").toString().trim()
                : LocalDate.now().toString();

        pregnancy.setCurrentWeek(week);
        pregnancy.setStatus(status);
        if (!dueDate.isEmpty()) {
            pregnancy.setDueDate(dueDate);
        }
        pregnancyRepository.save(pregnancy);

        PregnancyProgress progress = new PregnancyProgress();
        progress.setPregnancyId(pregnancy.getPregnancyId());
        progress.setMotherId(motherId);
        progress.setMidwifeId(midwife.getMidwifeId());
        progress.setWeekNumber(week);
        progress.setBloodPressure(bloodPressure.isEmpty() ? null : bloodPressure);
        progress.setWeight(weight);
        progress.setBloodSugar(bloodSugar);
        progress.setObservations(observations.isEmpty() ? null : observations);
        progress.setStatus(status);
        progress.setRecordedDate(recordedDate);
        progress.setCreatedAt(LocalDateTime.now().format(TS_FMT));
        PregnancyProgress saved = progressRepository.save(progress);

        // Keep HealthRecord in sync so Mother Dashboard & Doctor Dossier see latest vitals
        if (!bloodPressure.isEmpty() || weight != null || bloodSugar != null || !observations.isEmpty()) {
            HealthRecord hr = new HealthRecord();
            hr.setPregnancyId(pregnancy.getPregnancyId());
            hr.setRecordDate(recordedDate);
            hr.setBloodPressure(bloodPressure.isEmpty() ? null : bloodPressure);
            hr.setWeight(weight);
            hr.setBloodSugar(bloodSugar);
            hr.setNotes(observations.isEmpty() ? ("Week " + week + " midwife check (" + status + ")") : observations);
            healthRecordRepository.save(hr);
        }

        saveMotherNotification(
                motherId,
                "Pregnancy Progress Updated",
                "Midwife " + midwife.getName() + " updated your pregnancy progress to Week " + week
                        + (status.isEmpty() ? "" : " (" + status + ")") + ".",
                "PREGNANCY_PROGRESS"
        );

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("success", true);
        res.put("message", "Pregnancy progress saved");
        res.put("progress", saved);
        return res;
    }

    @Transactional
    public HomeVisit recordVisit(
            int assignmentId,
            String visitDate,
            String visitTime,
            String observations,
            String healthInfo,
            String advice,
            String followUp,
            String pregnancyProgress) {
        MotherAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found: " + assignmentId));

        if (accessControlService.hasRole("MIDWIFE")) {
            Midwife current = accessControlService.resolveCurrentMidwife();
            if (!assignment.getMidwifeId().equals(current.getMidwifeId())) {
                throw new AccessDeniedException("You can only record visits for your assigned mothers");
            }
        }

        HomeVisit visit = new HomeVisit();
        visit.setAssignmentId(assignmentId);
        visit.setVisitDate((visitDate != null && !visitDate.trim().isEmpty()) ? visitDate.trim() : LocalDate.now().toString());
        visit.setVisitTime(visitTime != null ? visitTime.trim() : null);
        visit.setObservations(observations != null ? observations.trim() : null);
        visit.setHealthInfo(healthInfo != null ? healthInfo.trim() : null);
        visit.setAdvice(advice != null ? advice.trim() : null);
        visit.setFollowUp(followUp != null ? followUp.trim() : null);
        visit.setPregnancyProgress(pregnancyProgress != null ? pregnancyProgress.trim() : null);
        visit.setCreatedAt(LocalDateTime.now().format(TS_FMT));
        HomeVisit saved = homeVisitRepository.save(visit);

        saveMotherNotification(
                assignment.getMotherId(),
                "Home Visit Recorded",
                "Midwife home visit logged for " + saved.getVisitDate()
                        + (saved.getAdvice() != null && !saved.getAdvice().isEmpty() ? ". Advice: " + saved.getAdvice() : "."),
                "HOME_VISIT"
        );
        return saved;
    }

    public List<Map<String, Object>> getVisitsForMidwife(Integer optionalMidwifeOrUserId) {
        Midwife midwife = resolveMidwife(optionalMidwifeOrUserId);
        List<MotherAssignment> assignments = assignmentRepository.findByMidwifeId(midwife.getMidwifeId());
        if (assignments.isEmpty()) return Collections.emptyList();

        Map<Integer, Integer> assignmentToMother = assignments.stream()
                .collect(Collectors.toMap(MotherAssignment::getAssignmentId, MotherAssignment::getMotherId, (a, b) -> a));
        Map<Integer, PregnantMother> motherMap = motherRepository.findAll().stream()
                .collect(Collectors.toMap(PregnantMother::getMotherId, m -> m, (a, b) -> a));

        List<Integer> assignmentIds = new ArrayList<>(assignmentToMother.keySet());
        List<HomeVisit> visits = homeVisitRepository.findByAssignmentIdInOrderByVisitDateDescVisitIdDesc(assignmentIds);

        List<Map<String, Object>> result = new ArrayList<>();
        for (HomeVisit v : visits) {
            Integer motherId = assignmentToMother.get(v.getAssignmentId());
            PregnantMother m = motherId != null ? motherMap.get(motherId) : null;
            result.add(toVisitMap(v, motherId, m != null ? m.getName() : "Mother"));
        }
        return result;
    }

    public List<Map<String, Object>> getVisitsForMother(int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);
        PregnantMother m = motherRepository.findById(motherId).orElse(null);
        String name = m != null ? m.getName() : "Mother";
        List<HomeVisit> visits = getVisitsForMotherEntities(motherId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (HomeVisit v : visits) {
            result.add(toVisitMap(v, motherId, name));
        }
        return result;
    }

    @Transactional
    public HomeVisit updateVisit(int visitId, HomeVisit req) {
        HomeVisit existing = homeVisitRepository.findById(visitId)
                .orElseThrow(() -> new RuntimeException("Visit not found"));
        MotherAssignment assignment = assignmentRepository.findById(existing.getAssignmentId())
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (accessControlService.hasRole("MIDWIFE")) {
            Midwife current = accessControlService.resolveCurrentMidwife();
            if (!assignment.getMidwifeId().equals(current.getMidwifeId())) {
                throw new AccessDeniedException("You can only update your own home visits");
            }
        }

        if (req.getVisitDate() != null) existing.setVisitDate(req.getVisitDate());
        if (req.getVisitTime() != null) existing.setVisitTime(req.getVisitTime());
        if (req.getObservations() != null) existing.setObservations(req.getObservations());
        if (req.getHealthInfo() != null) existing.setHealthInfo(req.getHealthInfo());
        if (req.getAdvice() != null) existing.setAdvice(req.getAdvice());
        if (req.getFollowUp() != null) existing.setFollowUp(req.getFollowUp());
        if (req.getPregnancyProgress() != null) existing.setPregnancyProgress(req.getPregnancyProgress());
        return homeVisitRepository.save(existing);
    }

    public List<Map<String, Object>> getExpectedDeliveries(Integer optionalUserId) {
        List<Map<String, Object>> patients = getAssignedPatients(optionalUserId);
        patients.sort((a, b) -> {
            String da = a.get("due_date") != null ? a.get("due_date").toString() : "9999-12-31";
            String db = b.get("due_date") != null ? b.get("due_date").toString() : "9999-12-31";
            return da.compareTo(db);
        });
        return patients;
    }

    @Transactional
    public Pregnancy updateDeliveryInfo(int pregnancyId, Map<String, Object> body) {
        Pregnancy pregnancy = pregnancyRepository.findById(pregnancyId)
                .orElseThrow(() -> new RuntimeException("Pregnancy record not found"));
        accessControlService.verifyMotherReadAccess(pregnancy.getMotherId());

        if (body.get("dueDate") != null && !body.get("dueDate").toString().trim().isEmpty()) {
            pregnancy.setDueDate(body.get("dueDate").toString().trim());
        }
        if (body.get("status") != null && !body.get("status").toString().trim().isEmpty()) {
            pregnancy.setStatus(body.get("status").toString().trim());
        }
        Integer week = parseInteger(body.get("currentWeek"));
        if (week != null && week >= 1 && week <= 45) {
            pregnancy.setCurrentWeek(week);
        }
        Pregnancy saved = pregnancyRepository.save(pregnancy);

        saveMotherNotification(
                pregnancy.getMotherId(),
                "Delivery Plan Updated",
                "Your expected delivery date (" + (saved.getDueDate() != null ? saved.getDueDate() : "TBD")
                        + ") and status (" + saved.getStatus() + ") were updated by your midwife.",
                "DELIVERY"
        );
        return saved;
    }

    @Transactional
    public HealthAdvice createHealthAdvice(Map<String, Object> body) {
        Midwife midwife = resolveMidwife(null);
        Integer motherId = parseInteger(body.get("motherId"));
        String category = body.get("category") != null && !body.get("category").toString().trim().isEmpty()
                ? body.get("category").toString().trim()
                : "Pregnancy Care";
        String title = body.get("title") != null ? body.get("title").toString().trim() : "";
        String description = body.get("description") != null ? body.get("description").toString().trim() : "";

        if (title.isEmpty()) {
            throw new IllegalArgumentException("Advice title is required");
        }
        if (description.isEmpty()) {
            throw new IllegalArgumentException("Advice description is required");
        }

        Integer targetMotherId = (motherId != null && motherId > 0) ? motherId : null;
        String motherName = "All Assigned Mothers";
        if (targetMotherId != null) {
            accessControlService.verifyMotherReadAccess(targetMotherId);
            PregnantMother m = motherRepository.findById(targetMotherId)
                    .orElseThrow(() -> new RuntimeException("Mother not found: " + targetMotherId));
            motherName = m.getName();
        }

        HealthAdvice advice = new HealthAdvice();
        advice.setMidwifeId(midwife.getMidwifeId());
        advice.setMidwifeName(midwife.getName());
        advice.setMotherId(targetMotherId);
        advice.setMotherName(motherName);
        advice.setCategory(category);
        advice.setTitle(title);
        advice.setDescription(description);
        advice.setCreatedAt(LocalDateTime.now().format(TS_FMT));
        HealthAdvice saved = healthAdviceRepository.save(advice);

        if (targetMotherId != null) {
            saveMotherNotification(
                    targetMotherId,
                    "New " + category + " Advice",
                    midwife.getName() + ": " + title,
                    "HEALTH_ADVICE"
            );
        }
        return saved;
    }

    public List<HealthAdvice> getMidwifeHealthAdvice(Integer motherId) {
        Midwife midwife = resolveMidwife(null);
        if (motherId != null && motherId > 0) {
            accessControlService.verifyMotherReadAccess(motherId);
            return healthAdviceRepository.findByMidwifeIdAndMotherIdOrderByAdviceIdDesc(midwife.getMidwifeId(), motherId);
        }
        return healthAdviceRepository.findByMidwifeIdOrderByAdviceIdDesc(midwife.getMidwifeId());
    }

    public List<HealthAdvice> getMotherHealthAdvice(int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);
        return healthAdviceRepository.findByMotherIdOrMotherIdIsNullOrderByAdviceIdDesc(motherId);
    }

    public Map<String, Object> getHealthRecordsSummary(int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);
        PregnantMother mother = motherRepository.findById(motherId)
                .orElseThrow(() -> new RuntimeException("Mother not found: " + motherId));
        Pregnancy pregnancy = ensurePregnancy(motherId);

        List<HealthRecord> healthIndicators = healthRecordRepository
                .findByPregnancyIdOrderByRecordDateDescHealthIdDesc(pregnancy.getPregnancyId());
        List<PregnancyProgress> progressHistory = progressRepository
                .findByMotherIdOrderByRecordedDateDescProgressIdDesc(motherId);
        List<Map<String, Object>> homeVisits = getVisitsForMother(motherId);
        List<MedicalReport> medicalReports = medicalReportRepository
                .findByMotherIdOrderByUploadDateDescReportIdDesc(motherId);
        List<SymptomReport> symptomReports = symptomReportRepository
                .findByMotherIdOrderByReportedDateDescSymptomIdDesc(motherId);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("motherId", mother.getMotherId());
        res.put("motherName", mother.getName());
        res.put("phone", mother.getPhone());
        res.put("pregnancyId", pregnancy.getPregnancyId());
        res.put("currentWeek", pregnancy.getCurrentWeek());
        res.put("dueDate", pregnancy.getDueDate());
        res.put("pregnancyStatus", pregnancy.getStatus());
        res.put("healthIndicators", healthIndicators);
        res.put("pregnancyProgress", progressHistory);
        res.put("homeVisits", homeVisits);
        res.put("medicalReports", medicalReports);
        res.put("symptomReports", symptomReports);
        return res;
    }

    public Map<String, Object> getMidwifeProfile() {
        Midwife midwife = resolveMidwife(null);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("midwifeId", midwife.getMidwifeId());
        res.put("name", midwife.getName());
        res.put("email", midwife.getEmail());
        res.put("phone", midwife.getPhone());
        res.put("area", midwife.getArea());
        res.put("profileImage", midwife.getProfileImage());
        return res;
    }

    @Transactional
    public Map<String, Object> updateMidwifeProfile(Map<String, String> body) {
        Midwife midwife = resolveMidwife(null);
        if (body.get("name") != null && !body.get("name").trim().isEmpty()) {
            midwife.setName(body.get("name").trim());
        }
        if (body.get("phone") != null) {
            midwife.setPhone(body.get("phone").trim());
        }
        if (body.get("area") != null) {
            midwife.setArea(body.get("area").trim());
        }
        if (body.containsKey("profileImage")) {
            midwife.setProfileImage(body.get("profileImage"));
        }
        midwifeRepository.save(midwife);

        if (midwife.getUser() != null) {
            User u = midwife.getUser();
            u.setName(midwife.getName());
            u.setPhone(midwife.getPhone());
            u.setAddress(midwife.getArea());
            userRepository.save(u);
        }
        return getMidwifeProfile();
    }

    private List<HomeVisit> getVisitsForMotherEntities(int motherId) {
        List<Integer> assignmentIds = new ArrayList<>();
        assignmentRepository.findByMotherId(motherId).ifPresent(ma -> assignmentIds.add(ma.getAssignmentId()));
        if (assignmentIds.isEmpty()) return Collections.emptyList();
        return homeVisitRepository.findByAssignmentIdInOrderByVisitDateDescVisitIdDesc(assignmentIds);
    }

    private Map<String, Object> toVisitMap(HomeVisit v, Integer motherId, String motherName) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("visit_id", v.getVisitId());
        m.put("assignment_id", v.getAssignmentId());
        m.put("mother_id", motherId);
        m.put("mother_name", motherName);
        m.put("visit_date", v.getVisitDate());
        m.put("visit_time", v.getVisitTime());
        m.put("observations", v.getObservations());
        m.put("health_info", v.getHealthInfo());
        m.put("advice", v.getAdvice());
        m.put("follow_up", v.getFollowUp());
        m.put("pregnancy_progress", v.getPregnancyProgress());
        m.put("created_at", v.getCreatedAt());
        return m;
    }

    private Pregnancy ensurePregnancy(int motherId) {
        return pregnancyRepository.findByMotherId(motherId).orElseGet(() -> {
            Pregnancy created = new Pregnancy();
            created.setMotherId(motherId);
            created.setStartDate(LocalDate.now().toString());
            created.setDueDate(LocalDate.now().plusMonths(6).toString());
            created.setCurrentWeek(12);
            created.setStatus("Active");
            return pregnancyRepository.save(created);
        });
    }

    private void saveMotherNotification(int motherId, String title, String message, String type) {
        Notification n = new Notification();
        n.setMotherId(motherId);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setCreatedAt(LocalDateTime.now().format(TS_FMT));
        n.setIsRead(false);
        notificationRepository.save(n);
    }

    private Integer parseInteger(Object obj) {
        if (obj instanceof Number) return ((Number) obj).intValue();
        if (obj != null) {
            try { return Integer.parseInt(obj.toString().trim()); } catch (Exception ignored) {}
        }
        return null;
    }

    private Double parseDouble(Object obj) {
        if (obj instanceof Number) return ((Number) obj).doubleValue();
        if (obj != null) {
            try { return Double.parseDouble(obj.toString().trim()); } catch (Exception ignored) {}
        }
        return null;
    }
}
