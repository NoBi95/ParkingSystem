package iparking.model;

import java.time.LocalDateTime;

public class OffenseRecord {
    private String id;
    private String userID;      // <-- add this
    private String username;
    private String penaltyType;
    private double penaltyAmount;
    private String status;
    private LocalDateTime date;

    public OffenseRecord(String id, String userID, String username, String penaltyType,
                         double penaltyAmount, String status, LocalDateTime date) {
        this.id = id;
        this.userID = userID;
        this.username = username;
        this.penaltyType = penaltyType;
        this.penaltyAmount = penaltyAmount;
        this.status = status;
        this.date = date;
    }

    public String getId() { return id; }
    public String getUserID() { return userID; }       // <-- add getter
    public String getUsername() { return username; }
    public String getPenaltyType() { return penaltyType; }
    public double getPenaltyAmount() { return penaltyAmount; }
    public String getStatus() { return status; }
    public LocalDateTime getDate() { return date; }

    public void setStatus(String status) { this.status = status; }
}
