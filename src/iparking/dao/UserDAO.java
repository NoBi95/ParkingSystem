package iparking.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import iparking.model.User;
import iparking.util.MongoDBConnection;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.regex;

public class UserDAO {

    private final MongoCollection<Document> collection;
    private final SequenceDAO sequenceDAO = new SequenceDAO();

    public UserDAO() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        collection = db.getCollection("users");
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        for (Document doc : collection.find(eq("isActive", 1))) {
            users.add(documentToUser(doc));
        }
        return users;
    }

    public boolean addUser(User user) {
        try {
            int newId = sequenceDAO.getNextSequence("userId");

            Document doc = new Document("_id", newId)
                    .append("name", user.getName())
                    .append("schoolID", user.getSchoolId())
                    .append("address", user.getAddress())
                    .append("gender", user.getGender())
                    .append("phoneNumber", user.getPhoneNumber())
                    .append("userType", user.getUserType())
                    .append("createdAt", new Date())
                    .append("isActive", 1);

            collection.insertOne(doc);
            user.setUserID(String.valueOf(newId));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateUser(User user) {
        try {
            Document update = new Document("$set", new Document()
                    .append("name", user.getName())
                     .append("schoolID", user.getSchoolId())

                    .append("address", user.getAddress())
                    .append("gender", user.getGender())
                    .append("phoneNumber", user.getPhoneNumber())
                    .append("userType", user.getUserType())
            );
            collection.updateOne(eq("_id", Integer.parseInt(user.getUserID())), update);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean softDeleteUser(String userID) {
        try {
            collection.updateOne(eq("_id", Integer.parseInt(userID)),
                    new Document("$set", new Document("isActive", 0)));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<User> searchUsers(String keyword) {
        List<User> users = new ArrayList<>();
        if (keyword == null || keyword.isEmpty()) return users;

        for (Document doc : collection.find(regex("name", keyword, "i"))) {
            if (doc.getInteger("isActive", 1) == 1) {
                users.add(documentToUser(doc));
            }
        }
        return users;
    }

    private User documentToUser(Document doc) {
        User user = new User();
        user.setUserID(String.valueOf(doc.getInteger("_id")));
        user.setName(doc.getString("name"));
        user.setAddress(doc.getString("address"));
        user.setGender(doc.getString("gender"));
        user.setPhoneNumber(doc.getString("phoneNumber"));
        user.setUserType(doc.getString("userType"));
          user.setSchoolID(doc.getString("schoolID"));
        user.setCreatedAt(doc.getDate("createdAt"));
        user.setIsActive(doc.getInteger("isActive", 1));
        return user;
    }
    public String getUserNameByID(String userID) {
    try {
        Document doc = collection.find(eq("_id", Integer.parseInt(userID))).first();
        return doc != null ? doc.getString("name") : null;
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}

}
