package com.nibm.mothercare.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "pregnancy_progress")
public class PregnancyProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "progress_id")
    private Integer progressId;

    @Column(name = "pregnancy_id", nullable = false)
    private Integer pregnancyId;

    @Column(name = "mother_id", nullable = false)
    private Integer motherId;

    @Column(name = "midwife_id", nullable = false)
    private Integer midwifeId;

    @Column(name = "week_number", nullable = false)
    private Integer weekNumber;

    @Column(name = "blood_pressure")
    private String bloodPressure;

    @Column(name = "weight")
    private Double weight;

    @Column(name = "blood_sugar")
    private Double bloodSugar;

    @Column(name = "observations", length = 1000)
    private String observations;

    @Column(name = "status")
    private String status;

    @Column(name = "recorded_date", nullable = false)
    private String recordedDate;

    @Column(name = "created_at")
    private String createdAt;

    public Integer getProgressId() { return progressId; }
    public Integer getPregnancyId() { return pregnancyId; }
    public void setPregnancyId(Integer pregnancyId) { this.pregnancyId = pregnancyId; }
    public Integer getMotherId() { return motherId; }
    public void setMotherId(Integer motherId) { this.motherId = motherId; }
    public Integer getMidwifeId() { return midwifeId; }
    public void setMidwifeId(Integer midwifeId) { this.midwifeId = midwifeId; }
    public Integer getWeekNumber() { return weekNumber; }
    public void setWeekNumber(Integer weekNumber) { this.weekNumber = weekNumber; }
    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    public Double getBloodSugar() { return bloodSugar; }
    public void setBloodSugar(Double bloodSugar) { this.bloodSugar = bloodSugar; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRecordedDate() { return recordedDate; }
    public void setRecordedDate(String recordedDate) { this.recordedDate = recordedDate; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
