package com.nibm.mothercare.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "medical_report")
public class MedicalReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Integer reportId;

    @Column(name = "doctor_id", nullable = false)
    private Integer doctorId;

    @Column(name = "mother_id", nullable = false)
    private Integer motherId;

    @Column(name = "report_title")
    private String reportTitle;

    @Column(name = "report_file")
    private String reportFile;

    @Column(name = "upload_date")
    private String uploadDate;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "original_file_name")
    private String originalFileName;

    @Column(name = "uploaded_by")
    private String uploadedBy;

    public Integer getReportId() {
        return reportId;
    }

    public Integer getDoctorId() {
        return doctorId;
    }

    public Integer getMotherId() {
        return motherId;
    }

    public String getReportTitle() {
        return reportTitle;
    }

    public String getReportFile() {
        return reportFile;
    }

    public String getUploadDate() {
        return uploadDate;
    }

    public String getDescription() {
        return description;
    }

    public String getFileType() {
        return fileType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }

    public void setDoctorId(Integer doctorId) {
        this.doctorId = doctorId;
    }

    public void setMotherId(Integer motherId) {
        this.motherId = motherId;
    }

    public void setReportTitle(String reportTitle) {
        this.reportTitle = reportTitle;
    }

    public void setReportFile(String reportFile) {
        this.reportFile = reportFile;
    }

    public void setUploadDate(String uploadDate) {
        this.uploadDate = uploadDate;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public void setUploadedBy(String uploadedBy) {
        this.uploadedBy = uploadedBy;
    }
}