package com.nibm.mothercare.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "symptom_report")
public class SymptomReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "symptom_id")
    private Integer symptomId;

    @Column(name = "mother_id", nullable = false)
    private Integer motherId;

    @Column(name = "symptom_name", nullable = false)
    private String symptomName;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "severity", nullable = false)
    private String severity;

    @Column(name = "reported_date", nullable = false)
    private String reportedDate;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "status")
    private String status;

    @Column(name = "reviewed_by_midwife_id")
    private Integer reviewedByMidwifeId;

    @Column(name = "reviewed_at")
    private String reviewedAt;

    @Column(name = "midwife_notes", length = 500)
    private String midwifeNotes;

    public Integer getSymptomId() {
        return symptomId;
    }

    public void setSymptomId(Integer symptomId) {
        this.symptomId = symptomId;
    }

    public Integer getMotherId() {
        return motherId;
    }

    public void setMotherId(Integer motherId) {
        this.motherId = motherId;
    }

    public String getSymptomName() {
        return symptomName;
    }

    public void setSymptomName(String symptomName) {
        this.symptomName = symptomName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getReportedDate() {
        return reportedDate;
    }

    public void setReportedDate(String reportedDate) {
        this.reportedDate = reportedDate;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getReviewedByMidwifeId() {
        return reviewedByMidwifeId;
    }

    public void setReviewedByMidwifeId(Integer reviewedByMidwifeId) {
        this.reviewedByMidwifeId = reviewedByMidwifeId;
    }

    public String getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(String reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getMidwifeNotes() {
        return midwifeNotes;
    }

    public void setMidwifeNotes(String midwifeNotes) {
        this.midwifeNotes = midwifeNotes;
    }
}
