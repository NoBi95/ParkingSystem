package iparking.controller;

import iparking.dao.VehicleDAO;
import iparking.model.VehicleModel;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class VehicleViewController {

    @FXML private TableView<VehicleModel> tblVehicleView;
    @FXML private TableColumn<VehicleModel, String> colUserName;
    @FXML private TableColumn<VehicleModel, String> colVehicleType;
    @FXML private TableColumn<VehicleModel, String> colPlateNumber;
    @FXML private TableColumn<VehicleModel, Date> colExpiryDate;
    @FXML private TableColumn<VehicleModel, String> colStatus;
    @FXML private TableColumn<VehicleModel, Void> colAction;

    @FXML private TextField txtSearch;
    @FXML private Label lblExpiredCount;
    @FXML private Button btnGenerateReport;

    // ✅ NEW BUTTON
    @FXML private Button btnShowInactive;

    private final ObservableList<VehicleModel> vehicleList = FXCollections.observableArrayList();
    private final VehicleDAO vehicleDAO = new VehicleDAO();

    // ✅ toggle state
    private boolean showingInactiveOnly = false;

    @FXML
    private void initialize() {
        tblVehicleView.setFixedCellSize(40);
        tblVehicleView.setPrefHeight(400);

        setupTable();
        loadVehicles();
        tblVehicleView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        txtSearch.textProperty().addListener((obs, oldText, newText) -> filterList(newText));

        if (btnGenerateReport != null) {
            btnGenerateReport.setOnAction(e -> generateReport());
        }

        // ✅ toggle inactive button
        if (btnShowInactive != null) {
            btnShowInactive.setOnAction(e -> toggleInactiveView());
            btnShowInactive.setText("Show Inactive");
        }
    }

    private void setupTable() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");

        colUserName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUserName()));
        colVehicleType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleType()));
        colPlateNumber.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlateNumber()));

        colExpiryDate.setCellValueFactory(c -> {
            Date expiry = new Date(c.getValue().getCreatedAt().getTime() + 365L * 24 * 60 * 60 * 1000);
            c.getValue().setStatus(expiry.before(new Date()) ? "Inactive" : "Active");
            return new SimpleObjectProperty<>(expiry);
        });

        colExpiryDate.setCellFactory(column -> new TableCell<VehicleModel, Date>() {
            @Override
            protected void updateItem(Date date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) setText(null);
                else {
                    setText(dateFormat.format(date));
                    setAlignment(Pos.CENTER);
                }
            }
        });

        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colStatus.setCellFactory(column -> new TableCell<VehicleModel, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    setAlignment(Pos.CENTER);
                    if ("Active".equalsIgnoreCase(status)) {
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    }
                }
            }
        });

        centerColumn(colUserName);
        centerColumn(colVehicleType);
        centerColumn(colPlateNumber);

        colAction.setCellFactory(tv -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                VehicleModel vehicle = getTableView().getItems().get(getIndex());

                ImageView imgView = new ImageView(
                        new Image(getClass().getResourceAsStream("/iparking/icon/renew.png"), 30, 30, true, true)
                );
                imgView.setPickOnBounds(true);
                imgView.setStyle("-fx-cursor: hand;");
                imgView.setDisable(false);

                imgView.setOnMouseClicked(event -> {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Confirm Renewal");
                    confirm.setHeaderText(null);
                    confirm.setContentText("Are you sure you want to renew this vehicle?");

                    ButtonType yesBtn = new ButtonType("Yes", ButtonBar.ButtonData.YES);
                    ButtonType noBtn = new ButtonType("No", ButtonBar.ButtonData.NO);

                    confirm.getButtonTypes().setAll(yesBtn, noBtn);

                    confirm.showAndWait().ifPresent(type -> {
                        if (type == yesBtn) {
                            boolean success = vehicleDAO.renewVehicleForView(vehicle.getVehicleID());
                            if (success) {
                                loadVehicles();
                                Alert info = new Alert(Alert.AlertType.INFORMATION, "Vehicle renewed successfully!");
                                info.showAndWait();
                            } else {
                                Alert error = new Alert(Alert.AlertType.ERROR, "Failed to renew vehicle!");
                                error.showAndWait();
                            }
                        }
                    });
                });

                HBox hbox = new HBox(imgView);
                hbox.setAlignment(Pos.CENTER);
                setGraphic(hbox);
            }
        });
    }

    private <T> void centerColumn(TableColumn<VehicleModel, T> column) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setAlignment(Pos.CENTER);
            }
        });
    }

    private void loadVehicles() {
        List<VehicleModel> list = vehicleDAO.getVehiclesForView();
        vehicleList.setAll(list);
        applyCurrentView(); // ✅ apply toggle mode
        updateExpiredCount();
    }

    // ✅ apply current view (all or inactive only)
    private void applyCurrentView() {
        if (showingInactiveOnly) {
            ObservableList<VehicleModel> inactive = FXCollections.observableArrayList();
            for (VehicleModel v : vehicleList) {
                if ("Inactive".equalsIgnoreCase(v.getStatus())) inactive.add(v);
            }
            tblVehicleView.setItems(inactive);
        } else {
            tblVehicleView.setItems(vehicleList);
        }
    }

    // ✅ toggle button action
    private void toggleInactiveView() {
        showingInactiveOnly = !showingInactiveOnly;

        if (btnShowInactive != null) {
            btnShowInactive.setText(showingInactiveOnly ? "Show All" : "Show Inactive");
        }

        // reset search when switching mode (optional but cleaner)
        txtSearch.clear();

        applyCurrentView();
        updateExpiredCount();
    }

    private void filterList(String keyword) {
        ObservableList<VehicleModel> sourceList;

        // ✅ filter within current view mode
        if (showingInactiveOnly) {
            sourceList = FXCollections.observableArrayList();
            for (VehicleModel v : vehicleList) {
                if ("Inactive".equalsIgnoreCase(v.getStatus())) sourceList.add(v);
            }
        } else {
            sourceList = vehicleList;
        }

        if (keyword == null || keyword.isEmpty()) {
            tblVehicleView.setItems(sourceList);
            return;
        }

        String lower = keyword.toLowerCase();
        ObservableList<VehicleModel> filtered = FXCollections.observableArrayList();

        for (VehicleModel v : sourceList) {
            if ((v.getUserName() != null && v.getUserName().toLowerCase().contains(lower)) ||
                (v.getPlateNumber() != null && v.getPlateNumber().toLowerCase().contains(lower))) {
                filtered.add(v);
            }
        }

        tblVehicleView.setItems(filtered);
    }

    private void updateExpiredCount() {
        long inactiveCount = vehicleList.stream()
                .filter(v -> "Inactive".equalsIgnoreCase(v.getStatus()))
                .count();

        if (lblExpiredCount != null) {
            lblExpiredCount.setText("Inactive Vehicles: " + inactiveCount);
        }
    }

    @FXML
    private void generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== VEHICLE EXPIRY REPORT ===\n\n");

        long activeCount = vehicleList.stream()
                .filter(v -> "Active".equalsIgnoreCase(v.getStatus()))
                .count();

        long inactiveCount = vehicleList.stream()
                .filter(v -> "Inactive".equalsIgnoreCase(v.getStatus()))
                .count();

        long carCount = vehicleList.stream()
                .filter(v -> v.getVehicleType() != null && v.getVehicleType().toLowerCase().contains("car"))
                .count();

        long motorcycleCount = vehicleList.stream()
                .filter(v -> v.getVehicleType() != null && v.getVehicleType().toLowerCase().contains("motor"))
                .count();

        report.append("-------------------------------------------------------------------------------------------\n");
        report.append(String.format("Total Vehicles: %d\n", vehicleList.size()));
        report.append(String.format("Active Vehicles: %d\n", activeCount));
        report.append(String.format("Expired/Inactive Vehicles: %d\n", inactiveCount));
        report.append(String.format("Cars: %d\n", carCount));
        report.append(String.format("Motorcycles: %d\n", motorcycleCount));

        showReportDialog("Vehicle Expiry Report", report.toString());
    }

    private void showReportDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText("Report Statistics");

        TextArea textArea = new TextArea(content);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefRowCount(25);
        textArea.setPrefColumnCount(90);

        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setPrefSize(500, 300);
        alert.showAndWait();
    }
}
