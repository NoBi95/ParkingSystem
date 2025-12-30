package iparking.model;

public class Penalty {
    private int penaltyID; // integer sequence instead of ObjectId
    private String penaltyType;
    private double amount;

    public Penalty(int id, String type, double amount) {
        this.penaltyID = id;
        this.penaltyType = type;
        this.amount = amount;
    }

    public int getPenaltyID() { return penaltyID; }
    public String getPenaltyType() { return penaltyType; }
    public double getAmount() { return amount; }

    public void setPenaltyType(String penaltyType) { this.penaltyType = penaltyType; }
    public void setAmount(double amount) { this.amount = amount; }
}
