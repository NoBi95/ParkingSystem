package iparking.model;

import java.util.Date;

public class ParkingRecord {

    private int id;
    private String name;
    private String type;
    private Date entryTime;
    private Date exitTime;
    private int slotId;
    private int entryLogId;
    private int visitorId;

    public ParkingRecord(int id, String name, String type, Date entryTime, Date exitTime,
                         int slotId, int entryLogId, int visitorId) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.slotId = slotId;
        this.entryLogId = entryLogId;
        this.visitorId = visitorId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public Date getEntryTime() { return entryTime; }
    public Date getExitTime() { return exitTime; }
    public int getSlotId() { return slotId; }
    public int getEntryLogId() { return entryLogId; }
    public int getVisitorId() { return visitorId; }
}
