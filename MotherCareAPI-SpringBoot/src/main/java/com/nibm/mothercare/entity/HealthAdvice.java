package com.nibm.mothercare.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "health_advice")
public class HealthAdvice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "advice_id")
    private Integer adviceId;

    @Column(name = "midwife_id", nullable = false)
    private Integer midwifeId;

    @Column(name = "midwife_name")
    private String midwifeName;

    @Column(name = "mother_id")
    private Integer motherId;

    @Column(name = "mother_name")
    private String motherName;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", length = 2000, nullable = false)
    private String description;

    @Column(name = "created_at")
    private String createdAt;

    public Integer getAdviceId() { return adviceId; }
    public Integer getMidwifeId() { return midwifeId; }
    public void setMidwifeId(Integer midwifeId) { this.midwifeId = midwifeId; }
    public String getMidwifeName() { return midwifeName; }
    public void setMidwifeName(String midwifeName) { this.midwifeName = midwifeName; }
    public Integer getMotherId() { return motherId; }
    public void setMotherId(Integer motherId) { this.motherId = motherId; }
    public String getMotherName() { return motherName; }
    public void setMotherName(String motherName) { this.motherName = motherName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
