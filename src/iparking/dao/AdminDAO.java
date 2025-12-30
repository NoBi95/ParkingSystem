// ==============================
// AdminDAO.java (FULL)
// Fixes: checks db null, adds countAdmins()
// ==============================
package iparking.dao;

import iparking.model.Admin;
import iparking.util.MongoDBConnection;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.FindIterable;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;

import org.bson.Document;
import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;

public class AdminDAO {

    private final MongoCollection<Document> adminCollection;
    private final MongoCollection<Document> counterCollection;

    public AdminDAO() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        if (db == null) {
            throw new IllegalStateException("MongoDB database is null. Connection failed.");
        }
        adminCollection = db.getCollection("admins");
        counterCollection = db.getCollection("counters");
    }

    public long countAdmins() {
        return adminCollection.countDocuments();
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

    // Add admin (hash password automatically)
    public boolean addAdmin(Admin admin) {
        try {
            // Only one SuperAdmin allowed
            if ("SuperAdmin".equals(admin.getRoleType()) &&
                    adminCollection.countDocuments(eq("role", "SuperAdmin")) > 0) {
                return false;
            }

            int newId = getNextSequence("adminId");
            admin.setId(newId);

            // Hash the password before saving
            String hashedPassword = BCrypt.hashpw(admin.getPassword(), BCrypt.gensalt());

            Document doc = new Document("_id", newId)
                    .append("username", admin.getUsername())
                    .append("password", hashedPassword)
                    .append("role", admin.getRoleType())
                    .append("status", "Active");

            adminCollection.insertOne(doc);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Find admin by username (for login)
    public Document findAdminByUsername(String username) {
        return adminCollection.find(eq("username", username)).first();
    }

    // Get all active admins
    public List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        FindIterable<Document> docs = adminCollection.find(eq("status", "Active"));

        for (Document doc : docs) {
            admins.add(new Admin(
                    doc.getInteger("_id"),
                    doc.getString("username"),
                    doc.getString("password"),
                    doc.getString("role"),
                    doc.getString("status")
            ));
        }
        return admins;
    }

    // Update admin (username and role only, keep hashed password)
    public boolean updateAdmin(Admin admin) {
        try {
            adminCollection.updateOne(
                    eq("_id", admin.getId()),
                    new Document("$set", new Document("username", admin.getUsername())
                            .append("role", admin.getRoleType()))
            );
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Soft delete admin (status = Inactive)
    public boolean deleteAdmin(int id) {
        try {
            adminCollection.updateOne(
                    eq("_id", id),
                    new Document("$set", new Document("status", "Inactive"))
            );
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Search admins by username or role
    public List<Admin> searchAdmins(String keyword) {
        List<Admin> admins = new ArrayList<>();
        if (keyword == null) keyword = "";
        String k = keyword.toLowerCase();

        FindIterable<Document> docs = adminCollection.find(eq("status", "Active"));

        for (Document doc : docs) {
            String username = doc.getString("username");
            String role = doc.getString("role");

            if ((username != null && username.toLowerCase().contains(k)) ||
                (role != null && role.toLowerCase().contains(k))) {

                admins.add(new Admin(
                        doc.getInteger("_id"),
                        username,
                        doc.getString("password"),
                        role,
                        doc.getString("status")
                ));
            }
        }

        return admins;
    }
}
