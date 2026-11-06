package com.nibm.mothercare.dto;

import java.util.List;

public class DoctorStatsDto {
    private long totalAssignedAppointments;
    private long todayAppointmentsCount;
    private long pendingAppointmentsCount;
    private long completedAppointmentsCount;
    private long highRiskPatientsCount;
    private List<AppointmentDto> upcomingAppointments;
    private List<MotherDto> assignedPatients;

    public long getTotalAssignedAppointments() { return totalAssignedAppointments; }
    public void setTotalAssignedAppointments(long totalAssignedAppointments) { this.totalAssignedAppointments = totalAssignedAppointments; }
    public long getTodayAppointmentsCount() { return todayAppointmentsCount; }
    public void setTodayAppointmentsCount(long todayAppointmentsCount) { this.todayAppointmentsCount = todayAppointmentsCount; }
    public long getPendingAppointmentsCount() { return pendingAppointmentsCount; }
    public void setPendingAppointmentsCount(long pendingAppointmentsCount) { this.pendingAppointmentsCount = pendingAppointmentsCount; }
    public long getCompletedAppointmentsCount() { return completedAppointmentsCount; }
    public void setCompletedAppointmentsCount(long completedAppointmentsCount) { this.completedAppointmentsCount = completedAppointmentsCount; }
    public long getHighRiskPatientsCount() { return highRiskPatientsCount; }
    public void setHighRiskPatientsCount(long highRiskPatientsCount) { this.highRiskPatientsCount = highRiskPatientsCount; }
    public List<AppointmentDto> getUpcomingAppointments() { return upcomingAppointments; }
    public void setUpcomingAppointments(List<AppointmentDto> upcomingAppointments) { this.upcomingAppointments = upcomingAppointments; }
    public List<MotherDto> getAssignedPatients() { return assignedPatients; }
    public void setAssignedPatients(List<MotherDto> assignedPatients) { this.assignedPatients = assignedPatients; }
}
