package com.nibm.mothercare;

import com.google.gson.annotations.SerializedName;

public class PrescriptionItem {
    @SerializedName("prescriptionId")
    private int prescriptionId;

    @SerializedName("medicineName")
    private String medicineName;

    @SerializedName("dosage")
    private String dosage;

    @SerializedName("frequency")
    private String frequency;

    @SerializedName("duration")
    private String duration;

    @SerializedName("reminderTime")
    private String reminderTime;

    @SerializedName("active")
    private boolean active = true;

    public PrescriptionItem() {}

    public PrescriptionItem(int prescriptionId, String medicineName, String dosage, String frequency, String duration, String reminderTime) {
        this.prescriptionId = prescriptionId;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.reminderTime = reminderTime;
        this.active = true;
    }

    public int getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(int prescriptionId) { this.prescriptionId = prescriptionId; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getReminderTime() { return reminderTime; }
    public void setReminderTime(String reminderTime) { this.reminderTime = reminderTime; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
