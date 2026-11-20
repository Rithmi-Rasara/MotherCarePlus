package com.nibm.mothercare.midwife;

import com.google.gson.annotations.SerializedName;

public class MidwifeNotificationItem {
    @SerializedName("notificationId")
    private int notificationId;

    @SerializedName("midwifeId")
    private int midwifeId;

    @SerializedName("motherId")
    private Integer motherId;

    @SerializedName("title")
    private String title;

    @SerializedName("message")
    private String message;

    @SerializedName("type")
    private String type;

    @SerializedName("read")
    private boolean read;

    @SerializedName("createdAt")
    private String createdAt;

    public int getNotificationId() { return notificationId; }
    public int getMidwifeId() { return midwifeId; }
    public Integer getMotherId() { return motherId; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getType() { return type; }
    public boolean isRead() { return read; }
    public String getCreatedAt() { return createdAt; }
}
