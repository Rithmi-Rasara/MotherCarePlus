package com.nibm.mothercare.pregnantmother;

import com.google.gson.annotations.SerializedName;

public class AssignedMidwifeResponse {
    @SerializedName("assigned")
    private boolean assigned;

    @SerializedName("message")
    private String message;

    @SerializedName("midwifeId")
    private Integer midwifeId;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    @SerializedName("area")
    private String area;

    @SerializedName("profileImage")
    private String profileImage;

    @SerializedName("assignedDate")
    private String assignedDate;

    @SerializedName("status")
    private String status;

    public boolean isAssigned() { return assigned; }
    public String getMessage() { return message; }
    public Integer getMidwifeId() { return midwifeId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getArea() { return area; }
    public String getProfileImage() { return profileImage; }
    public String getAssignedDate() { return assignedDate; }
    public String getStatus() { return status; }
}
