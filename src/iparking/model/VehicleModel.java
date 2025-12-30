package iparking.model;

import java.math.BigDecimal;
import java.util.Date;

public class VehicleModel {
    private String vehicleID;
    private String userID;      // still stored internally for DB operations
    private String userName;    // display in table
    private String vehicleType;
    private String color;
    private String plateNumber;
    private BigDecimal feePaid;
    private Date createdAt;
    private String status;
    private String qrCodePath;

    // Getters & Setters
    public String getVehicleID() { return vehicleID; }
    public void setVehicleID(String vehicleID) { this.vehicleID = vehicleID; }

    public String getUserID() { return userID; }
    public void setUserID(String userID) { this.userID = userID; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public BigDecimal getFeePaid() { return feePaid; }
    public void setFeePaid(BigDecimal feePaid) { this.feePaid = feePaid; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getQrCodePath() { return qrCodePath; }
    public void setQrCodePath(String qrCodePath) { this.qrCodePath = qrCodePath; }
}
