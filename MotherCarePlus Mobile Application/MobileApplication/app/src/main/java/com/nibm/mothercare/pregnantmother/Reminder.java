package com.nibm.mothercare.pregnantmother;

import com.google.gson.annotations.SerializedName;

public class Reminder {

    @SerializedName("reminderId")
    private int reminderId;

    @SerializedName("prescriptionId")
    private Integer prescriptionId;

    @SerializedName("motherId")
    private int motherId;

    @SerializedName("type")
    private String type;

    @SerializedName("reminderDate")
    private String reminderDate;

    @SerializedName("reminderTime")
    private String reminderTime;

    @SerializedName("status")
    private String status;

    public Reminder() {
    }

    public int getReminderId() {
        return reminderId;
    }

    public Integer getPrescriptionId() {
        return prescriptionId;
    }

    public int getMotherId() {
        return motherId;
    }

    public String getType() {
        return type;
    }

    public String getReminderDate() {
        return reminderDate;
    }

    public String getReminderTime() {
        return reminderTime;
    }

    public String getStatus() {
        return status;
    }

    public void setReminderId(int reminderId) {
        this.reminderId = reminderId;
    }

    public void setPrescriptionId(Integer prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public void setMotherId(int motherId) {
        this.motherId = motherId;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setReminderDate(String reminderDate) {
        this.reminderDate = reminderDate;
    }

    public void setReminderTime(String reminderTime) {
        this.reminderTime = reminderTime;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}