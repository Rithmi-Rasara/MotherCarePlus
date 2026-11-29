package com.nibm.mothercare.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "pregnant_mother")
public class PregnantMother {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mother_id")
    private Integer motherId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "phone")
    private String phone;

    @Column(name = "address")
    private String address;

    @Column(name = "date_of_birth")
    private String dateOfBirth;

    @Column(name = "nic")
    private String nic;

    @Column(name = "blood_group")
    private String bloodGroup;

    @Lob
    @Column(name = "photo_url", columnDefinition = "LONGTEXT")
    private String photoUrl;

    @Column(name = "registered_at")
    private String registeredAt;

    // Connect Pregnant Mother with User
    @JsonIgnore
    @OneToOne
    @JoinColumn(
            name = "user_id",
            referencedColumnName = "user_id",
            unique = true
    )
    private User user;


    // ─── Getters ───────────────────────────────────────────────────────────────

    public Integer getMotherId() {
        return motherId;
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

    public String getNic() {
        return nic;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public String getRegisteredAt() {
        return registeredAt;
    }

    public User getUser() {
        return user;
    }


    // ─── Setters ───────────────────────────────────────────────────────────────

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public void setRegisteredAt(String registeredAt) {
        this.registeredAt = registeredAt;
    }

    public void setUser(User user) {
        this.user = user;
    }
}