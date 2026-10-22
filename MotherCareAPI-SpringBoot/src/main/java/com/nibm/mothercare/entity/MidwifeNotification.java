package com.nibm.mothercare.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "midwife_notification")
public class MidwifeNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Integer notificationId;

    @Column(name = "midwife_id", nullable = false)
    private Integer midwifeId;

    @Column(name = "mother_id")
    private Integer motherId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "message", length = 1000, nullable = false)
    private String message;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "dedupe_key")
    private String dedupeKey;

    @Column(name = "is_read", nullable = false)
    private boolean isRead = false;

    @Column(name = "created_at")
    private String createdAt;

    public Integer getNotificationId() { return notificationId; }
    public Integer getMidwifeId() { return midwifeId; }
    public void setMidwifeId(Integer midwifeId) { this.midwifeId = midwifeId; }
    public Integer getMotherId() { return motherId; }
    public void setMotherId(Integer motherId) { this.motherId = motherId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDedupeKey() { return dedupeKey; }
    public void setDedupeKey(String dedupeKey) { this.dedupeKey = dedupeKey; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
