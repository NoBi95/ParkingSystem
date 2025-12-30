package iparking.controller;

public class ParkingSlot {
    private int slotID;
    private String slotType;
    private String status;
    private String userName;

    public ParkingSlot(int slotID, String slotType, String status, String userName) {
        this.slotID = slotID;
        this.slotType = slotType;
        this.status = status;
        this.userName = userName;
    }

    public int getSlotID() { return slotID; }
    public String getSlotType() { return slotType; }
    public String getStatus() { return status; }
    public String getUserName() { return userName; }
}
