package com.nibm.mothercare.pregnantmother;

import com.google.gson.annotations.SerializedName;

public class BabyGrowth {
    @SerializedName("growthId")
    private int growthId;

    @SerializedName("pregnancyId")
    private int pregnancyId;

    @SerializedName("week")
    private int week;

    @SerializedName("weight")
    private double weight;

    @SerializedName("length")
    private double length;

    @SerializedName("notes")
    private String notes;

    public BabyGrowth() {}

    public BabyGrowth(int growthId, int week, double weight, double length, String notes) {
        this.growthId = growthId;
        this.week = week;
        this.weight = weight;
        this.length = length;
        this.notes = notes;
    }

    public int getGrowthId() { return growthId; }
    public void setGrowthId(int growthId) { this.growthId = growthId; }

    public int getPregnancyId() { return pregnancyId; }
    public void setPregnancyId(int pregnancyId) { this.pregnancyId = pregnancyId; }

    public int getWeek() { return week; }
    public void setWeek(int week) { this.week = week; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
