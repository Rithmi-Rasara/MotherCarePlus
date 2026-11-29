package com.nibm.mothercare.pregnantmother;

import com.google.gson.annotations.SerializedName;

public class Feedback {

    @SerializedName("feedbackId")
    private int id;

    @SerializedName("motherId")
    private int motherId;

    @SerializedName("message")
    private String comments;

    @SerializedName("rating")
    private int rating;

    public Feedback() {
    }

    public Feedback(int id, int motherId, String comments, int rating) {
        this.id = id;
        this.motherId = motherId;
        this.comments = comments;
        this.rating = rating;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMotherId() {
        return motherId;
    }

    public void setMotherId(int motherId) {
        this.motherId = motherId;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }
}