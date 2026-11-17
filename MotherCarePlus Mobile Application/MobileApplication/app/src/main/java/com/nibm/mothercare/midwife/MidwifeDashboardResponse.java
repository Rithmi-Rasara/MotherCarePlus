package com.nibm.mothercare.midwife;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

public class MidwifeDashboardResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("midwife_id")
    private Integer midwifeId;

    @SerializedName("midwife_name")
    private String midwifeName;

    @SerializedName("area")
    private String area;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    @SerializedName("total_patients")
    private int totalPatients;

    @SerializedName("today_visits")
    private int todayVisits;

    @SerializedName("upcoming_visits_count")
    private int upcomingVisitsCount;

    @SerializedName("high_risk")
    private int highRisk;

    @SerializedName("expected_deliveries_count")
    private int expectedDeliveriesCount;

    @SerializedName("unread_notifications_count")
    private long unreadNotificationsCount;

    @SerializedName("recent_visits")
    private List<Visit> recentVisits;

    @SerializedName("upcoming_visits")
    private List<Map<String, Object>> upcomingVisits;

    @SerializedName("mothers_requiring_attention")
    private List<Map<String, Object>> mothersRequiringAttention;

    @SerializedName("recent_activities")
    private List<Map<String, Object>> recentActivities;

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
    public List<Visit> getRecentVisits() { return recentVisits; }
    public List<Map<String, Object>> getUpcomingVisits() { return upcomingVisits; }
    public List<Map<String, Object>> getMothersRequiringAttention() { return mothersRequiringAttention; }
    public List<Map<String, Object>> getRecentActivities() { return recentActivities; }
}
