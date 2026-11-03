package com.nibm.mothercare.controller;

import com.nibm.mothercare.dto.AppointmentDto;
import com.nibm.mothercare.dto.DiagnosisRequest;
import com.nibm.mothercare.dto.DoctorStatsDto;
import com.nibm.mothercare.dto.MotherDto;
import com.nibm.mothercare.dto.PatientDossierDto;
import com.nibm.mothercare.entity.*;
import com.nibm.mothercare.service.DoctorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping("/stats")
    public ResponseEntity<DoctorStatsDto> getStats(@RequestParam(required = false) Integer doctorId) {
        return ResponseEntity.ok(doctorService.getDoctorStats(doctorId));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDto>> getAppointments(@RequestParam(required = false) Integer doctorId) {
        return ResponseEntity.ok(doctorService.getDoctorAppointments(doctorId));
    }

    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<Appointment> updateAppointmentStatus(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (status == null) status = "Confirmed";
        return ResponseEntity.ok(doctorService.updateAppointmentStatus(id, status));
    }

    @GetMapping("/patients")
    public ResponseEntity<List<MotherDto>> getPatients(@RequestParam(required = false) Integer doctorId) {
        return ResponseEntity.ok(doctorService.getDoctorPatients(doctorId));
    }

    @GetMapping("/patients/{motherId}/dossier")
    public ResponseEntity<PatientDossierDto> getPatientDossier(@PathVariable Integer motherId) {
        return ResponseEntity.ok(doctorService.getPatientDossier(motherId));
    }

    @PutMapping("/patients/{motherId}/risk-status")
    public ResponseEntity<Map<String, Object>> updatePatientRiskStatus(
            @PathVariable Integer motherId,
            @RequestBody Map<String, String> body) {
        String status = body != null ? body.get("status") : null;
        return ResponseEntity.ok(doctorService.updatePatientRiskStatus(motherId, status));
    }

    @PostMapping("/diagnoses")
    public ResponseEntity<PatientDossierDto.DiagnosisDetail> createDiagnosis(@RequestBody DiagnosisRequest req) {
        return ResponseEntity.ok(doctorService.createDiagnosis(req));
    }

    @GetMapping("/diagnoses/{appointmentId}")
    public ResponseEntity<PatientDossierDto.DiagnosisDetail> getDiagnosis(@PathVariable Integer appointmentId) {
        return doctorService.getDiagnosisForAppointment(appointmentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/reports")
    public ResponseEntity<List<MedicalReport>> getMedicalReports(
            @RequestParam(required = false) Integer motherId,
            @RequestParam(required = false) Integer doctorId) {
        return ResponseEntity.ok(doctorService.getMedicalReports(motherId, doctorId));
    }

    @PostMapping("/reports")
    public ResponseEntity<MedicalReport> saveMedicalReport(@RequestBody MedicalReport report) {
        return ResponseEntity.ok(doctorService.saveMedicalReport(report));
    }

    @DeleteMapping("/reports/{id}")
    public ResponseEntity<Map<String, Object>> deleteMedicalReport(@PathVariable Integer id) {
        doctorService.deleteMedicalReport(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Report deleted"));
    }

    @PostMapping("/health-records")
    public ResponseEntity<HealthRecord> addHealthRecord(@RequestBody HealthRecord record) {
        return ResponseEntity.ok(doctorService.addHealthRecord(record));
    }

    @PostMapping("/baby-growth")
    public ResponseEntity<BabyGrowth> addBabyGrowth(@RequestBody BabyGrowth growth) {
        return ResponseEntity.ok(doctorService.addBabyGrowth(growth));
    }

    @PostMapping("/vaccinations")
    public ResponseEntity<Vaccination> addVaccination(@RequestBody Vaccination vaccination) {
        return ResponseEntity.ok(doctorService.addVaccination(vaccination));
    }

    @PostMapping("/notifications")
    public ResponseEntity<Notification> sendNotification(@RequestBody Notification notification) {
        return ResponseEntity.ok(doctorService.sendNotification(notification));
    }

    @GetMapping("/profile/{doctorId}")
    public ResponseEntity<Doctor> getProfile(@PathVariable Integer doctorId) {
        return doctorService.getDoctorProfile(doctorId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/profile/{doctorId}")
    public ResponseEntity<Doctor> updateProfile(@PathVariable Integer doctorId, @RequestBody Doctor doctor) {
        return ResponseEntity.ok(doctorService.updateDoctorProfile(doctorId, doctor));
    }
}
