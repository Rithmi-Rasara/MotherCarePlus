package com.nibm.mothercare.controller;

import com.nibm.mothercare.dto.MotherRegistrationRequest;
import com.nibm.mothercare.entity.Appointment;
import com.nibm.mothercare.entity.BabyGrowth;
import com.nibm.mothercare.entity.Diagnosis;
import com.nibm.mothercare.entity.Doctor;
import com.nibm.mothercare.entity.HealthRecord;
import com.nibm.mothercare.entity.HomeVisit;
import com.nibm.mothercare.entity.Midwife;
import com.nibm.mothercare.entity.MotherAssignment;
import com.nibm.mothercare.entity.Notification;
import com.nibm.mothercare.entity.Pregnancy;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.entity.Prescription;
import com.nibm.mothercare.entity.Reminder;
import com.nibm.mothercare.entity.User;
import com.nibm.mothercare.entity.Vaccination;
import com.nibm.mothercare.repository.AppointmentRepository;
import com.nibm.mothercare.repository.BabyGrowthRepository;
import com.nibm.mothercare.repository.DiagnosisRepository;
import com.nibm.mothercare.repository.DoctorRepository;
import com.nibm.mothercare.repository.HealthRecordRepository;
import com.nibm.mothercare.repository.HomeVisitRepository;
import com.nibm.mothercare.repository.MidwifeRepository;
import com.nibm.mothercare.repository.MotherAssignmentRepository;
import com.nibm.mothercare.repository.NotificationRepository;
import com.nibm.mothercare.repository.PregnancyRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import com.nibm.mothercare.repository.PrescriptionRepository;
import com.nibm.mothercare.repository.ReminderRepository;
import com.nibm.mothercare.repository.UserRepository;
import com.nibm.mothercare.repository.VaccinationRepository;
import com.nibm.mothercare.service.AccessControlService;
import com.nibm.mothercare.service.MidwifeNotificationService;
import com.nibm.mothercare.service.MidwifeService;
import com.nibm.mothercare.service.MotherRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/mothers")
public class MotherController {

    private final MotherRegistrationService motherRegistrationService;
    private final PregnantMotherRepository pregnantMotherRepository;
    private final PregnancyRepository pregnancyRepository;
    private final HealthRecordRepository healthRecordRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final VaccinationRepository vaccinationRepository;
    private final BabyGrowthRepository babyGrowthRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final ReminderRepository reminderRepository;
    private final NotificationRepository notificationRepository;
    private final MotherAssignmentRepository motherAssignmentRepository;
    private final MidwifeRepository midwifeRepository;
    private final HomeVisitRepository homeVisitRepository;
    private final AccessControlService accessControlService;
    private final MidwifeService midwifeService;
    private final MidwifeNotificationService midwifeNotificationService;
    private final UserRepository userRepository;

    public MotherController(
            MotherRegistrationService motherRegistrationService,
            PregnantMotherRepository pregnantMotherRepository,
            PregnancyRepository pregnancyRepository,
            HealthRecordRepository healthRecordRepository,
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            VaccinationRepository vaccinationRepository,
            BabyGrowthRepository babyGrowthRepository,
            DiagnosisRepository diagnosisRepository,
            PrescriptionRepository prescriptionRepository,
            ReminderRepository reminderRepository,
            NotificationRepository notificationRepository,
            MotherAssignmentRepository motherAssignmentRepository,
            MidwifeRepository midwifeRepository,
            HomeVisitRepository homeVisitRepository,
            AccessControlService accessControlService,
            MidwifeService midwifeService,
            MidwifeNotificationService midwifeNotificationService,
            UserRepository userRepository) {
        this.motherRegistrationService = motherRegistrationService;
        this.pregnantMotherRepository = pregnantMotherRepository;
        this.pregnancyRepository = pregnancyRepository;
        this.healthRecordRepository = healthRecordRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.vaccinationRepository = vaccinationRepository;
        this.babyGrowthRepository = babyGrowthRepository;
        this.diagnosisRepository = diagnosisRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.reminderRepository = reminderRepository;
        this.notificationRepository = notificationRepository;
        this.motherAssignmentRepository = motherAssignmentRepository;
        this.midwifeRepository = midwifeRepository;
        this.homeVisitRepository = homeVisitRepository;
        this.accessControlService = accessControlService;
        this.midwifeService = midwifeService;
        this.midwifeNotificationService = midwifeNotificationService;
        this.userRepository = userRepository;
    }

    // Register mother with JSON request
    @PostMapping(value = "/register", consumes = "application/json")
    public ResponseEntity<?> registerMotherJson(@Valid @RequestBody MotherRegistrationRequest request) {
        try {
            PregnantMother mother = motherRegistrationService.registerMother(
                    request.getName(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getPhone(),
                    request.getAddress(),
                    request.getDateOfBirth()
            );
            createPregnancyAndAssignMidwife(mother);
            return ResponseEntity.ok(buildMotherRegistrationResponse(mother));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    private void createPregnancyAndAssignMidwife(PregnantMother mother) {
        boolean isMidwife = accessControlService.hasRole("MIDWIFE");
        boolean isAdmin = accessControlService.hasRole("ADMIN");
        if (!isMidwife && !isAdmin) {
            return;
        }
        if (pregnancyRepository.findByMotherId(mother.getMotherId()).isEmpty()) {
            Pregnancy p = new Pregnancy();
            p.setMotherId(mother.getMotherId());
            p.setStartDate(LocalDate.now().toString());
            p.setDueDate(LocalDate.now().plusMonths(6).toString());
            p.setCurrentWeek(12);
            p.setStatus("Active");
            pregnancyRepository.save(p);
        }
        if (isMidwife && motherAssignmentRepository.findByMotherId(mother.getMotherId()).isEmpty()) {
            Midwife currentMidwife = accessControlService.resolveCurrentMidwife();
            MotherAssignment ma = new MotherAssignment();
            ma.setMotherId(mother.getMotherId());
            ma.setMidwifeId(currentMidwife.getMidwifeId());
            ma.setAssignedDate(LocalDate.now().toString());
            ma.setStatus("Active");
            motherAssignmentRepository.save(ma);
            midwifeNotificationService.notifyNewAssignment(
                    currentMidwife.getMidwifeId(), mother.getMotherId(), mother.getName());
        }
    }

    // Register mother with form or query params
    @PostMapping(value = "/register")
    public ResponseEntity<?> registerMother(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String dateOfBirth) {
        try {
            PregnantMother mother = motherRegistrationService.registerMother(
                    name,
                    email,
                    password,
                    phone,
                    address,
                    dateOfBirth
            );
            createPregnancyAndAssignMidwife(mother);
            return ResponseEntity.ok(buildMotherRegistrationResponse(mother));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    private Map<String, Object> buildMotherRegistrationResponse(PregnantMother mother) {
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("message", "Mother registered successfully");
        res.put("motherId", mother.getMotherId());
        res.put("userId", mother.getUser() != null ? mother.getUser().getUserId() : null);
        res.put("name", mother.getName());
        res.put("email", mother.getEmail());
        res.put("phone", mother.getPhone());
        res.put("address", mother.getAddress());
        res.put("dateOfBirth", mother.getDateOfBirth());
        res.put("registeredAt", mother.getRegisteredAt());
        return res;
    }

    // Mother Dashboard Data for Mobile App
    @GetMapping("/{id}/dashboard")
    public ResponseEntity<?> getMotherDashboard(@PathVariable("id") int motherId) {
        Optional<PregnantMother> motherOpt = pregnantMotherRepository.findById(motherId);
        if (motherOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Mother not found");
        }

        PregnantMother mother = motherOpt.get();
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("name", mother.getName());
        dashboard.put("email", mother.getEmail());
        dashboard.put("phone", mother.getPhone());
        dashboard.put("address", mother.getAddress());
        dashboard.put("photoUrl", mother.getPhotoUrl());

        // Pregnancy info (auto-create a default record if missing so pregnancyId is always valid)
        Pregnancy p = pregnancyRepository.findByMotherId(motherId).orElseGet(() -> {
            Pregnancy created = new Pregnancy();
            created.setMotherId(motherId);
            created.setStartDate(LocalDate.now().toString());
            created.setDueDate(LocalDate.now().plusMonths(6).toString());
            created.setCurrentWeek(12);
            created.setStatus("Active");
            return pregnancyRepository.save(created);
        });

        int currentWeek = p.getCurrentWeek() != null ? p.getCurrentWeek() : 12;
        dashboard.put("pregnancyId", p.getPregnancyId());
        dashboard.put("currentWeek", currentWeek);
        dashboard.put("dueDate", p.getDueDate() != null ? p.getDueDate() : "TBD");

        String trimester = currentWeek <= 12 ? "First Trimester" : (currentWeek <= 27 ? "Second Trimester" : "Third Trimester");
        dashboard.put("trimester", trimester);

        // Latest health record
        List<HealthRecord> records = healthRecordRepository.findByPregnancyIdOrderByRecordDateDesc(p.getPregnancyId());
        if (!records.isEmpty()) {
            HealthRecord latest = records.get(0);
            dashboard.put("latestWeight", latest.getWeight());
            dashboard.put("latestBloodPressure", latest.getBloodPressure());
            dashboard.put("latestBloodSugar", latest.getBloodSugar());
            dashboard.put("latestWaterIntake", latest.getWaterIntake() != null ? latest.getWaterIntake() : 0.0);
        } else {
            dashboard.put("latestWaterIntake", 0.0);
        }

        // Latest baby growth milestone & week-based reference matching the web dashboard
        Optional<BabyGrowth> latestGrowthOpt = babyGrowthRepository
                .findTopByPregnancyIdOrderByWeekDescGrowthIdDesc(p.getPregnancyId());
        if (latestGrowthOpt.isPresent()) {
            BabyGrowth latestGrowth = latestGrowthOpt.get();
            dashboard.put("hasBabyGrowth", true);
            dashboard.put("babyGrowthWeek", latestGrowth.getWeek());
            dashboard.put("babyWeight", latestGrowth.getWeight());
            dashboard.put("babyLength", latestGrowth.getLength());
            dashboard.put("babyGrowthNotes", latestGrowth.getNotes());
        } else {
            dashboard.put("hasBabyGrowth", false);
        }
        populateBabySizeReference(currentWeek, dashboard);

        populateNextAppointment(motherId, dashboard);

        return ResponseEntity.ok(dashboard);
    }

    private void populateBabySizeReference(int week, Map<String, Object> dashboard) {
        String fruit;
        String expectedWeight;
        String expectedLength;
        if (week <= 8) {
            fruit = "Raspberry";
            expectedWeight = "1 g";
            expectedLength = "1.6 cm";
        } else if (week <= 12) {
            fruit = "Lime";
            expectedWeight = "14 g";
            expectedLength = "5.4 cm";
        } else if (week <= 16) {
            fruit = "Avocado";
            expectedWeight = "100 g";
            expectedLength = "11.6 cm";
        } else if (week <= 20) {
            fruit = "Banana";
            expectedWeight = "300 g";
            expectedLength = "25.6 cm";
        } else if (week <= 24) {
            fruit = "Cantaloupe";
            expectedWeight = "600 g";
            expectedLength = "30.0 cm";
        } else if (week <= 28) {
            fruit = "Eggplant";
            expectedWeight = "1,000 g";
            expectedLength = "37.6 cm";
        } else if (week <= 32) {
            fruit = "Squash";
            expectedWeight = "1,700 g";
            expectedLength = "42.4 cm";
        } else if (week <= 36) {
            fruit = "Honeydew Melon";
            expectedWeight = "2,600 g";
            expectedLength = "47.4 cm";
        } else {
            fruit = "Watermelon";
            expectedWeight = "3,400 g";
            expectedLength = "51.2 cm";
        }
        dashboard.put("babySizeFruit", fruit);
        dashboard.put("babyExpectedWeight", expectedWeight);
        dashboard.put("babyExpectedLength", expectedLength);
    }

    private void populateNextAppointment(int motherId, Map<String, Object> dashboard) {
        LocalDate today = LocalDate.now();
        String todayStr = today.toString();

        Appointment nextAppt = appointmentRepository.findByMotherId(motherId).stream()
                .filter(a -> a.getAppointmentDate() != null && !a.getAppointmentDate().isBlank())
                .filter(a -> {
                    String st = a.getStatus() != null ? a.getStatus().trim() : "";
                    return !"Cancelled".equalsIgnoreCase(st) && !"Completed".equalsIgnoreCase(st);
                })
                .filter(a -> a.getAppointmentDate().compareTo(todayStr) >= 0)
                .sorted((a, b) -> {
                    int c = a.getAppointmentDate().compareTo(b.getAppointmentDate());
                    if (c != 0) return c;
                    String t1 = a.getAppointmentTime() != null ? a.getAppointmentTime() : "";
                    String t2 = b.getAppointmentTime() != null ? b.getAppointmentTime() : "";
                    return t1.compareTo(t2);
                })
                .findFirst()
                .orElse(null);

        HomeVisit nextVisit = null;
        Midwife assignedMidwife = null;
        Optional<MotherAssignment> assignmentOpt = motherAssignmentRepository.findByMotherId(motherId);
        if (assignmentOpt.isPresent()) {
            MotherAssignment ma = assignmentOpt.get();
            assignedMidwife = midwifeRepository.findById(ma.getMidwifeId()).orElse(null);
            nextVisit = homeVisitRepository.findByAssignmentIdOrderByVisitDateDescVisitIdDesc(ma.getAssignmentId()).stream()
                    .filter(v -> v.getVisitDate() != null && !v.getVisitDate().isBlank())
                    .filter(v -> {
                        String st = v.getPregnancyProgress() != null ? v.getPregnancyProgress().trim() : "";
                        return !"Completed".equalsIgnoreCase(st) && !"Cancelled".equalsIgnoreCase(st);
                    })
                    .filter(v -> v.getVisitDate().compareTo(todayStr) >= 0)
                    .sorted((a, b) -> a.getVisitDate().compareTo(b.getVisitDate()))
                    .findFirst()
                    .orElse(null);
        }

        boolean useVisit = nextVisit != null && (nextAppt == null
                || nextVisit.getVisitDate().compareTo(nextAppt.getAppointmentDate()) < 0);

        if (nextAppt != null && !useVisit) {
            Doctor doc = doctorRepository.findById(nextAppt.getDoctorId()).orElse(null);
            String docName = doc != null && doc.getName() != null ? doc.getName() : "Assigned Doctor";
            if (doc != null && doc.getSpecialization() != null && !doc.getSpecialization().isBlank()) {
                docName = docName + " (" + doc.getSpecialization() + ")";
            }
            dashboard.put("hasNextAppointment", true);
            dashboard.put("nextAppointmentType", "DOCTOR");
            dashboard.put("nextAppointmentDoctor", docName);
            dashboard.put("nextAppointmentDate", nextAppt.getAppointmentDate());
            dashboard.put("nextAppointmentTime", nextAppt.getAppointmentTime() != null ? nextAppt.getAppointmentTime() : "");
            dashboard.put("nextAppointmentStatus", nextAppt.getStatus() != null ? nextAppt.getStatus() : "Pending");
            dashboard.put("nextAppointmentReason", nextAppt.getReason() != null ? nextAppt.getReason() : "");
        } else if (nextVisit != null) {
            String mwName = assignedMidwife != null && assignedMidwife.getName() != null
                    ? "Midwife " + assignedMidwife.getName() + " (Home Visit)"
                    : "Midwife Home Visit";
            dashboard.put("hasNextAppointment", true);
            dashboard.put("nextAppointmentType", "HOME_VISIT");
            dashboard.put("nextAppointmentDoctor", mwName);
            dashboard.put("nextAppointmentDate", nextVisit.getVisitDate());
            dashboard.put("nextAppointmentTime", nextVisit.getVisitTime() != null && !nextVisit.getVisitTime().isBlank()
                    ? nextVisit.getVisitTime() : "Home Visit");
            dashboard.put("nextAppointmentStatus", nextVisit.getPregnancyProgress() != null
                    ? nextVisit.getPregnancyProgress() : "Scheduled");
            dashboard.put("nextAppointmentReason", nextVisit.getObservations() != null ? nextVisit.getObservations() : "");
        } else {
            dashboard.put("hasNextAppointment", false);
        }
    }

    // Appointment Booking from Mobile App
    @PostMapping("/{id}/appointments")
    public ResponseEntity<?> bookAppointment(
            @PathVariable("id") int motherId,
            @RequestParam int doctorId,
            @RequestParam String appointmentDate,
            @RequestParam String appointmentTime,
            @RequestParam(required = false) String reason) {
