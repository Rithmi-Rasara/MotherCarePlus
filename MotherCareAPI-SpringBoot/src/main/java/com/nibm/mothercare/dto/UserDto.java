package com.nibm.mothercare.dto;

/**
 * DTO representing user data returned in the login response.
 *
 * Matches what the mobile app and React web application expect:
 *   user_id, name, email, phone, address, date_of_birth, role, created_at,
 *   doctor_id, admin_id, specialization
 */
public class UserDto {

    private Integer user_id;
    private String  name;
    private String  email;
    private String  phone;
    private String  address;
    private String  date_of_birth;
    private String  role;
    private String  created_at;
    private Integer doctor_id;
    private Integer admin_id;
    private String  specialization;
    private String  photoUrl;

    public UserDto() {}

    public UserDto(Integer userId, String name, String email, String phone,
                   String address, String dateOfBirth, String role, String createdAt) {
        this.user_id       = userId;
        this.name          = name;
        this.email         = email;
        this.phone         = phone;
        this.address       = address;
        this.date_of_birth = dateOfBirth;
        this.role          = role;
        this.created_at    = createdAt;
    }

    public Integer getUser_id()       { return user_id; }
    public String  getName()          { return name; }
    public String  getEmail()         { return email; }
    public String  getPhone()         { return phone; }
    public String  getAddress()       { return address; }
    public String  getDate_of_birth() { return date_of_birth; }
    public String  getRole()          { return role; }
    public String  getCreated_at()    { return created_at; }
    public Integer getDoctor_id()     { return doctor_id; }
    public Integer getAdmin_id()      { return admin_id; }
    public String  getSpecialization(){ return specialization; }
    public String  getPhotoUrl()      { return photoUrl; }

    public void setUser_id(Integer user_id) { this.user_id = user_id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setDate_of_birth(String date_of_birth) { this.date_of_birth = date_of_birth; }
    public void setRole(String role) { this.role = role; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }
    public void setDoctor_id(Integer doctor_id) { this.doctor_id = doctor_id; }
    public void setAdmin_id(Integer admin_id) { this.admin_id = admin_id; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
