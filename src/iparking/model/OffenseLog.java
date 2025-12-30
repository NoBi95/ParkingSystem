package iparking.model;


import java.util.Date;

public class OffenseLog {
    private int offenseId;
    private int vehicleId;
    private String userName;
    private String penaltyType;
    private double amount;
    private String status;
    private Date date;

    public OffenseLog(int offenseId, int vehicleId, String userName, String penaltyType, double amount, String status, Date date) {
        this.offenseId = offenseId;
        this.vehicleId = vehicleId;
        this.userName = userName;
        this.penaltyType = penaltyType;
        this.amount = amount;
        this.status = status;
        this.date = date;
    }

    public int getOffenseId() { return offenseId; }
    public int getVehicleId() { return vehicleId; }
    public String getUserName() { return userName; }
    public String getPenaltyType() { return penaltyType; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public Date getDate() { return date; }

    public void setStatus(String status) { this.status = status; }
}
