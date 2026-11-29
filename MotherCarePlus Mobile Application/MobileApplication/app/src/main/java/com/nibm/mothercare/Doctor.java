package com.nibm.mothercare;

import com.google.gson.annotations.SerializedName;

public class Doctor {
    @SerializedName("doctorId")
    private int doctorId;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    @SerializedName("specialization")
    private String specialization;

    public Doctor() {}

    public Doctor(int doctorId, String name, String specialization, String phone) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
        this.phone = phone;
    }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getName() {
        return name != null && !name.trim().isEmpty() ? name : "Assigned Doctor";
    }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getSpecialization() {
        return specialization != null ? specialization : "Obstetrics & Gynecology";
    }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    @Override
    public String toString() {
        return getName() + " (" + getSpecialization() + ")";
    }
}
