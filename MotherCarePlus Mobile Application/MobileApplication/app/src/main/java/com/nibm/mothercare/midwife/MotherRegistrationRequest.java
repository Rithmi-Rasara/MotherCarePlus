package com.nibm.mothercare.midwife;

import com.google.gson.annotations.SerializedName;

public class MotherRegistrationRequest {
    @SerializedName("name")
    private final String name;
    @SerializedName("email")
    private final String email;
    @SerializedName("password")
    private final String password;
    @SerializedName("phone")
    private final String phone;
    @SerializedName("address")
    private final String address;
    @SerializedName("dateOfBirth")
    private final String dateOfBirth;

    public MotherRegistrationRequest(String name, String email, String password, String phone, String address, String dateOfBirth) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }
}
