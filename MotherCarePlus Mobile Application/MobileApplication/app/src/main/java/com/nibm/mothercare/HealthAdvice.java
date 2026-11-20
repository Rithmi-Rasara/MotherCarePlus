package com.nibm.mothercare;

import com.google.gson.annotations.SerializedName;

public class HealthAdvice {
    @SerializedName("adviceId")
    private int adviceId;

    @SerializedName("midwifeId")
    private int midwifeId;

    @SerializedName("midwifeName")
    private String midwifeName;

    @SerializedName("motherId")
    private Integer motherId;

    @SerializedName("motherName")
    private String motherName;

    @SerializedName("category")
    private String category;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("createdAt")
    private String createdAt;

    public HealthAdvice() {}

    public HealthAdvice(int adviceId, String title, String description) {
        this.adviceId = adviceId;
        this.title = title;
        this.description = description;
    }

    public int getAdviceId() { return adviceId; }
    public int getMidwifeId() { return midwifeId; }
    public String getMidwifeName() { return midwifeName; }
    public Integer getMotherId() { return motherId; }
    public String getMotherName() { return motherName; }
    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCreatedAt() { return createdAt; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setCategory(String category) { this.category = category; }
    public void setMotherId(Integer motherId) { this.motherId = motherId; }
}
