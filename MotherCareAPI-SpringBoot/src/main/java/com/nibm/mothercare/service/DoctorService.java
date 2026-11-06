package com.nibm.mothercare.service;

import com.nibm.mothercare.dto.AppointmentDto;
import com.nibm.mothercare.dto.DiagnosisRequest;
import com.nibm.mothercare.dto.DoctorStatsDto;
import com.nibm.mothercare.dto.MotherDto;
import com.nibm.mothercare.dto.PatientDossierDto;
import com.nibm.mothercare.entity.*;
import com.nibm.mothercare.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final PregnantMotherRepository motherRepository;
    private final PregnancyRepository pregnancyRepository;
    private final HealthRecordRepository healthRecordRepository;
    private final BabyGrowthRepository babyGrowthRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicalReportRepository medicalReportRepository;
    private final VaccinationRepository vaccinationRepository;
    private final NotificationRepository notificationRepository;
    private final MotherAssignmentRepository assignmentRepository;
    private final MidwifeRepository midwifeRepository;
    private final SymptomReportRepository symptomReportRepository;

    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         PregnantMotherRepository motherRepository,
                         PregnancyRepository pregnancyRepository,
                         HealthRecordRepository healthRecordRepository,
                         BabyGrowthRepository babyGrowthRepository,
                         DiagnosisRepository diagnosisRepository,
                         PrescriptionRepository prescriptionRepository,
                         MedicalReportRepository medicalReportRepository,
                         VaccinationRepository vaccinationRepository,
                         NotificationRepository notificationRepository,
                         MotherAssignmentRepository assignmentRepository,
                         MidwifeRepository midwifeRepository,
                         SymptomReportRepository symptomReportRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.motherRepository = motherRepository;
        this.pregnancyRepository = pregnancyRepository;
        this.healthRecordRepository = healthRecordRepository;
        this.babyGrowthRepository = babyGrowthRepository;
        this.diagnosisRepository = diagnosisRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.medicalReportRepository = medicalReportRepository;
        this.vaccinationRepository = vaccinationRepository;
        this.notificationRepository = notificationRepository;
        this.assignmentRepository = assignmentRepository;
        this.midwifeRepository = midwifeRepository;
        this.symptomReportRepository = symptomReportRepository;
    }

    public DoctorStatsDto getDoctorStats(Integer doctorId) {
        DoctorStatsDto dto = new DoctorStatsDto();
        List<AppointmentDto> appointments = getDoctorAppointments(doctorId);

        dto.setTotalAssignedAppointments(appointments.size());

        String today = LocalDate.now().toString();
        long todayCount = appointments.stream()
                .filter(a -> today.equals(a.getAppointmentDate()))
                .count();
        dto.setTodayAppointmentsCount(todayCount);

        long pendingCount = appointments.stream()
                .filter(a -> "Pending".equalsIgnoreCase(a.getStatus()))
                .count();
        dto.setPendingAppointmentsCount(pendingCount);

        long completedCount = appointments.stream()
                .filter(a -> "Completed".equalsIgnoreCase(a.getStatus()))
                .count();
        dto.setCompletedAppointmentsCount(completedCount);

        List<MotherDto> patients = getDoctorPatients(doctorId);
        long highRiskCount = patients.stream()
                .filter(p -> "High Risk".equalsIgnoreCase(p.getPregnancyStatus()))
                .count();
        dto.setHighRiskPatientsCount(highRiskCount);

        dto.setUpcomingAppointments(appointments.stream().limit(5).collect(Collectors.toList()));
        dto.setAssignedPatients(patients);

        return dto;
    }

    public List<AppointmentDto> getDoctorAppointments(Integer doctorId) {
        List<Appointment> list;
        if (doctorId != null && doctorId > 0) {
            list = appointmentRepository.findByDoctorIdOrderByAppointmentDateDescAppointmentTimeDesc(doctorId);
        } else {
            list = appointmentRepository.findAllByOrderByAppointmentDateDescAppointmentTimeDesc();
        }

        Map<Integer, PregnantMother> motherMap = motherRepository.findAll().stream()
                .collect(Collectors.toMap(PregnantMother::getMotherId, m -> m, (a, b) -> a));
        Map<Integer, Doctor> docMap = doctorRepository.findAll().stream()
                .collect(Collectors.toMap(Doctor::getDoctorId, d -> d, (a, b) -> a));

        return list.stream().map(a -> {
            AppointmentDto dto = new AppointmentDto();
            dto.setAppointmentId(a.getAppointmentId());
            dto.setMotherId(a.getMotherId());
            dto.setDoctorId(a.getDoctorId());
            dto.setAppointmentDate(a.getAppointmentDate());
            dto.setAppointmentTime(a.getAppointmentTime());
            dto.setReason(a.getReason());
            dto.setStatus(a.getStatus());

            PregnantMother m = motherMap.get(a.getMotherId());
            if (m != null) {
                dto.setMotherName(m.getName());
                dto.setMotherPhone(m.getPhone());
            }

            Doctor d = docMap.get(a.getDoctorId());
            if (d != null) {
                dto.setDoctorName(d.getName());
                dto.setDoctorSpecialization(d.getSpecialization());
            }

            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public Appointment updateAppointmentStatus(Integer appointmentId, String status) {
        Appointment app = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found: " + appointmentId));
        app.setStatus(status);
        Appointment saved = appointmentRepository.save(app);

        String doctorName = doctorRepository.findById(saved.getDoctorId())
                .map(Doctor::getName)
                .orElse("your doctor");
        createNotificationForMother(
                saved.getMotherId(),
                "Appointment " + status,
                "Your appointment with " + doctorName + " on "
                        + saved.getAppointmentDate() + " at " + saved.getAppointmentTime()
                        + " is now " + status + ".",
                "APPOINTMENT"
        );
        return saved;
    }

    public List<MotherDto> getDoctorPatients(Integer doctorId) {
        // Collect mother IDs from doctor's appointments
        Set<Integer> motherIds = new HashSet<>();
        if (doctorId != null && doctorId > 0) {
            appointmentRepository.findByDoctorId(doctorId).forEach(a -> motherIds.add(a.getMotherId()));
        }

        List<PregnantMother> mothers = motherRepository.findAll();
        // If doctor has specific appointments, prioritize them, else show all
        if (!motherIds.isEmpty()) {
            mothers = mothers.stream().filter(m -> motherIds.contains(m.getMotherId())).collect(Collectors.toList());
        }

        Map<Integer, Midwife> midwifeMap = midwifeRepository.findAll().stream()
                .collect(Collectors.toMap(Midwife::getMidwifeId, m -> m, (a, b) -> a));

        return mothers.stream().map(m -> {
            MotherDto dto = new MotherDto();
            dto.setMotherId(m.getMotherId());
            dto.setName(m.getName());
            dto.setEmail(m.getEmail());
            dto.setPhone(m.getPhone());
            dto.setAddress(m.getAddress());
            dto.setDateOfBirth(m.getDateOfBirth());
            dto.setNic(m.getNic());
            dto.setBloodGroup(m.getBloodGroup());
            dto.setPhotoUrl(m.getPhotoUrl());
            dto.setRegisteredAt(m.getRegisteredAt());

            pregnancyRepository.findByMotherId(m.getMotherId()).ifPresent(p -> {
                dto.setPregnancyId(p.getPregnancyId());
                dto.setStartDate(p.getStartDate());
                dto.setDueDate(p.getDueDate());
                dto.setCurrentWeek(p.getCurrentWeek());
                dto.setPregnancyStatus(p.getStatus());
            });

            assignmentRepository.findByMotherId(m.getMotherId()).ifPresent(a -> {
                dto.setMidwifeId(a.getMidwifeId());
                Midwife mw = midwifeMap.get(a.getMidwifeId());
                if (mw != null) {
                    dto.setMidwifeName(mw.getName());
                    dto.setMidwifeArea(mw.getArea());
                }
            });

            return dto;
        }).collect(Collectors.toList());
    }

    public PatientDossierDto getPatientDossier(Integer motherId) {
        PregnantMother mother = motherRepository.findById(motherId)
                .orElseThrow(() -> new RuntimeException("Mother not found: " + motherId));

        PatientDossierDto dossier = new PatientDossierDto();

        MotherDto motherDto = new MotherDto();
        motherDto.setMotherId(mother.getMotherId());
        motherDto.setName(mother.getName());
        motherDto.setEmail(mother.getEmail());
        motherDto.setPhone(mother.getPhone());
        motherDto.setAddress(mother.getAddress());
        motherDto.setDateOfBirth(mother.getDateOfBirth());
        motherDto.setNic(mother.getNic());
        motherDto.setBloodGroup(mother.getBloodGroup());
        motherDto.setPhotoUrl(mother.getPhotoUrl());
        motherDto.setRegisteredAt(mother.getRegisteredAt());

        Pregnancy pregnancy = pregnancyRepository.findByMotherId(motherId).orElse(null);
        if (pregnancy != null) {
            motherDto.setPregnancyId(pregnancy.getPregnancyId());
            motherDto.setStartDate(pregnancy.getStartDate());
            motherDto.setDueDate(pregnancy.getDueDate());
            motherDto.setCurrentWeek(pregnancy.getCurrentWeek());
            motherDto.setPregnancyStatus(pregnancy.getStatus());

            dossier.setPregnancy(pregnancy);
            dossier.setHealthRecords(healthRecordRepository.findByPregnancyIdOrderByRecordDateDesc(pregnancy.getPregnancyId()));
            dossier.setBabyGrowths(babyGrowthRepository.findByPregnancyIdOrderByWeekAsc(pregnancy.getPregnancyId()));
        } else {
            dossier.setHealthRecords(Collections.emptyList());
            dossier.setBabyGrowths(Collections.emptyList());
        }

        assignmentRepository.findByMotherId(motherId).ifPresent(a -> {
            motherDto.setMidwifeId(a.getMidwifeId());
            midwifeRepository.findById(a.getMidwifeId()).ifPresent(mw -> {
                motherDto.setMidwifeName(mw.getName());
                motherDto.setMidwifeArea(mw.getArea());
            });
        });

        dossier.setMother(motherDto);

        // Medical Reports
        dossier.setMedicalReports(medicalReportRepository.findByMotherIdOrderByUploadDateDescReportIdDesc(motherId));

        // Symptom Reports
        dossier.setSymptomReports(symptomReportRepository.findByMotherIdOrderByReportedDateDescSymptomIdDesc(motherId));

        // Vaccinations
        dossier.setVaccinations(vaccinationRepository.findByMotherIdOrderByVaccinationDateDesc(motherId));

        // Appointments
        List<Appointment> motherApps = appointmentRepository.findByMotherId(motherId);
        Map<Integer, Doctor> docMap = doctorRepository.findAll().stream()
                .collect(Collectors.toMap(Doctor::getDoctorId, d -> d, (a, b) -> a));

        List<AppointmentDto> appDtos = motherApps.stream().map(a -> {
            AppointmentDto dto = new AppointmentDto();
            dto.setAppointmentId(a.getAppointmentId());
            dto.setMotherId(a.getMotherId());
            dto.setDoctorId(a.getDoctorId());
            dto.setAppointmentDate(a.getAppointmentDate());
            dto.setAppointmentTime(a.getAppointmentTime());
            dto.setReason(a.getReason());
            dto.setStatus(a.getStatus());
            dto.setMotherName(mother.getName());
            Doctor d = docMap.get(a.getDoctorId());
            if (d != null) {
                dto.setDoctorName(d.getName());
                dto.setDoctorSpecialization(d.getSpecialization());
            }
            return dto;
        }).collect(Collectors.toList());
        dossier.setAppointments(appDtos);

        // Diagnoses + prescriptions
        List<PatientDossierDto.DiagnosisDetail> diagnosisDetails = new ArrayList<>();
        for (Appointment a : motherApps) {
            diagnosisRepository.findByAppointmentId(a.getAppointmentId()).ifPresent(diag -> {
                List<Prescription> rxList = prescriptionRepository.findByDiagnosisId(diag.getDiagnosisId());
                diagnosisDetails.add(new PatientDossierDto.DiagnosisDetail(diag, rxList));
            });
        }
        dossier.setDiagnoses(diagnosisDetails);

        return dossier;
    }

    // ─── Diagnosis & Prescription ──────────────────────────────────────────

    @Transactional
    public PatientDossierDto.DiagnosisDetail createDiagnosis(DiagnosisRequest req) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String diagDate = (req.getDiagnosisDate() != null && !req.getDiagnosisDate().isEmpty())
                ? req.getDiagnosisDate() : now;

        Diagnosis diagnosis = diagnosisRepository.findByAppointmentId(req.getAppointmentId())
                .orElseGet(Diagnosis::new);

        diagnosis.setAppointmentId(req.getAppointmentId());
        diagnosis.setDoctorId(req.getDoctorId());
        diagnosis.setDiagnosis(req.getDiagnosis());
        diagnosis.setNotes(req.getNotes());
        diagnosis.setDiagnosisDate(diagDate);
        diagnosis = diagnosisRepository.save(diagnosis);

        // Mark appointment as Completed
        Optional<Appointment> apptOpt = appointmentRepository.findById(req.getAppointmentId());
        apptOpt.ifPresent(a -> {
            a.setStatus("Completed");
            appointmentRepository.save(a);
        });

        // Clear existing prescriptions if updating
        prescriptionRepository.deleteByDiagnosisId(diagnosis.getDiagnosisId());

        List<Prescription> savedRx = new ArrayList<>();
        if (req.getPrescriptions() != null) {
            for (DiagnosisRequest.PrescriptionItem item : req.getPrescriptions()) {
                if (item.getMedicineName() != null && !item.getMedicineName().trim().isEmpty()) {
                    Prescription rx = new Prescription();
                    rx.setDiagnosisId(diagnosis.getDiagnosisId());
                    rx.setMedicineName(item.getMedicineName());
                    rx.setDosage(item.getDosage());
                    rx.setFrequency(item.getFrequency());
                    rx.setDuration(item.getDuration());
                    savedRx.add(prescriptionRepository.save(rx));
                }
            }
        }

        if (!savedRx.isEmpty() && apptOpt.isPresent()) {
            String medsSummary = savedRx.stream()
                    .map(Prescription::getMedicineName)
                    .collect(Collectors.joining(", "));
            createNotificationForMother(
                    apptOpt.get().getMotherId(),
                    "New Daily Medication Prescribed",
                    "Your doctor prescribed: " + medsSummary + ". Please check your Medication schedule.",
                    "MEDICATION"
            );
        }

        return new PatientDossierDto.DiagnosisDetail(diagnosis, savedRx);
    }

    public Optional<PatientDossierDto.DiagnosisDetail> getDiagnosisForAppointment(Integer appointmentId) {
        return diagnosisRepository.findByAppointmentId(appointmentId).map(d -> {
            List<Prescription> rx = prescriptionRepository.findByDiagnosisId(d.getDiagnosisId());
            return new PatientDossierDto.DiagnosisDetail(d, rx);
        });
    }

    // ─── Medical Reports ──────────────────────────────────────────────────

    public List<MedicalReport> getMedicalReports(Integer motherId, Integer doctorId) {
        if (motherId != null) {
            return medicalReportRepository.findByMotherIdOrderByUploadDateDesc(motherId);
        } else if (doctorId != null) {
            return medicalReportRepository.findByDoctorId(doctorId);
        }
        return medicalReportRepository.findAll();
    }

    @Transactional
    public MedicalReport saveMedicalReport(MedicalReport report) {
        if (report.getUploadDate() == null || report.getUploadDate().isEmpty()) {
            report.setUploadDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        return medicalReportRepository.save(report);
    }

    @Transactional
    public void deleteMedicalReport(Integer reportId) {
        medicalReportRepository.deleteById(reportId);
    }

    // ─── Health Progress Monitoring ───────────────────────────────────────

    @Transactional
    public HealthRecord addHealthRecord(HealthRecord record) {
        if (record.getRecordDate() == null || record.getRecordDate().isEmpty()) {
            record.setRecordDate(LocalDate.now().toString());
        }
        return healthRecordRepository.save(record);
    }

    @Transactional
    public BabyGrowth addBabyGrowth(BabyGrowth growth) {
        BabyGrowth saved = babyGrowthRepository.save(growth);
        if (saved.getPregnancyId() != null) {
            pregnancyRepository.findById(saved.getPregnancyId()).ifPresent(pregnancy -> {
                if (saved.getWeek() != null && saved.getWeek() >= 1 && saved.getWeek() <= 42
                        && (pregnancy.getCurrentWeek() == null || saved.getWeek() > pregnancy.getCurrentWeek())) {
                    pregnancy.setCurrentWeek(saved.getWeek());
                    pregnancyRepository.save(pregnancy);
                }
                StringBuilder summary = new StringBuilder();
                if (saved.getWeek() != null) {
                    summary.append("Week ").append(saved.getWeek()).append(" milestone recorded");
                } else {
                    summary.append("New baby growth milestone recorded");
                }
                if (saved.getWeight() != null && saved.getWeight() > 0) {
                    summary.append(" • Weight: ").append(String.format(Locale.US, "%.0f g", saved.getWeight()));
                }
                if (saved.getLength() != null && saved.getLength() > 0) {
                    summary.append(" • Length: ").append(String.format(Locale.US, "%.1f cm", saved.getLength()));
                }
                createNotificationForMother(
                        pregnancy.getMotherId(),
                        "Baby Growth Updated",
                        summary.toString(),
                        "BABY_GROWTH"
                );
            });
        }
        return saved;
    }

    @Transactional
    public Vaccination addVaccination(Vaccination vaccination) {
        Vaccination saved = vaccinationRepository.save(vaccination);
        String dueDate = (saved.getNextDate() != null && !saved.getNextDate().isEmpty())
                ? saved.getNextDate()
                : saved.getVaccinationDate();
        createNotificationForMother(
                saved.getMotherId(),
                "Vaccination Scheduled",
                "Vaccination: " + saved.getVaccineName() + " (" + saved.getStatus() + ") - Date: " + dueDate,
                "VACCINATION"
        );
        return saved;
    }

    private void createNotificationForMother(Integer motherId, String title, String message, String type) {
        if (motherId == null || motherId <= 0) return;
        Notification n = new Notification();
        n.setMotherId(motherId);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        n.setIsRead(false);
        notificationRepository.save(n);
    }

    // ─── Healthcare Notifications ─────────────────────────────────────────

    @Transactional
    public Notification sendNotification(Notification notification) {
        if (notification.getCreatedAt() == null || notification.getCreatedAt().isEmpty()) {
            notification.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        if (notification.getIsRead() == null) {
            notification.setIsRead(false);
        }
        return notificationRepository.save(notification);
    }

    // ─── Doctor Profile ───────────────────────────────────────────────────

    @Transactional
    public Map<String, Object> updatePatientRiskStatus(Integer motherId, String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            throw new IllegalArgumentException("Pregnancy status is required.");
        }
        List<String> allowed = List.of("Active", "High Risk", "Approaching Delivery", "Delivered");
        String normalized = allowed.stream()
                .filter(s -> s.equalsIgnoreCase(rawStatus.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid status. Allowed: Active, High Risk, Approaching Delivery, Delivered"));

        motherRepository.findById(motherId)
                .orElseThrow(() -> new RuntimeException("Mother not found: " + motherId));

        Pregnancy pregnancy = pregnancyRepository.findByMotherId(motherId)
                .orElseGet(() -> {
                    Pregnancy p = new Pregnancy();
                    p.setMotherId(motherId);
                    p.setStartDate(LocalDate.now().toString());
                    p.setCurrentWeek(1);
                    return p;
                });
        pregnancy.setStatus(normalized);
        pregnancyRepository.save(pregnancy);

        return Map.of(
                "success", true,
                "motherId", motherId,
                "status", normalized
        );
    }

    public Optional<Doctor> getDoctorProfile(Integer doctorId) {
        return doctorRepository.findById(doctorId);
    }

    @Transactional
    public Doctor updateDoctorProfile(Integer doctorId, Doctor update) {
        Doctor existing = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found: " + doctorId));
        existing.setName(update.getName());
        existing.setPhone(update.getPhone());
        existing.setSpecialization(update.getSpecialization());
        if (update.getPhotoUrl() != null) {
            existing.setPhotoUrl(update.getPhotoUrl());
        }
        return doctorRepository.save(existing);
    }
}
