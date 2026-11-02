package com.nibm.mothercare.controller;

import com.nibm.mothercare.entity.MedicalReport;
import com.nibm.mothercare.service.MedicalReportService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medical-reports")
public class MedicalReportController {

    private final MedicalReportService medicalReportService;

    public MedicalReportController(MedicalReportService medicalReportService) {
        this.medicalReportService = medicalReportService;
    }

    @GetMapping("/mother/{motherId}")
    public ResponseEntity<List<MedicalReport>> getMedicalReports(@PathVariable int motherId) {
        return ResponseEntity.ok(medicalReportService.getReportsForMother(motherId));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MedicalReport> uploadMedicalReport(
            @RequestParam(value = "motherId", required = false) Integer motherId,
            @RequestParam("reportTitle") String reportTitle,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("file") MultipartFile file) {
        MedicalReport saved = medicalReportService.uploadMotherReport(motherId, reportTitle, description, file);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{reportId}/file")
    public ResponseEntity<Resource> getMedicalReportFile(
            @PathVariable int reportId,
            @RequestParam(value = "download", defaultValue = "false") boolean download) {
        MedicalReportService.LoadedReportFile loaded = medicalReportService.loadReportFile(reportId);
        ContentDisposition disposition = (download ? ContentDisposition.attachment() : ContentDisposition.inline())
                .filename(loaded.fileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(loaded.mediaType())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(loaded.resource());
    }

    @DeleteMapping("/{reportId}")
    public ResponseEntity<Map<String, Object>> deleteMedicalReport(@PathVariable int reportId) {
        medicalReportService.deleteReport(reportId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Medical report deleted"));
    }
}
