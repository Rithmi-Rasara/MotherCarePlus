package com.nibm.mothercare;

import com.google.gson.annotations.SerializedName;

public class SymptomReport {
    @SerializedName("symptomId")
    private int symptomId;

    @SerializedName("motherId")
    private int motherId;

    @SerializedName("motherName")
    private String motherName;

    @SerializedName("motherPhone")
    private String motherPhone;

    @SerializedName("currentWeek")
    private Integer currentWeek;

    @SerializedName("pregnancyStatus")
    private String pregnancyStatus;

    @SerializedName("symptomName")
    private String symptomName;

    @SerializedName("description")
    private String description;

    @SerializedName("severity")
    private String severity;

    @SerializedName("reportedDate")
    private String reportedDate;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("status")
    private String status;

    @SerializedName("midwifeNotes")
    private String midwifeNotes;

    public int getSymptomId() { return symptomId; }
    public void setSymptomId(int symptomId) { this.symptomId = symptomId; }

    public int getMotherId() { return motherId; }
    public void setMotherId(int motherId) { this.motherId = motherId; }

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
