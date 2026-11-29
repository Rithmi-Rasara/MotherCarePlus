package com.nibm.mothercare.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Response DTO for GET /api/midwife/dashboard.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DashboardResponse {

    private boolean success;
    private String message;

    @JsonProperty("midwife_id")
    private Integer midwifeId;

    @JsonProperty("midwife_name")
    private String midwifeName;

    @JsonProperty("area")
    private String area;

    @JsonProperty("email")
    private String email;

    @JsonProperty("phone")
    private String phone;

    @JsonProperty("total_patients")
    private int totalPatients;

    @JsonProperty("today_visits")
    private int todayVisits;

    @JsonProperty("upcoming_visits_count")
    private int upcomingVisitsCount;

    @JsonProperty("high_risk")
    private int highRisk;

    @JsonProperty("expected_deliveries_count")
    private int expectedDeliveriesCount;

    @JsonProperty("unread_notifications_count")
    private long unreadNotificationsCount;

    @JsonProperty("recent_visits")
    private List<VisitDto> recentVisits = new ArrayList<>();

    @JsonProperty("upcoming_visits")
    private List<Map<String, Object>> upcomingVisits = new ArrayList<>();

    @JsonProperty("mothers_requiring_attention")
    private List<Map<String, Object>> mothersRequiringAttention = new ArrayList<>();

    @JsonProperty("recent_activities")
    private List<Map<String, Object>> recentActivities = new ArrayList<>();

    public DashboardResponse() {}

    public DashboardResponse(boolean success, int totalPatients, int todayVisits, int highRisk, List<VisitDto> recentVisits) {
        this.success = success;
        this.totalPatients = totalPatients;
        this.todayVisits = todayVisits;
        this.highRisk = highRisk;
        this.recentVisits = recentVisits != null ? recentVisits : new ArrayList<>();
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Integer getMidwifeId() { return midwifeId; }
    public String getMidwifeName() { return midwifeName; }
    public String getArea() { return area; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public int getTotalPatients() { return totalPatients; }
    public int getTodayVisits() { return todayVisits; }
    public int getUpcomingVisitsCount() { return upcomingVisitsCount; }
    public int getHighRisk() { return highRisk; }
    public int getExpectedDeliveriesCount() { return expectedDeliveriesCount; }
    public long getUnreadNotificationsCount() { return unreadNotificationsCount; }
    public List<VisitDto> getRecentVisits() { return recentVisits; }
    public List<Map<String, Object>> getUpcomingVisits() { return upcomingVisits; }
    public List<Map<String, Object>> getMothersRequiringAttention() { return mothersRequiringAttention; }
    public List<Map<String, Object>> getRecentActivities() { return recentActivities; }

    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message) { this.message = message; }
    public void setMidwifeId(Integer midwifeId) { this.midwifeId = midwifeId; }
    public void setMidwifeName(String midwifeName) { this.midwifeName = midwifeName; }
    public void setArea(String area) { this.area = area; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setTotalPatients(int totalPatients) { this.totalPatients = totalPatients; }
    public void setTodayVisits(int todayVisits) { this.todayVisits = todayVisits; }
    public void setUpcomingVisitsCount(int upcomingVisitsCount) { this.upcomingVisitsCount = upcomingVisitsCount; }
    public void setHighRisk(int highRisk) { this.highRisk = highRisk; }
    public void setExpectedDeliveriesCount(int expectedDeliveriesCount) { this.expectedDeliveriesCount = expectedDeliveriesCount; }
    public void setUnreadNotificationsCount(long unreadNotificationsCount) { this.unreadNotificationsCount = unreadNotificationsCount; }
    public void setRecentVisits(List<VisitDto> recentVisits) { this.recentVisits = recentVisits; }
    public void setUpcomingVisits(List<Map<String, Object>> upcomingVisits) { this.upcomingVisits = upcomingVisits; }
    public void setMothersRequiringAttention(List<Map<String, Object>> mothersRequiringAttention) { this.mothersRequiringAttention = mothersRequiringAttention; }
    public void setRecentActivities(List<Map<String, Object>> recentActivities) { this.recentActivities = recentActivities; }
}
