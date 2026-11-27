package com.nibm.mothercare.pregnantmother;

import com.google.gson.annotations.SerializedName;

public class Appointment {
    @SerializedName("appointmentId")
    private int appointmentId;

    @SerializedName("motherId")
    private int motherId;

    @SerializedName("doctorId")
    private int doctorId;

    @SerializedName("doctorName")
    private String doctorName;

    @SerializedName("appointmentDate")
    private String appointmentDate;

    @SerializedName("appointmentTime")
    private String appointmentTime;

    @SerializedName("reason")
    private String reason;

    @SerializedName("status")
    private String status;

    public Appointment() {}

    public Appointment(int appointmentId, int doctorId, String doctorName, String appointmentDate, String appointmentTime, String reason, String status) {
        this.appointmentId = appointmentId;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.reason = reason;
        this.status = status;
    }

    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }

    public int getMotherId() { return motherId; }
    public void setMotherId(int motherId) { this.motherId = motherId; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getDoctorName() {
        return doctorName != null && !doctorName.isEmpty() ? doctorName : "Assigned Doctor";
    }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }

    public String getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status != null ? status : "SCHEDULED"; }
    public void setStatus(String status) { this.status = status; }
}
