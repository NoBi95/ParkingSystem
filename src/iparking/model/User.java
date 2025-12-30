package iparking.model;

import java.util.Date;

public class User {
    private String userID;
    private String name;
    private String address;
    private String gender;
    private String phoneNumber;
    private String userType;
     private String schoolID;

  
    private Date createdAt;
    
    private int isActive = 1;

    public User() { this.createdAt = new Date(); }

    public String getUserID() { return userID; }
    public void setUserID(String userID) { this.userID = userID; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public int getIsActive() { return isActive; }
    public void setIsActive(int isActive) { this.isActive = isActive; }
    
    public String getSchoolID() { return schoolID; }
    public void setSchoolID(String schoolID) { this.schoolID = schoolID; }

    public String getSchoolId() {  // <-- MUST MATCH
        return schoolID;
    }
}
