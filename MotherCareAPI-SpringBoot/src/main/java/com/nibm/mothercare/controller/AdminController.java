package com.nibm.mothercare.controller;

import com.nibm.mothercare.dto.AdminStatsDto;
import com.nibm.mothercare.dto.AppointmentDto;
import com.nibm.mothercare.dto.MotherDto;
import com.nibm.mothercare.entity.Admin;
import com.nibm.mothercare.entity.Appointment;
import com.nibm.mothercare.entity.Doctor;
import com.nibm.mothercare.entity.Midwife;
import com.nibm.mothercare.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsDto> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }

    // ─── Admin Profile ────────────────────────────────────────────────────

    @GetMapping("/profile/{adminId}")
    public ResponseEntity<Admin> getAdminProfile(@PathVariable Integer adminId) {
        return adminService.getAdminProfile(adminId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/profile/{adminId}")
    public ResponseEntity<Admin> updateAdminProfile(@PathVariable Integer adminId, @RequestBody Admin admin) {
        return ResponseEntity.ok(adminService.updateAdminProfile(adminId, admin));
    }

    // ─── Doctors ──────────────────────────────────────────────────────────

    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> getDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    @PostMapping("/doctors")
    public ResponseEntity<Doctor> createDoctor(@RequestBody Doctor doctor) {
        return ResponseEntity.ok(adminService.createDoctor(doctor));
    }

    @PutMapping("/doctors/{id}")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable Integer id, @RequestBody Doctor doctor) {
        return ResponseEntity.ok(adminService.updateDoctor(id, doctor));
    }

    @DeleteMapping("/doctors/{id}")
    public ResponseEntity<Map<String, Object>> deleteDoctor(@PathVariable Integer id) {
        adminService.deleteDoctor(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Doctor deleted successfully"));
    }

    // ─── Midwives ─────────────────────────────────────────────────────────

    @GetMapping("/midwives")
    public ResponseEntity<List<Midwife>> getMidwives() {
        return ResponseEntity.ok(adminService.getAllMidwives());
    }

    @PostMapping("/midwives")
    public ResponseEntity<Midwife> createMidwife(@RequestBody Midwife midwife) {
        return ResponseEntity.ok(adminService.createMidwife(midwife));
    }

    @PutMapping("/midwives/{id}")
    public ResponseEntity<Midwife> updateMidwife(@PathVariable Integer id, @RequestBody Midwife midwife) {
        return ResponseEntity.ok(adminService.updateMidwife(id, midwife));
    }

    @DeleteMapping("/midwives/{id}")
    public ResponseEntity<Map<String, Object>> deleteMidwife(@PathVariable Integer id) {
        adminService.deleteMidwife(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Midwife deleted successfully"));
    }

    // ─── Mothers ──────────────────────────────────────────────────────────

    @GetMapping("/mothers")
    public ResponseEntity<List<MotherDto>> getMothers() {
        return ResponseEntity.ok(adminService.getAllMothers());
    }

    @PostMapping("/mothers")
    public ResponseEntity<MotherDto> createMother(@RequestBody MotherDto req) {
        return ResponseEntity.ok(adminService.createMother(req));
    }

    @PutMapping("/mothers/{id}")
    public ResponseEntity<MotherDto> updateMother(@PathVariable Integer id, @RequestBody MotherDto req) {
        return ResponseEntity.ok(adminService.updateMother(id, req));
    }

    @DeleteMapping("/mothers/{id}")
    public ResponseEntity<Map<String, Object>> deleteMother(@PathVariable Integer id) {
        adminService.deleteMother(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Mother deleted successfully"));
    }

    @PostMapping("/mothers/{id}/assign-midwife")
    public ResponseEntity<Map<String, Object>> assignMidwife(@PathVariable Integer id, @RequestBody Map<String, Integer> body) {
        Integer midwifeId = body.get("midwifeId");
        if (midwifeId == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "midwifeId is required"));
        }
        adminService.assignMidwife(id, midwifeId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Midwife assigned successfully"));
    }

    // ─── Appointments ─────────────────────────────────────────────────────

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDto>> getAppointments() {
        return ResponseEntity.ok(adminService.getAllAppointments());
    }

    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<Appointment> updateAppointmentStatus(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (status == null) {
            status = "Confirmed";
        }
        return ResponseEntity.ok(adminService.updateAppointmentStatus(id, status));
    }
}
