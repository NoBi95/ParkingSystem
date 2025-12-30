package iparking.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import iparking.util.MongoDBConnection;
import org.bson.Document;

public class SequenceDAO {

    private final MongoCollection<Document> counterCollection;

    public SequenceDAO() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        counterCollection = db.getCollection("counters");
    }

    /**
     * Get the next sequential ID for a given sequence name.
     * Creates the sequence if it doesn't exist.
     */
    public int getNextSequence(String name) {
        Document filter = new Document("_id", name);
        Document update = new Document("$inc", new Document("seq", 1));
        FindOneAndUpdateOptions options = new FindOneAndUpdateOptions()
                .returnDocument(ReturnDocument.AFTER)
                .upsert(true);

        Document result = counterCollection.findOneAndUpdate(filter, update, options);

        // Ensure seq is initialized
        if (!result.containsKey("seq")) {
            counterCollection.updateOne(filter, new Document("$set", new Document("seq", 1)));
            return 1;
        }

        return result.getInteger("seq");
    }
}
