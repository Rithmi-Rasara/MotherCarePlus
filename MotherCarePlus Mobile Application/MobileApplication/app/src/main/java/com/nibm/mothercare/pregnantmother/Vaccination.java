package com.nibm.mothercare.pregnantmother;

import com.google.gson.annotations.SerializedName;

public class Vaccination {

    @SerializedName("vaccinationId")
    private int vaccinationId;

    @SerializedName("motherId")
    private int motherId;

    @SerializedName("vaccineName")
    private String vaccineName;

    @SerializedName("vaccinationDate")
    private String vaccinationDate;

    @SerializedName("nextDate")
    private String nextDate;

    @SerializedName("status")
    private String status;

    public Vaccination() {
    }

    public int getVaccinationId() {
        return vaccinationId;
    }

    public int getMotherId() {
        return motherId;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public String getVaccinationDate() {
        return vaccinationDate;
    }

    public String getNextDate() {
        return nextDate;
    }

    public String getStatus() {
        return status != null ? status : "SCHEDULED";
    }

    public void setVaccinationId(int vaccinationId) {
        this.vaccinationId = vaccinationId;
    }

    public void setMotherId(int motherId) {
        this.motherId = motherId;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public void setVaccinationDate(String vaccinationDate) {
        this.vaccinationDate = vaccinationDate;
    }

    public void setNextDate(String nextDate) {
        this.nextDate = nextDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}