package iparking.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import iparking.model.Vehicle;
import iparking.model.VehicleModel;
import iparking.util.MongoDBConnection;
import iparking.util.QRCodeGenerator;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class VehicleDAO {

    private final MongoCollection<Document> collection;
    private final SequenceDAO sequenceDAO = new SequenceDAO();

    public VehicleDAO() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        collection = db.getCollection("vehicles");
    }

    public List<Vehicle> getAllVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        Date now = new Date();

        for (Document doc : collection.find()) {
            Vehicle v = new Vehicle();
            v.setVehicleID(String.valueOf(doc.getInteger("_id")));
            v.setUserID(String.valueOf(doc.getInteger("userID")));
            v.setVehicleType(doc.getString("vehicleType"));
            v.setColor(doc.getString("color"));
            v.setPlateNumber(doc.getString("plateNumber"));
            v.setFeePaid(doc.get("feePaid", Number.class) != null ?
                    new java.math.BigDecimal(doc.get("feePaid").toString()) : null);
            v.setCreatedAt(doc.getDate("createdAt"));

            Date expiry = new Date(v.getCreatedAt().getTime() + TimeUnit.DAYS.toMillis(365));
            v.setStatus(expiry.before(now) ? "Inactive" : "Active");

            v.setQrCodePath(doc.getString("qrCodePath"));
            vehicles.add(v);
        }
        return vehicles;
    }

  public String addVehicleAndReturnID(Vehicle vehicle, String ownerName) {
    try {
        int newId = sequenceDAO.getNextSequence("vehicleId");

        int userId = Integer.parseInt(vehicle.getUserID());
        long existingCount = collection.countDocuments(Filters.eq("userID", userId));

        String qrPath = QRCodeGenerator.buildQRFilePath(ownerName, (int) existingCount);
        byte[] qrBytes = QRCodeGenerator.generateQR(String.valueOf(newId), qrPath);

        Document doc = new Document("_id", newId)
                .append("userID", userId)
                .append("vehicleType", vehicle.getVehicleType())
                .append("color", vehicle.getColor())
                .append("plateNumber", vehicle.getPlateNumber())
                .append("feePaid", vehicle.getFeePaid())
                .append("createdAt", new Date())
                .append("status", "Active")         // ✅ ALWAYS ACTIVE ON INSERT
                .append("qrCode", qrBytes)
                .append("qrCodePath", qrPath);

        collection.insertOne(doc);

        vehicle.setVehicleID(String.valueOf(newId));
        vehicle.setQrCodePath(qrPath);

        return String.valueOf(newId);
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}



    public long countExpiredVehicles() {
        Date now = new Date();
        Date expiryThreshold = new Date(now.getTime() - TimeUnit.DAYS.toMillis(365));
        return collection.countDocuments(Filters.lte("createdAt", expiryThreshold));
    }

    public List<VehicleModel> getVehiclesForView() {
        List<VehicleModel> list = new ArrayList<>();
        Date now = new Date();
        UserDAO userDAO = new UserDAO();

        for (Document doc : collection.find()) {
            VehicleModel vm = new VehicleModel();
            vm.setVehicleID(String.valueOf(doc.getInteger("_id")));
            vm.setUserID(String.valueOf(doc.getInteger("userID")));

            String ownerName = userDAO.getUserNameByID(vm.getUserID());
            vm.setUserName(ownerName != null ? ownerName : "Unknown");

            vm.setVehicleType(doc.getString("vehicleType"));
            vm.setPlateNumber(doc.getString("plateNumber"));
            vm.setColor(doc.getString("color"));
            vm.setFeePaid(doc.get("feePaid", Number.class) != null ?
                    new java.math.BigDecimal(doc.get("feePaid").toString()) : null);
            vm.setCreatedAt(doc.getDate("createdAt"));
            vm.setQrCodePath(doc.getString("qrCodePath"));

            Date expiry = new Date(vm.getCreatedAt().getTime() + TimeUnit.DAYS.toMillis(365));
            vm.setStatus(expiry.before(now) ? "Inactive" : "Active");

            list.add(vm);
        }
        return list;
    }

    // Renew vehicle: update createdAt
    public boolean renewVehicleForView(String vehicleID) {
        try {
            Date now = new Date();
            var result = collection.updateOne(
                    Filters.eq("_id", Integer.parseInt(vehicleID)),
                    Updates.set("createdAt", now)
            );
            return result.getModifiedCount() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
