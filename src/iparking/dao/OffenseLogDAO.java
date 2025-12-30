package iparking.dao;

import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import iparking.model.OffenseLog;
import iparking.util.MongoDBConnection;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OffenseLogDAO {

    MongoDatabase db;
    MongoCollection<Document> logsCol;
    MongoCollection<Document> offensesCol;

    public OffenseLogDAO() {
        db = MongoDBConnection.getDatabase();
        logsCol = db.getCollection("logs");
        offensesCol = db.getCollection("offenses");
    }

    public List<OffenseLog> getAllLogs() {
        List<OffenseLog> list = new ArrayList<>();

        for (Document doc : logsCol.find()) {

            // SAFE NUMBER READING (Integer or Double)
           // SAFE amount extraction (MongoDB Decimal128, Double, Int, etc.)
Number amt = doc.get("amount", Number.class);
double amount = (amt != null) ? amt.doubleValue() : 0.0;

// SAFE Integer extraction for offenseId
Integer offenseId = doc.getInteger("offenseId");  
if (offenseId == null) offenseId = 0;

// SAFE Integer extraction for vehicleId
Integer vehicleId = doc.getInteger("vehicleId");  
if (vehicleId == null) vehicleId = 0;


            // SAFE date reading
            Date date = doc.getDate("date");
            if (date == null) date = new Date(); // fallback to avoid FXML crash

            list.add(new OffenseLog(
                    offenseId,
                    vehicleId,
                    doc.getString("userName"),
                    doc.getString("penaltyType"),
                    amount,
                    doc.getString("status"),
                    date
            ));
        }

        return list;
    }

    public void resolveOffense(int offenseId) {

        // Update logs
        logsCol.updateOne(
                Filters.eq("offenseId", offenseId),
                Updates.set("status", "Settled")
        );

        // Update offenses collection
        offensesCol.updateOne(
                Filters.eq("_id", offenseId),
                Updates.set("status", "Settled")
        );
    }
}
