package com.nibm.mothercare.pregnantmother;

import com.google.gson.annotations.SerializedName;

public class NotificationItem {

    @SerializedName("notificationId")
    private int notificationId;

    @SerializedName("motherId")
    private int motherId;

    @SerializedName("title")
    private String title;

    @SerializedName("message")
    private String message;

    @SerializedName("type")
    private String type;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("isRead")
    private Boolean isRead;

    public NotificationItem() {
    }

    public int getNotificationId() {
        return notificationId;
    }

    public int getMotherId() {
        return motherId;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return isRead != null && isRead;
    }
}