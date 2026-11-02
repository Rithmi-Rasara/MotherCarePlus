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
        try {
            Appointment app = new Appointment();
            app.setMotherId(motherId);
            app.setDoctorId(doctorId);
            app.setAppointmentDate(appointmentDate);
            app.setAppointmentTime(appointmentTime);
            app.setReason(reason != null ? reason : "Routine Checkup");
            app.setStatus("Pending");
            appointmentRepository.save(app);

            String doctorName = doctorRepository.findById(doctorId)
                    .map(Doctor::getName)
                    .orElse("Doctor");
            saveMotherNotification(
                    motherId,
                    "Appointment Booked",
                    "Your appointment with " + doctorName + " is scheduled for "
                            + appointmentDate + " at " + appointmentTime + ".",
                    "APPOINTMENT"
            );

            return ResponseEntity.ok(Map.of("success", true, "message", "Appointment booked successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> getDoctors() {
        return ResponseEntity.ok(doctorRepository.findAll());
    }

    @GetMapping("/{id}/appointments")
    public ResponseEntity<List<Map<String, Object>>> getAppointments(@PathVariable("id") int motherId) {
        Map<Integer, String> doctorNames = doctorRepository.findAll().stream()
                .collect(Collectors.toMap(Doctor::getDoctorId, Doctor::getName, (a, b) -> a));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Appointment a : appointmentRepository.findByMotherId(motherId)) {
            Map<String, Object> item = new HashMap<>();
            item.put("appointmentId", a.getAppointmentId());
            item.put("motherId", a.getMotherId());
            item.put("doctorId", a.getDoctorId());
            item.put("doctorName", doctorNames.getOrDefault(a.getDoctorId(), "Doctor"));
            item.put("appointmentDate", a.getAppointmentDate());
            item.put("appointmentTime", a.getAppointmentTime());
            item.put("reason", a.getReason());
            item.put("status", a.getStatus());
            result.add(item);
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/appointments/{apptId}")
    public ResponseEntity<?> updateAppointment(
            @PathVariable("id") int motherId,
            @PathVariable("apptId") int apptId,
            @RequestParam String appointmentDate,
            @RequestParam String appointmentTime,
            @RequestParam(required = false) String reason) {
        Optional<Appointment> opt = appointmentRepository.findById(apptId);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Appointment not found");
        }
        Appointment app = opt.get();
        app.setAppointmentDate(appointmentDate);
        app.setAppointmentTime(appointmentTime);
        if (reason != null) app.setReason(reason);
        appointmentRepository.save(app);

        String doctorName = doctorRepository.findById(app.getDoctorId())
                .map(Doctor::getName)
                .orElse("Doctor");
        Map<String, Object> res = new HashMap<>();
        res.put("appointmentId", app.getAppointmentId());
        res.put("motherId", app.getMotherId());
        res.put("doctorId", app.getDoctorId());
        res.put("doctorName", doctorName);
        res.put("appointmentDate", app.getAppointmentDate());
        res.put("appointmentTime", app.getAppointmentTime());
        res.put("reason", app.getReason());
        res.put("status", app.getStatus());
        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/{id}/appointments/{apptId}")
    public ResponseEntity<?> deleteAppointment(
            @PathVariable("id") int motherId,
            @PathVariable("apptId") int apptId) {
        appointmentRepository.deleteById(apptId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Appointment cancelled"));
    }

    @PutMapping("/{pregnancyId}/water-intake")
    public ResponseEntity<?> updateWaterIntake(
            @PathVariable("pregnancyId") int pregnancyId,
            @RequestParam double amount) {
        List<HealthRecord> records = healthRecordRepository.findByPregnancyIdOrderByRecordDateDesc(pregnancyId);
        HealthRecord record;
        if (!records.isEmpty()) {
            record = records.get(0);
        } else {
            record = new HealthRecord();
            record.setPregnancyId(pregnancyId);
            record.setRecordDate(LocalDate.now().toString());
        }
        record.setWaterIntake(amount);
        healthRecordRepository.save(record);
        return ResponseEntity.ok(Map.of("success", true, "waterIntake", amount));
    }

    @GetMapping("/{pregnancyId}/health-records")
    public ResponseEntity<List<HealthRecord>> getHealthRecords(@PathVariable("pregnancyId") int pregnancyId) {
        pregnancyRepository.findById(pregnancyId)
                .ifPresent(p -> accessControlService.verifyMotherReadAccess(p.getMotherId()));
        return ResponseEntity.ok(healthRecordRepository.findByPregnancyIdOrderByRecordDateDesc(pregnancyId));
    }

    @PostMapping("/{pregnancyId}/health-records")
    public ResponseEntity<?> addHealthRecord(
            @PathVariable("pregnancyId") int pregnancyId,
            @RequestBody Map<String, Object> body) {
        pregnancyRepository.findById(pregnancyId)
                .ifPresent(p -> accessControlService.verifyMotherReadAccess(p.getMotherId()));
        HealthRecord hr = new HealthRecord();
        hr.setPregnancyId(pregnancyId);
        hr.setRecordDate(body.get("recordDate") != null ? body.get("recordDate").toString() : LocalDate.now().toString());
        if (body.get("weight") instanceof Number) hr.setWeight(((Number) body.get("weight")).doubleValue());
        if (body.get("bloodPressure") != null) hr.setBloodPressure(body.get("bloodPressure").toString());
        if (body.get("bloodSugar") instanceof Number) hr.setBloodSugar(((Number) body.get("bloodSugar")).doubleValue());
        if (body.get("waterIntake") instanceof Number) hr.setWaterIntake(((Number) body.get("waterIntake")).doubleValue());
        if (body.get("notes") != null) hr.setNotes(body.get("notes").toString());
        healthRecordRepository.save(hr);
        return ResponseEntity.ok(Map.of("success", true, "message", "Health record saved"));
    }

    @PutMapping("/{motherId}/health-records/{recordId}")
    public ResponseEntity<?> updateHealthRecord(
            @PathVariable("motherId") int motherId,
            @PathVariable("recordId") int recordId,
            @RequestBody HealthRecord req) {
        Optional<HealthRecord> opt = healthRecordRepository.findById(recordId);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Health record not found");
        }
        HealthRecord existing = opt.get();
        if (req.getWeight() != null) existing.setWeight(req.getWeight());
        if (req.getBloodPressure() != null) existing.setBloodPressure(req.getBloodPressure());
        if (req.getBloodSugar() != null) existing.setBloodSugar(req.getBloodSugar());
        if (req.getWaterIntake() != null) existing.setWaterIntake(req.getWaterIntake());
        if (req.getNotes() != null) existing.setNotes(req.getNotes());
        healthRecordRepository.save(existing);
        return ResponseEntity.ok(Map.of("success", true, "message", "Health record updated"));
    }

    @GetMapping("/{id}/vaccinations")
    public ResponseEntity<List<Vaccination>> getVaccinations(@PathVariable("id") int motherId) {
        return ResponseEntity.ok(vaccinationRepository.findByMotherIdOrderByVaccinationDateDesc(motherId));
    }

    @PostMapping("/{id}/vaccinations")
    public ResponseEntity<?> addVaccination(
            @PathVariable("id") int motherId,
            @RequestBody Map<String, Object> body) {
        Vaccination v = new Vaccination();
        v.setMotherId(motherId);
        v.setVaccineName(body.get("vaccineName") != null ? body.get("vaccineName").toString() : "Vaccine");
        v.setVaccinationDate(body.get("vaccinationDate") != null ? body.get("vaccinationDate").toString() : LocalDate.now().toString());
        v.setNextDate(body.get("nextDate") != null ? body.get("nextDate").toString() : null);
        v.setStatus(body.get("status") != null ? body.get("status").toString() : "Completed");
        vaccinationRepository.save(v);

        String targetDate = (v.getNextDate() != null && !v.getNextDate().isEmpty())
                ? v.getNextDate()
                : v.getVaccinationDate();
        saveMotherNotification(
                motherId,
                "Vaccination Scheduled",
                "Vaccination: " + v.getVaccineName() + " (" + v.getStatus() + ") - Date: " + targetDate,
                "VACCINATION"
        );

        return ResponseEntity.ok(Map.of("success", true, "message", "Vaccination added"));
    }

    private void saveMotherNotification(int motherId, String title, String message, String type) {
        Notification n = new Notification();
        n.setMotherId(motherId);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        n.setIsRead(false);
        notificationRepository.save(n);
    }

    @GetMapping("/{pregnancyId}/baby-growth")
    public ResponseEntity<List<BabyGrowth>> getBabyGrowth(@PathVariable("pregnancyId") int pregnancyId) {
        return ResponseEntity.ok(babyGrowthRepository.findByPregnancyIdOrderByWeekAsc(pregnancyId));
    }

    @PostMapping("/{pregnancyId}/baby-growth")
    public ResponseEntity<?> addBabyGrowth(
            @PathVariable("pregnancyId") int pregnancyId,
            @RequestBody Map<String, Object> body) {
        BabyGrowth bg = new BabyGrowth();
        bg.setPregnancyId(pregnancyId);
        if (body.get("week") instanceof Number) bg.setWeek(((Number) body.get("week")).intValue());
        if (body.get("weight") instanceof Number) bg.setWeight(((Number) body.get("weight")).doubleValue());
        if (body.get("length") instanceof Number) bg.setLength(((Number) body.get("length")).doubleValue());
        if (body.get("notes") != null) bg.setNotes(body.get("notes").toString());
        babyGrowthRepository.save(bg);
        return ResponseEntity.ok(Map.of("success", true, "message", "Baby growth saved"));
    }

    @GetMapping("/{id}/delivery")
    public ResponseEntity<?> getDeliveryInfo(@PathVariable("id") int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);
        Optional<Pregnancy> pregOpt = pregnancyRepository.findByMotherId(motherId);
        Map<String, Object> info = new HashMap<>();
        info.put("motherId", motherId);
        info.put("expectedDeliveryDate", pregOpt.map(Pregnancy::getDueDate).orElse("TBD"));
        info.put("status", pregOpt.map(Pregnancy::getStatus).orElse("Active"));
        return ResponseEntity.ok(info);
    }

    @GetMapping("/{id}/health-advice")
    public ResponseEntity<?> getHealthAdviceForMother(@PathVariable("id") int motherId) {
        return ResponseEntity.ok(midwifeService.getMotherHealthAdvice(motherId));
    }

    @GetMapping("/{motherId}/medications")
    public ResponseEntity<List<Map<String, Object>>> getMedications(@PathVariable("motherId") int motherId) {
        List<Appointment> appointments = appointmentRepository.findByMotherId(motherId);
        List<Reminder> motherReminders = reminderRepository.findByMotherId(motherId);
        Map<Integer, Reminder> reminderByPrescription = new HashMap<>();
        for (Reminder r : motherReminders) {
            if (r.getPrescriptionId() != null) {
                reminderByPrescription.putIfAbsent(r.getPrescriptionId(), r);
            }
        }

        List<Map<String, Object>> meds = new ArrayList<>();
        for (Appointment app : appointments) {
            Optional<Diagnosis> diagOpt = diagnosisRepository.findByAppointmentId(app.getAppointmentId());
            if (diagOpt.isPresent()) {
                List<Prescription> prescriptions = prescriptionRepository.findByDiagnosisId(diagOpt.get().getDiagnosisId());
                for (Prescription p : prescriptions) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("prescriptionId", p.getPrescriptionId());
                    item.put("medicineName", p.getMedicineName());
                    item.put("dosage", p.getDosage());
                    item.put("frequency", p.getFrequency());
                    item.put("duration", p.getDuration());
                    Reminder rem = reminderByPrescription.get(p.getPrescriptionId());
                    if (rem != null) {
                        item.put("reminderId", rem.getReminderId());
                        item.put("reminderDate", rem.getReminderDate());
                        item.put("reminderTime", rem.getReminderTime());
                        item.put("status", rem.getStatus());
                    } else {
                        item.put("reminderId", 0);
                        item.put("status", "Active");
                    }
                    meds.add(item);
                }
            }
        }
        return ResponseEntity.ok(meds);
    }

    @PutMapping("/{motherId}/medications/reminders/{reminderId}/status")
    public ResponseEntity<?> updateMedicationReminderStatus(
            @PathVariable("motherId") int motherId,
            @PathVariable("reminderId") int reminderId,
            @RequestParam String status) {
        Optional<Reminder> opt = reminderRepository.findById(reminderId);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Reminder not found");
        }
        Reminder rem = opt.get();
        rem.setStatus(status);
        reminderRepository.save(rem);
        return ResponseEntity.ok(Map.of("success", true, "status", status));
    }

    @GetMapping("/{id}/assigned-midwife")
    public ResponseEntity<?> getAssignedMidwife(@PathVariable("id") int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);

        if (!pregnantMotherRepository.existsById(motherId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Mother not found"));
        }

        Optional<MotherAssignment> assignmentOpt = motherAssignmentRepository.findByMotherIdAndStatus(motherId, "Active");
        if (assignmentOpt.isEmpty()) {
            assignmentOpt = motherAssignmentRepository.findByMotherId(motherId)
                    .filter(accessControlService::isAssignmentActive);
        }

        if (assignmentOpt.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("assigned", false);
            empty.put("message", "No midwife is currently assigned to your account.");
            return ResponseEntity.ok(empty);
        }

        MotherAssignment assignment = assignmentOpt.get();
        Optional<Midwife> midwifeOpt = midwifeRepository.findById(assignment.getMidwifeId());
        if (midwifeOpt.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("assigned", false);
            empty.put("message", "Assigned midwife record could not be found.");
            return ResponseEntity.ok(empty);
        }

        Midwife midwife = midwifeOpt.get();
        Map<String, Object> res = new HashMap<>();
        res.put("assigned", true);
        res.put("midwifeId", midwife.getMidwifeId());
        res.put("name", midwife.getName());
        res.put("email", midwife.getEmail());
        res.put("phone", midwife.getPhone());
        res.put("area", midwife.getArea());
        res.put("profileImage", midwife.getProfileImage());
        res.put("assignedDate", assignment.getAssignedDate());
        res.put("status", assignment.getStatus() != null ? assignment.getStatus() : "Active");
        return ResponseEntity.ok(res);
    }

    @PutMapping("/{id}/profile")
    public ResponseEntity<?> updateMotherProfile(@PathVariable("id") int motherId, @RequestBody Map<String, String> body) {
        accessControlService.verifyMotherSelfOrClinicalWrite(motherId, false);
        Optional<PregnantMother> motherOpt = pregnantMotherRepository.findById(motherId);
        if (motherOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Mother not found"));
        }
        PregnantMother mother = motherOpt.get();
        if (body != null) {
            if (body.get("name") != null && !body.get("name").trim().isEmpty()) {
                mother.setName(body.get("name").trim());
            }
            if (body.get("phone") != null) {
                mother.setPhone(body.get("phone").trim());
            }
            if (body.get("address") != null) {
                mother.setAddress(body.get("address").trim());
            }
        }
        pregnantMotherRepository.save(mother);
        if (mother.getUser() != null) {
            User u = mother.getUser();
            u.setName(mother.getName());
            u.setPhone(mother.getPhone());
            u.setAddress(mother.getAddress());
            userRepository.save(u);
        }
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("motherId", motherId);
        res.put("name", mother.getName());
        res.put("email", mother.getEmail());
        res.put("phone", mother.getPhone());
        res.put("address", mother.getAddress());
        return ResponseEntity.ok(res);
    }

    @PutMapping("/{id}/photo")
    public ResponseEntity<?> updateMotherPhoto(@PathVariable("id") int motherId, @RequestBody Map<String, String> body) {
        accessControlService.verifyMotherReadAccess(motherId);
        Optional<PregnantMother> motherOpt = pregnantMotherRepository.findById(motherId);
        if (motherOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Mother not found"));
        }
        PregnantMother mother = motherOpt.get();
        String photoUrl = body != null ? body.get("photoUrl") : "";
        mother.setPhotoUrl(photoUrl != null ? photoUrl : "");
        pregnantMotherRepository.save(mother);
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("motherId", motherId);
        res.put("photoUrl", mother.getPhotoUrl());
        return ResponseEntity.ok(res);
    }
}
