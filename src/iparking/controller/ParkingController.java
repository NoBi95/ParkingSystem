package iparking.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import iparking.util.MongoDBConnection;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import org.bson.Document;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class ParkingController implements Initializable {

    @FXML private TilePane tileSlots;
    @FXML private TextField searchField;
    @FXML private Button btnShowAll, btnShowAvailable, btnShowOccupied;

    private final List<Document> allSlots = new ArrayList<>();

    private enum FilterMode { ALL, AVAILABLE, OCCUPIED }
    private FilterMode currentFilter = FilterMode.ALL;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTilePane();
        setupFilters();
        loadSlotsFromDB();
        updateFilterButtonStyles(); // ✅ show active button on start
    }

    private void setupTilePane() {
        if (tileSlots == null) return;

        tileSlots.setHgap(15);
        tileSlots.setVgap(15);
        tileSlots.setPrefColumns(4);
        tileSlots.setTileAlignment(Pos.TOP_LEFT);
        tileSlots.setPadding(new Insets(12));

        // ✅ makes tiles wrap nicely when window resizes
        tileSlots.setPrefTileWidth(180);
        tileSlots.setPrefTileHeight(140);
    }

    private void setupFilters() {
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldText, newText) -> filterSlots());
        }

        if (btnShowAll != null) {
            btnShowAll.setOnAction(e -> {
                currentFilter = FilterMode.ALL;
                updateFilterButtonStyles();
                filterSlots();
            });
        }

        if (btnShowAvailable != null) {
            btnShowAvailable.setOnAction(e -> {
                currentFilter = FilterMode.AVAILABLE;
                updateFilterButtonStyles();
                filterSlots();
            });
        }

        if (btnShowOccupied != null) {
            btnShowOccupied.setOnAction(e -> {
                currentFilter = FilterMode.OCCUPIED;
                updateFilterButtonStyles();
                filterSlots();
            });
        }
    }

    private void updateFilterButtonStyles() {
        // Optional: if you add CSS styles for these classes
        if (btnShowAll == null || btnShowAvailable == null || btnShowOccupied == null) return;

        btnShowAll.getStyleClass().removeAll("chipActive");
        btnShowAvailable.getStyleClass().removeAll("chipActive");
        btnShowOccupied.getStyleClass().removeAll("chipActive");

        switch (currentFilter) {
            case ALL -> btnShowAll.getStyleClass().add("chipActive");
            case AVAILABLE -> btnShowAvailable.getStyleClass().add("chipActive");
            case OCCUPIED -> btnShowOccupied.getStyleClass().add("chipActive");
        }
    }

    private void loadSlotsFromDB() {
        try {
            MongoDatabase database = MongoDBConnection.getDatabase();
            MongoCollection<Document> collection = database.getCollection("parkingSlots");

            allSlots.clear();
            try (MongoCursor<Document> cursor = collection.find().iterator()) {
                while (cursor.hasNext()) allSlots.add(cursor.next());
            }

            displaySlots(allSlots);
        } catch (Exception ex) {
            ex.printStackTrace();
            // show empty if error
            displaySlots(List.of());
        }
    }

    private void filterSlots() {
        String searchText = (searchField == null || searchField.getText() == null)
                ? ""
                : searchField.getText().toLowerCase().trim();

        List<Document> filtered = new ArrayList<>();

        for (Document slot : allSlots) {
            int id = safeInt(slot.get("_id"));
            String type = safeString(slot.getString("slotType"));
            String status = safeString(slot.getString("status")).toLowerCase();

            boolean matchesSearch =
                    searchText.isEmpty()
                            || String.valueOf(id).contains(searchText)
                            || type.toLowerCase().contains(searchText);

            boolean matchesStatus = switch (currentFilter) {
                case ALL -> true;
                case AVAILABLE -> status.equals("available");
                case OCCUPIED -> status.equals("occupied");
            };

            if (matchesSearch && matchesStatus) filtered.add(slot);
        }

        displaySlots(filtered);
    }

    private void displaySlots(List<Document> slots) {
        if (tileSlots == null) return;

        tileSlots.getChildren().clear();

        for (Document slot : slots) {
            int id = safeInt(slot.get("_id"));
            String type = safeString(slot.getString("slotType"));
            String status = safeString(slot.getString("status"));

            VBox card = createSlotCard(id, type, status);
            tileSlots.getChildren().add(card);
        }
    }

    private VBox createSlotCard(int id, String type, String statusRaw) {
        String status = safeString(statusRaw).toLowerCase();

        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefSize(180, 140);
        card.getStyleClass().add("slotCard");

        Label lblId = new Label("Slot ID: " + (id == -1 ? "N/A" : id));
        lblId.getStyleClass().add("slotTitle");

        Label lblType = new Label("Type: " + (type.isBlank() ? "N/A" : type));
        lblType.getStyleClass().add("slotSub");

        Label pill = new Label(status.isBlank() ? "UNKNOWN" : status.toUpperCase());
        pill.setPadding(new Insets(4, 10, 4, 10));

        if ("available".equals(status)) {
            pill.getStyleClass().add("pillAvailable");
        } else if ("occupied".equals(status)) {
            pill.getStyleClass().add("pillOccupied");
        } else {
            // ✅ NEW: proper unknown style
            pill.getStyleClass().add("pillUnknown");
        }

        HBox bottom = new HBox(pill);
        bottom.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(lblId, lblType, bottom);
        return card;
    }

    // ---------------- HELPERS ----------------

    private int safeInt(Object value) {
        if (value == null) return -1;
        if (value instanceof Integer i) return i;
        if (value instanceof Number n) return n.intValue();
        try { return Integer.parseInt(value.toString()); }
        catch (Exception e) { return -1; }
    }

    private String safeString(String s) {
        return s == null ? "" : s.trim();
    }
}
