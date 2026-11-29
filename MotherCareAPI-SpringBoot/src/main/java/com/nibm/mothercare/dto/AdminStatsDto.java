package com.nibm.mothercare.dto;

import java.util.List;

public class AdminStatsDto {
    private long totalMothers;
    private long totalDoctors;
    private long totalMidwives;
    private long totalAppointments;
    private long pendingAppointments;
    private long confirmedAppointments;
    private long completedAppointments;
    private long cancelledAppointments;
    private long highRiskPregnancies;
    private long activePregnancies;
    private List<MotherDto> recentMothers;
    private List<AppointmentDto> recentAppointments;

    public long getTotalMothers() { return totalMothers; }
    public void setTotalMothers(long totalMothers) { this.totalMothers = totalMothers; }
    public long getTotalDoctors() { return totalDoctors; }
    public void setTotalDoctors(long totalDoctors) { this.totalDoctors = totalDoctors; }
    public long getTotalMidwives() { return totalMidwives; }
    public void setTotalMidwives(long totalMidwives) { this.totalMidwives = totalMidwives; }
    public long getTotalAppointments() { return totalAppointments; }
    public void setTotalAppointments(long totalAppointments) { this.totalAppointments = totalAppointments; }
    public long getPendingAppointments() { return pendingAppointments; }
    public void setPendingAppointments(long pendingAppointments) { this.pendingAppointments = pendingAppointments; }
    public long getConfirmedAppointments() { return confirmedAppointments; }
    public void setConfirmedAppointments(long confirmedAppointments) { this.confirmedAppointments = confirmedAppointments; }
    public long getCompletedAppointments() { return completedAppointments; }
    public void setCompletedAppointments(long completedAppointments) { this.completedAppointments = completedAppointments; }
    public long getCancelledAppointments() { return cancelledAppointments; }
    public void setCancelledAppointments(long cancelledAppointments) { this.cancelledAppointments = cancelledAppointments; }
    public long getHighRiskPregnancies() { return highRiskPregnancies; }
    public void setHighRiskPregnancies(long highRiskPregnancies) { this.highRiskPregnancies = highRiskPregnancies; }
    public long getActivePregnancies() { return activePregnancies; }
    public void setActivePregnancies(long activePregnancies) { this.activePregnancies = activePregnancies; }
    public List<MotherDto> getRecentMothers() { return recentMothers; }
    public void setRecentMothers(List<MotherDto> recentMothers) { this.recentMothers = recentMothers; }
    public List<AppointmentDto> getRecentAppointments() { return recentAppointments; }
    public void setRecentAppointments(List<AppointmentDto> recentAppointments) { this.recentAppointments = recentAppointments; }
}
