package iparking.controller;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import iparking.model.ParkingRecord;
import iparking.util.MongoDBConnection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.util.Callback;

import org.bson.Document;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static com.mongodb.client.model.Filters.*;

public class UserActionsController {

    @FXML private TableView<ParkingRecord> actionTable;

    @FXML private TableColumn<ParkingRecord, String> colUsername;
    @FXML private TableColumn<ParkingRecord, String> colAccountType;
    @FXML private TableColumn<ParkingRecord, String> colSlotID;
    @FXML private TableColumn<ParkingRecord, String> colTimeIn;
    @FXML private TableColumn<ParkingRecord, String> colTimeOut;
    @FXML private TableColumn<ParkingRecord, String> colVehicleID;
    @FXML private TableColumn<ParkingRecord, String> colVisitorVehicleID;

    @FXML private Button btnViewAll, btnViewTimeIn, btnViewTimeOut, btnGenerateReport;
    @FXML private TextField searchField;

    private final ObservableList<ParkingRecord> data = FXCollections.observableArrayList();
    private final FilteredList<ParkingRecord> filteredData = new FilteredList<>(data, p -> true);

    private MongoCollection<Document> collection;

    @FXML
    public void initialize() {

        MongoDatabase db = MongoDBConnection.getDatabase();
        collection = db.getCollection("parkingRecords");

        setupColumns();

        loadToday();                 // ✅ DEFAULT VIEW: TODAY ONLY
        actionTable.setItems(filteredData);

        setupButtons();
        setupSearch();
    }

    // ----------------------------------------------------------
    // TABLE COLUMNS
    // ----------------------------------------------------------
    private void setupColumns() {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        Callback<TableColumn<ParkingRecord, String>, TableCell<ParkingRecord, String>> centerFactory =
                col -> new TableCell<>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item);
                        setStyle("-fx-alignment: CENTER;");
                    }
                };

        colUsername.setCellValueFactory(c -> new SimpleStringProperty(safeStr(c.getValue().getName())));
        colAccountType.setCellValueFactory(c -> new SimpleStringProperty(safeStr(c.getValue().getType())));
        colSlotID.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getSlotId())));

        colTimeIn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEntryTime() != null ? sdf.format(c.getValue().getEntryTime()) : ""
        ));

        colTimeOut.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getExitTime() != null ? sdf.format(c.getValue().getExitTime()) : ""
        ));

        colVehicleID.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getEntryLogId())));
        colVisitorVehicleID.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getVisitorId())));

        colUsername.setCellFactory(centerFactory);
        colAccountType.setCellFactory(centerFactory);
        colSlotID.setCellFactory(centerFactory);
        colTimeIn.setCellFactory(centerFactory);
        colTimeOut.setCellFactory(centerFactory);
        colVehicleID.setCellFactory(centerFactory);
        colVisitorVehicleID.setCellFactory(centerFactory);
    }

    private String safeStr(String s) {
        return s == null ? "" : s;
    }

    // ----------------------------------------------------------
    // LOAD FUNCTIONS
    // ----------------------------------------------------------
    private void loadAll() {
        loadData(collection.find());
    }

    private void loadToday() {

        LocalDate today = LocalDate.now();
        ZoneId zone = ZoneId.systemDefault();

        FindIterable<Document> docs = collection.find(exists("entryTime"));

        data.clear();

        for (Document doc : docs) {

            Date entry = doc.getDate("entryTime");
            if (entry == null) continue;

            LocalDate entryDate = entry.toInstant().atZone(zone).toLocalDate();

            if (entryDate.equals(today)) {
                data.add(documentToRecord(doc));
            }
        }
    }

    private void loadTimeIn() {
        // show records that entered but not yet exited
        loadData(collection.find(and(exists("entryTime"), eq("exitTime", null))));
    }

    private void loadTimeOut() {
        // show records that already exited
        loadData(collection.find(exists("exitTime")));
    }

    private void loadData(FindIterable<Document> docs) {
        data.clear();
        for (Document doc : docs) {
            data.add(documentToRecord(doc));
        }
    }

    // ----------------------------------------------------------
    // DOCUMENT → OBJECT
    // ----------------------------------------------------------
    private ParkingRecord documentToRecord(Document doc) {
        return new ParkingRecord(
                safeIntOrDefault(doc, "_id", 0),
                doc.getString("name"),
                doc.getString("type"),
                doc.getDate("entryTime"),
                doc.getDate("exitTime"),
                safeIntOrDefault(doc, "slotId", 0),
                safeIntOrDefault(doc, "entryLogId", 0),
                safeIntOrDefault(doc, "visitorId", 0)
        );
    }

    private int safeIntOrDefault(Document doc, String key, int defaultValue) {
        Object val = doc.get(key);
        if (val == null) return defaultValue;
        if (val instanceof Integer) return (Integer) val;
        if (val instanceof Long) return ((Long) val).intValue();
        return defaultValue;
    }

    // ----------------------------------------------------------
    // SEARCH (filters whatever is currently loaded in `data`)
    // ----------------------------------------------------------
    private void setupSearch() {

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {

            if (newVal == null || newVal.trim().isEmpty()) {
                filteredData.setPredicate(p -> true);
                return;
            }

            String s = newVal.toLowerCase();

            filteredData.setPredicate(record -> {
                String name = record.getName() == null ? "" : record.getName().toLowerCase();
                return name.contains(s)
                        || String.valueOf(record.getEntryLogId()).contains(s)
                        || String.valueOf(record.getVisitorId()).contains(s);
            });
        });
    }

    // ----------------------------------------------------------
    // BUTTON ACTIONS
    // ----------------------------------------------------------
    private void setupButtons() {

        btnViewAll.setOnAction(e -> loadAll());

        btnViewTimeIn.setOnAction(e -> loadTimeIn());

        btnViewTimeOut.setOnAction(e -> loadTimeOut());

        // ✅ Generate Report does NOT modify table
        btnGenerateReport.setOnAction(e -> generateReport());
    }

    // ----------------------------------------------------------
    // REPORT (does NOT call loadAll, so table stays the same)
    // ----------------------------------------------------------
    private void generateReport() {

        LocalDate today = LocalDate.now();
        ZoneId zone = ZoneId.systemDefault();

        Date startOfToday = Date.from(today.atStartOfDay(zone).toInstant());
        Date startOfTomorrow = Date.from(today.plusDays(1).atStartOfDay(zone).toInstant());

        long enteredToday = collection.countDocuments(and(
                exists("entryTime"),
                gte("entryTime", startOfToday),
                lt("entryTime", startOfTomorrow)
        ));

        long exitedToday = collection.countDocuments(and(
                exists("exitTime"),
                gte("exitTime", startOfToday),
                lt("exitTime", startOfTomorrow)
        ));

        StringBuilder report = new StringBuilder();
        report.append("===== PARKING SUMMARY TODAY =====\n\n");
        report.append("Entries Today : ").append(enteredToday).append("\n");
        report.append("Exits Today   : ").append(exitedToday).append("\n");

        showReportDialog("Parking Summary", report.toString());
    }

    private void showReportDialog(String title, String content) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText("Report Summary");

        TextArea area = new TextArea(content);
        area.setEditable(false);
        area.setWrapText(true);

        alert.getDialogPane().setContent(area);
        alert.getDialogPane().setPrefSize(450, 300);
        alert.showAndWait();
    }
}
