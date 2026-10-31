package com.nibm.mothercare.controller;

import com.nibm.mothercare.dto.SymptomReportRequest;
import com.nibm.mothercare.dto.SymptomReportViewDto;
import com.nibm.mothercare.entity.SymptomReport;
import com.nibm.mothercare.service.SymptomReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/symptoms")
public class SymptomReportController {

    private final SymptomReportService symptomReportService;

    public SymptomReportController(SymptomReportService symptomReportService) {
        this.symptomReportService = symptomReportService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> submitSymptom(@RequestBody SymptomReportRequest request) {
        return ResponseEntity.ok(symptomReportService.submitSymptom(request));
    }

    @GetMapping("/mother/{motherId}")
    public ResponseEntity<List<SymptomReport>> getMotherSymptoms(@PathVariable int motherId) {
        return ResponseEntity.ok(symptomReportService.getMotherSymptoms(motherId));
    }

    @GetMapping("/midwife/assigned")
    public ResponseEntity<List<SymptomReportViewDto>> getMidwifeAssignedSymptoms() {
        return ResponseEntity.ok(symptomReportService.getAssignedMidwifeSymptoms());
    }

    @GetMapping("/doctor")
    public ResponseEntity<List<SymptomReportViewDto>> getDoctorSymptoms(
            @RequestParam(value = "motherId", required = false) Integer motherId) {
        return ResponseEntity.ok(symptomReportService.getDoctorSymptoms(motherId));
    }

    @PutMapping("/{symptomId}/review")
    public ResponseEntity<SymptomReport> reviewSymptom(
            @PathVariable int symptomId,
            @RequestBody(required = false) Map<String, String> body) {
        String notes = body != null ? body.get("notes") : null;
        return ResponseEntity.ok(symptomReportService.markReviewed(symptomId, notes));
    }
}
