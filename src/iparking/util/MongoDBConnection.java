// ==============================
// MongoDBConnection.java (FULL)
// Fixes: throw error instead of silently returning null
// ==============================
package iparking.util;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoDBConnection {

    private static final String CONNECTION_URI =
            "mongodb+srv://alaywaa1234_db_user:TYUdGu1BW2DMOhCE@iparking.rl3uhfn.mongodb.net/park?retryWrites=true&w=majority&appName=iparking";

    private static final String DATABASE_NAME = "park";

    private static MongoClient mongoClient = null;
    private static MongoDatabase database = null;

    private MongoDBConnection() {}

    public static synchronized MongoDatabase getDatabase() {
        if (database != null) return database;

        try {
            if (mongoClient == null) {
                mongoClient = MongoClients.create(CONNECTION_URI);
                System.out.println("✅ MongoDB connected successfully!");
            }

            database = mongoClient.getDatabase(DATABASE_NAME);
            System.out.println("📌 Using database: " + DATABASE_NAME);
            return database;

        } catch (Exception e) {
            System.err.println("❌ MongoDB connection failed: " + e.getMessage());
            throw new IllegalStateException("MongoDB connection failed (DNS/Network/Atlas URI).", e);
        }
    }

    public static synchronized void closeConnection() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
            database = null;
            System.out.println("🔌 MongoDB connection closed.");
        }
    }
}
