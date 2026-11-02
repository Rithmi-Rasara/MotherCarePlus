package com.nibm.mothercare.dto;

public class SymptomReportViewDto {
    private Integer symptomId;
    private Integer motherId;
    private String motherName;
    private String motherPhone;
    private Integer currentWeek;
    private String pregnancyStatus;
    private String symptomName;
    private String description;
    private String severity;
    private String reportedDate;
    private String createdAt;
    private String status;
    private String midwifeNotes;

    public Integer getSymptomId() { return symptomId; }
    public void setSymptomId(Integer symptomId) { this.symptomId = symptomId; }

    public Integer getMotherId() { return motherId; }
    public void setMotherId(Integer motherId) { this.motherId = motherId; }

    public String getMotherName() { return motherName; }
    public void setMotherName(String motherName) { this.motherName = motherName; }

    public String getMotherPhone() { return motherPhone; }
    public void setMotherPhone(String motherPhone) { this.motherPhone = motherPhone; }

    public Integer getCurrentWeek() { return currentWeek; }
    public void setCurrentWeek(Integer currentWeek) { this.currentWeek = currentWeek; }

    public String getPregnancyStatus() { return pregnancyStatus; }
    public void setPregnancyStatus(String pregnancyStatus) { this.pregnancyStatus = pregnancyStatus; }

    public String getSymptomName() { return symptomName; }
    public void setSymptomName(String symptomName) { this.symptomName = symptomName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getReportedDate() { return reportedDate; }
    public void setReportedDate(String reportedDate) { this.reportedDate = reportedDate; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMidwifeNotes() { return midwifeNotes; }
    public void setMidwifeNotes(String midwifeNotes) { this.midwifeNotes = midwifeNotes; }
}
