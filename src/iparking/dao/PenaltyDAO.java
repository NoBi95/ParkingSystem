package iparking.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import iparking.model.Penalty;
import iparking.util.MongoDBConnection;
import org.bson.Document;

import static com.mongodb.client.model.Filters.eq;

public class PenaltyDAO {

    private final MongoCollection<Document> penaltyCollection;
    private final MongoCollection<Document> counterCollection;

    public PenaltyDAO() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        penaltyCollection = db.getCollection("penalty");
        counterCollection = db.getCollection("counters");
    }

    // Auto-increment sequence
    private int getNextSequence(String name) {
        Document filter = new Document("_id", name);
        Document update = new Document("$inc", new Document("seq", 1));
        FindOneAndUpdateOptions options = new FindOneAndUpdateOptions()
                .returnDocument(ReturnDocument.AFTER)
                .upsert(true);

        Document updated = counterCollection.findOneAndUpdate(filter, update, options);
        return updated.getInteger("seq");
    }

    // Add new penalty
    public int addPenalty(String type, double amount) {
        int newId = getNextSequence("penaltyId");
        Document doc = new Document("_id", newId)
                .append("type", type)
                .append("amount", amount);
        penaltyCollection.insertOne(doc);
        return newId;
    }

    // Update penalty
    public boolean updatePenalty(Penalty penalty) {
        try {
            penaltyCollection.updateOne(
                    eq("_id", penalty.getPenaltyID()),
                    new Document("$set", new Document("type", penalty.getPenaltyType())
                            .append("amount", penalty.getAmount()))
            );
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete penalty
    public boolean deletePenalty(int id) {
        try {
            penaltyCollection.deleteOne(eq("_id", id));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Load all penalties
    public java.util.List<Penalty> getAllPenalties() {
        java.util.List<Penalty> list = new java.util.ArrayList<>();
        for (Document doc : penaltyCollection.find()) {
            list.add(new Penalty(
                    doc.getInteger("_id"),
                    doc.getString("type"),
                    doc.getDouble("amount")
            ));
        }
        return list;
    }
}
