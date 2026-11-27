package com.nibm.mothercare.pregnantmother;

import com.google.gson.annotations.SerializedName;

public class MedicalReport {
    @SerializedName("reportId")
    private int reportId;

    @SerializedName("doctorId")
    private int doctorId;

    @SerializedName("motherId")
    private int motherId;

    @SerializedName("reportTitle")
    private String reportTitle;

    @SerializedName("reportFile")
    private String reportFile;

    @SerializedName("uploadDate")
    private String uploadDate;

    @SerializedName("description")
    private String description;

    @SerializedName("fileType")
    private String fileType;

    @SerializedName("fileSize")
    private Long fileSize;

    @SerializedName("originalFileName")
    private String originalFileName;

    @SerializedName("uploadedBy")
    private String uploadedBy;

    public MedicalReport() {}

    public MedicalReport(int reportId, String reportTitle, String reportFile, String uploadDate) {
        this.reportId = reportId;
        this.reportTitle = reportTitle;
        this.reportFile = reportFile;
        this.uploadDate = uploadDate;
    }

    public int getReportId() { return reportId; }
    public void setReportId(int reportId) { this.reportId = reportId; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public int getMotherId() { return motherId; }
    public void setMotherId(int motherId) { this.motherId = motherId; }

    public String getReportTitle() { return reportTitle; }
    public void setReportTitle(String reportTitle) { this.reportTitle = reportTitle; }

    public String getReportFile() { return reportFile; }
    public void setReportFile(String reportFile) { this.reportFile = reportFile; }

    public String getUploadDate() { return uploadDate; }
    public void setUploadDate(String uploadDate) { this.uploadDate = uploadDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }

    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }
}
