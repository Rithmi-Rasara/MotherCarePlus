package com.nibm.mothercare.dto;

public class MotherDto {
    private Integer motherId;
    private String  name;
    private String  email;
    private String  phone;
    private String  address;
    private String  dateOfBirth;
    private String  nic;
    private String  bloodGroup;
    private String  photoUrl;
    private String  registeredAt;
    
    // Pregnancy details
    private Integer pregnancyId;
    private String  startDate;
    private String  dueDate;
    private Integer currentWeek;
    private String  pregnancyStatus; // e.g. "Active", "High Risk", "Delivered"

    // Assigned midwife
    private Integer midwifeId;
    private String  midwifeName;
    private String  midwifeArea;

    // Temporary password returned only on creation
    private String  tempPassword;

    public MotherDto() {}

    public Integer getMotherId() { return motherId; }
    public void setMotherId(Integer motherId) { this.motherId = motherId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getNic() { return nic; }
    public void setNic(String nic) { this.nic = nic; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public String getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(String registeredAt) { this.registeredAt = registeredAt; }
    public Integer getPregnancyId() { return pregnancyId; }
    public void setPregnancyId(Integer pregnancyId) { this.pregnancyId = pregnancyId; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public Integer getCurrentWeek() { return currentWeek; }
    public void setCurrentWeek(Integer currentWeek) { this.currentWeek = currentWeek; }
    public String getPregnancyStatus() { return pregnancyStatus; }
    public void setPregnancyStatus(String pregnancyStatus) { this.pregnancyStatus = pregnancyStatus; }
    public Integer getMidwifeId() { return midwifeId; }
    public void setMidwifeId(Integer midwifeId) { this.midwifeId = midwifeId; }
    public String getMidwifeName() { return midwifeName; }
    public void setMidwifeName(String midwifeName) { this.midwifeName = midwifeName; }
    public String getMidwifeArea() { return midwifeArea; }
    public void setMidwifeArea(String midwifeArea) { this.midwifeArea = midwifeArea; }
    public String getTempPassword() { return tempPassword; }
    public void setTempPassword(String tempPassword) { this.tempPassword = tempPassword; }
}
