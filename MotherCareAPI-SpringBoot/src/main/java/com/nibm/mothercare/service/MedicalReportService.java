package com.nibm.mothercare.service;

import com.nibm.mothercare.entity.MedicalReport;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.repository.MedicalReportRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class MedicalReportService {

    public static final long MAX_FILE_SIZE_BYTES = 10L * 1024L * 1024L; // 10 MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "jpg", "jpeg", "png");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/jpg",
            "image/png",
            "application/octet-stream"
    );

    private final MedicalReportRepository medicalReportRepository;
    private final PregnantMotherRepository motherRepository;
    private final AccessControlService accessControlService;
    private final Path uploadRootDir;
    private final Path fallbackUploadRootDir;

    public MedicalReportService(
            MedicalReportRepository medicalReportRepository,
            PregnantMotherRepository motherRepository,
            AccessControlService accessControlService,
            @Value("${app.upload.medical-reports-dir:uploads/medical-reports}") String uploadDir) {
        this.medicalReportRepository = medicalReportRepository;
        this.motherRepository = motherRepository;
        this.accessControlService = accessControlService;
        this.uploadRootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.fallbackUploadRootDir = Paths.get("MotherCareAPI-SpringBoot").resolve(uploadDir).toAbsolutePath().normalize();
    }

    public List<MedicalReport> getReportsForMother(int motherId) {
        accessControlService.verifyMotherReadAccess(motherId);
        return medicalReportRepository.findByMotherIdOrderByUploadDateDescReportIdDesc(motherId);
    }

    @Transactional
    public MedicalReport uploadMotherReport(
            Integer requestedMotherId,
            String reportTitle,
            String description,
            MultipartFile file) {

        int resolvedMotherId;
        String uploaderRole;
        if (accessControlService.hasRole("MOTHER") || accessControlService.hasRole("PREGNANT_MOTHER")) {
            PregnantMother currentMother = accessControlService.resolveCurrentMother();
            if (requestedMotherId != null && requestedMotherId > 0
                    && !currentMother.getMotherId().equals(requestedMotherId)) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You can only upload medical reports for your own account");
            }
            resolvedMotherId = currentMother.getMotherId();
            uploaderRole = "MOTHER";
        } else {
            accessControlService.verifyMotherSelfOrClinicalWrite(
                    requestedMotherId != null ? requestedMotherId : -1, true);
            if (requestedMotherId == null || requestedMotherId <= 0) {
                throw new IllegalArgumentException("Valid motherId is required");
            }
            if (!motherRepository.existsById(requestedMotherId)) {
                throw new RuntimeException("Mother not found: " + requestedMotherId);
            }
            resolvedMotherId = requestedMotherId;
            uploaderRole = accessControlService.hasRole("DOCTOR") ? "DOCTOR" : "ADMIN";
        }

        if (reportTitle == null || reportTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Report title is required");
        }
        String cleanTitle = reportTitle.trim();
        if (cleanTitle.length() > 200) {
            throw new IllegalArgumentException("Report title must be 200 characters or fewer");
        }

        String cleanDescription = description != null ? description.trim() : "";
        if (cleanDescription.length() > 1000) {
            throw new IllegalArgumentException("Description must be 1000 characters or fewer");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a PDF or image file to upload");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File size exceeds maximum limit of 10 MB");
        }

        String originalName = file.getOriginalFilename() != null
                ? Paths.get(file.getOriginalFilename()).getFileName().toString()
                : "report";
        String extension = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Unsupported file type. Only PDF, JPG, JPEG, and PNG files are allowed");
        }

        String contentType = file.getContentType() != null
                ? file.getContentType().toLowerCase(Locale.ROOT).trim()
                : "";
        if (!contentType.isEmpty() && !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Unsupported file MIME type: " + contentType);
        }

        validateFileSignature(file, extension);

        String sanitizedBase = sanitizeFilename(stripExtension(originalName));
        String storedFileName = UUID.randomUUID() + "_" + sanitizedBase + "." + extension;

        try {
            Files.createDirectories(uploadRootDir);
            Path targetPath = uploadRootDir.resolve(storedFileName).normalize();
            if (!targetPath.startsWith(uploadRootDir)) {
                throw new IllegalArgumentException("Invalid file path");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store uploaded medical report", ex);
        }

        MedicalReport report = new MedicalReport();
        report.setMotherId(resolvedMotherId);
        report.setDoctorId(0);
        report.setReportTitle(cleanTitle);
        report.setDescription(cleanDescription);
        report.setReportFile(storedFileName);
        report.setOriginalFileName(originalName);
        report.setFileType(extension.toUpperCase(Locale.ROOT));
        report.setFileSize(file.getSize());
        report.setUploadedBy(uploaderRole);
        report.setUploadDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        return medicalReportRepository.save(report);
    }

    public LoadedReportFile loadReportFile(int reportId) {
        MedicalReport report = medicalReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Medical report not found: " + reportId));

        accessControlService.verifyMotherReadAccess(report.getMotherId());

        String fileRef = report.getReportFile();
        if (fileRef == null || fileRef.trim().isEmpty()) {
            throw new RuntimeException("File not found for this medical report");
        }

        String trimmed = fileRef.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return loadExternalReportFile(report, trimmed);
        }

        Path filePath = resolveLocalReportPath(trimmed);
        if (filePath == null || !Files.exists(filePath)) {
            throw new RuntimeException("Medical report file not found on server");
        }

        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("Medical report file not found or unreadable");
            }
            MediaType mediaType = resolveMediaType(trimmed, report.getFileType());
            String downloadName = report.getOriginalFileName() != null && !report.getOriginalFileName().isBlank()
                    ? report.getOriginalFileName()
                    : trimmed;
            return new LoadedReportFile(resource, mediaType, downloadName);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Medical report file not found: invalid path", e);
        }
    }

    private Path resolveLocalReportPath(String trimmed) {
        Path primary = uploadRootDir.resolve(trimmed).normalize();
        if (primary.startsWith(uploadRootDir) && Files.exists(primary)) {
            return primary;
        }
        Path fallback = fallbackUploadRootDir.resolve(trimmed).normalize();
        if (fallback.startsWith(fallbackUploadRootDir) && Files.exists(fallback)) {
            return fallback;
        }
        return primary.startsWith(uploadRootDir) ? primary : null;
    }

    private LoadedReportFile loadExternalReportFile(MedicalReport report, String urlString) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("User-Agent", "MotherCarePlus/1.0");
            int status = conn.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new RuntimeException("External medical report file not found (HTTP " + status + ")");
            }

            MediaType mediaType = parseExternalMediaType(conn.getContentType(), report);
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (InputStream in = conn.getInputStream()) {
                byte[] chunk = new byte[8192];
                long total = 0;
                int n;
                while ((n = in.read(chunk)) != -1) {
                    total += n;
                    if (total > MAX_FILE_SIZE_BYTES) {
                        throw new IllegalArgumentException("External report file exceeds maximum limit of 10 MB");
                    }
                    buffer.write(chunk, 0, n);
                }
            }

            String downloadName = resolveExternalDownloadName(report, mediaType);
            return new LoadedReportFile(new ByteArrayResource(buffer.toByteArray()), mediaType, downloadName);
        } catch (IOException e) {
            throw new RuntimeException("External medical report file not found: " + e.getMessage(), e);
        }
    }

    private MediaType parseExternalMediaType(String contentTypeHeader, MedicalReport report) {
        if (contentTypeHeader != null && !contentTypeHeader.isBlank()) {
            String base = contentTypeHeader.split(";")[0].trim();
            try {
                MediaType parsed = MediaType.parseMediaType(base);
                if (!MediaType.APPLICATION_OCTET_STREAM.equals(parsed)) {
                    return parsed;
                }
            } catch (Exception ignored) {
            }
        }
        return resolveMediaType(
                report.getOriginalFileName() != null ? report.getOriginalFileName() : "",
                report.getFileType());
    }

    private String resolveExternalDownloadName(MedicalReport report, MediaType mediaType) {
        if (report.getOriginalFileName() != null && !report.getOriginalFileName().isBlank()) {
            return report.getOriginalFileName().trim();
        }
        String base = (report.getReportTitle() != null && !report.getReportTitle().isBlank())
                ? sanitizeFilename(stripExtension(report.getReportTitle().trim()))
                : "medical_report_" + report.getReportId();
        String ext = "pdf";
        if (MediaType.IMAGE_JPEG.equals(mediaType)) {
            ext = "jpg";
        } else if (MediaType.IMAGE_PNG.equals(mediaType)) {
            ext = "png";
        } else if (MediaType.APPLICATION_PDF.equals(mediaType)) {
            ext = "pdf";
        } else if (report.getFileType() != null && !report.getFileType().isBlank()) {
            ext = report.getFileType().trim().toLowerCase(Locale.ROOT);
        }
        return base + "." + ext;
    }

    @Transactional
    public void deleteReport(int reportId) {
        MedicalReport report = medicalReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Medical report not found: " + reportId));

        if (accessControlService.hasRole("MOTHER") || accessControlService.hasRole("PREGNANT_MOTHER")) {
            PregnantMother currentMother = accessControlService.resolveCurrentMother();
            if (!currentMother.getMotherId().equals(report.getMotherId())) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You can only delete your own medical reports");
            }
            if (report.getUploadedBy() != null && !"MOTHER".equalsIgnoreCase(report.getUploadedBy())) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "Doctor-issued clinical reports cannot be deleted by patient");
            }
        } else if (!accessControlService.hasRole("DOCTOR") && !accessControlService.hasRole("ADMIN")) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
        }

        String fileRef = report.getReportFile();
        if (fileRef != null && !fileRef.startsWith("http://") && !fileRef.startsWith("https://")) {
            try {
                Path filePath = uploadRootDir.resolve(fileRef).normalize();
                if (filePath.startsWith(uploadRootDir)) {
                    Files.deleteIfExists(filePath);
                }
            } catch (IOException ignored) {
            }
        }

        medicalReportRepository.delete(report);
    }

    private void validateFileSignature(MultipartFile file, String extension) {
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(8);
            if ("pdf".equals(extension)) {
                boolean isPdf = header.length >= 4
                        && header[0] == '%'
                        && header[1] == 'P'
                        && header[2] == 'D'
                        && header[3] == 'F';
                if (!isPdf) {
                    throw new IllegalArgumentException("Invalid PDF file content");
                }
            } else if ("jpg".equals(extension) || "jpeg".equals(extension)) {
                boolean isJpeg = header.length >= 3
                        && (header[0] & 0xFF) == 0xFF
                        && (header[1] & 0xFF) == 0xD8
                        && (header[2] & 0xFF) == 0xFF;
                if (!isJpeg) {
                    throw new IllegalArgumentException("Invalid JPEG image content");
                }
            } else if ("png".equals(extension)) {
                boolean isPng = header.length >= 8
                        && (header[0] & 0xFF) == 0x89
                        && header[1] == 'P'
                        && header[2] == 'N'
                        && header[3] == 'G';
                if (!isPng) {
                    throw new IllegalArgumentException("Invalid PNG image content");
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Unable to read uploaded file");
        }
    }

    private String extractExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT).trim();
    }

    private String stripExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(0, dot) : filename;
    }

    private String sanitizeFilename(String name) {
        String cleaned = name.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (cleaned.isEmpty()) return "report";
        return cleaned.length() > 60 ? cleaned.substring(0, 60) : cleaned;
    }

    private MediaType resolveMediaType(String filename, String fileType) {
        String ext = extractExtension(filename);
        if (ext.isEmpty() && fileType != null) {
            ext = fileType.toLowerCase(Locale.ROOT);
        }
        return switch (ext) {
            case "pdf" -> MediaType.APPLICATION_PDF;
            case "png" -> MediaType.IMAGE_PNG;
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }

    public record LoadedReportFile(Resource resource, MediaType mediaType, String fileName) {}
}
