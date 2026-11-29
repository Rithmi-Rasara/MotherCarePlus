package com.nibm.mothercare.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "home_visit")
public class HomeVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "visit_id")
    private Integer visitId;

    @Column(name = "assignment_id", nullable = false)
    private Integer assignmentId;

    @Column(name = "visit_date")
    private String visitDate;

    @Column(name = "visit_time")
    private String visitTime;

    @Column(name = "observations", length = 1000)
    private String observations;

    @Column(name = "health_info", length = 1000)
    private String healthInfo;

    @Column(name = "advice", length = 1000)
    private String advice;

    @Column(name = "follow_up", length = 1000)
    private String followUp;

    @Column(name = "pregnancy_progress")
    private String pregnancyProgress;

    @Column(name = "created_at")
    private String createdAt;

    public Integer getVisitId() {
        return visitId;
    }

    public Integer getAssignmentId() {
        return assignmentId;
    }

    public String getVisitDate() {
        return visitDate;
    }

    public String getVisitTime() {
        return visitTime;
    }

    public String getObservations() {
        return observations;
    }

    public String getHealthInfo() {
        return healthInfo;
    }

    public String getAdvice() {
        return advice;
    }

    public String getFollowUp() {
        return followUp;
    }

    public String getPregnancyProgress() {
        return pregnancyProgress;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setAssignmentId(Integer assignmentId) {
        this.assignmentId = assignmentId;
    }

    public void setVisitDate(String visitDate) {
        this.visitDate = visitDate;
    }

    public void setVisitTime(String visitTime) {
        this.visitTime = visitTime;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }

    public void setHealthInfo(String healthInfo) {
        this.healthInfo = healthInfo;
    }

    public void setAdvice(String advice) {
        this.advice = advice;
    }

    public void setFollowUp(String followUp) {
        this.followUp = followUp;
    }

    public void setPregnancyProgress(String pregnancyProgress) {
        this.pregnancyProgress = pregnancyProgress;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}