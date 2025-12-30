package iparking.controller;

import iparking.dao.OffenseLogDAO;
import iparking.model.OffenseLog;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class OffenseViewController {

    @FXML private TextField searchField;
    @FXML private Button btnShowAll;
    @FXML private Button btnShowUnpaid;
    @FXML private Button btnGenerateReport;
    @FXML private TableView<OffenseLog> tableView;

    @FXML private TableColumn<OffenseLog, String> colUser;
    @FXML private TableColumn<OffenseLog, String> colPenalty;
    @FXML private TableColumn<OffenseLog, Double> colAmount;
    @FXML private TableColumn<OffenseLog, String> colStatus;
    @FXML private TableColumn<OffenseLog, String> colDate;
    @FXML private TableColumn<OffenseLog, Void> colAction;

    private OffenseLogDAO dao = new OffenseLogDAO();
    private ObservableList<OffenseLog> masterList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadTable();
        setupSearch();
        setupFilters();
        setupActionColumn();
        centerAlignColumns();
        setupReportButton();
        setupColumnResizePolicy();
        colorStatusColumn();
        colAction.setPrefWidth(60); // Make the action column bigger
    }

    private void setupColumnResizePolicy() {
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadTable() {
        List<OffenseLog> logs = dao.getAllLogs();
        masterList.setAll(logs);

        colUser.setCellValueFactory(new PropertyValueFactory<>("userName"));
        colPenalty.setCellValueFactory(new PropertyValueFactory<>("penaltyType"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colDate.setCellValueFactory(cellData -> {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            return new javafx.beans.property.SimpleStringProperty(sdf.format(cellData.getValue().getDate()));
        });

        tableView.setItems(masterList);
    }

    private void centerAlignColumns() {
        centerAlignStringColumn(colUser);
        centerAlignStringColumn(colPenalty);
        centerAlignStringColumn(colDate);
        centerAlignDoubleColumn(colAmount);
    }

    private void centerAlignStringColumn(TableColumn<OffenseLog, String> column) {
        column.setCellFactory(tc -> {
            TableCell<OffenseLog, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item);
                }
            };
            cell.setAlignment(Pos.CENTER);
            return cell;
        });
    }

    private void centerAlignDoubleColumn(TableColumn<OffenseLog, Double> column) {
        column.setCellFactory(tc -> {
            TableCell<OffenseLog, Double> cell = new TableCell<>() {
                @Override
                protected void updateItem(Double item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : String.format("%.2f", item));
                }
            };
            cell.setAlignment(Pos.CENTER);
            return cell;
        });
    }

    private void colorStatusColumn() {
        colStatus.setCellFactory(tc -> {
            TableCell<OffenseLog, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        if ("Pending".equalsIgnoreCase(item)) {
                            setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                        } else if ("Settled".equalsIgnoreCase(item)) {
                            setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                        } else {
                            setStyle("");
                        }
                    }
                }
            };
            cell.setAlignment(Pos.CENTER);
            return cell;
        });
    }

    private void setupSearch() {
        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            String keyword = newValue.toLowerCase();
            ObservableList<OffenseLog> filtered = FXCollections.observableArrayList();
            for (OffenseLog log : masterList) {
                if (log.getUserName().toLowerCase().contains(keyword) ||
                    log.getPenaltyType().toLowerCase().contains(keyword)) {
                    filtered.add(log);
                }
            }
            tableView.setItems(filtered);
        });
    }

    private void setupFilters() {
        btnShowAll.setOnAction(e -> tableView.setItems(masterList));
        btnShowUnpaid.setOnAction(e -> {
            ObservableList<OffenseLog> filtered = FXCollections.observableArrayList();
            for (OffenseLog log : masterList) {
                if (log.getStatus().equalsIgnoreCase("Pending")) {
                    filtered.add(log);
                }
            }
            tableView.setItems(filtered);
        });
    }

    private void setupActionColumn() {
        Callback<TableColumn<OffenseLog, Void>, TableCell<OffenseLog, Void>> cellFactory = param -> new TableCell<>() {
            private final ImageView icon = new ImageView(new Image(getClass().getResourceAsStream("/iparking/icon/renew.png")));
            private final HBox container = new HBox(icon);

            {
                icon.setFitWidth(24);
                icon.setFitHeight(24);
                icon.setPreserveRatio(true);
                container.setAlignment(Pos.CENTER);
                container.setOnMouseClicked(e -> {
                    OffenseLog log = getTableView().getItems().get(getIndex());
                    if (log != null && "Pending".equalsIgnoreCase(log.getStatus())) {
                        // Confirmation alert
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                        confirm.setTitle("Confirm Resolve");
                        confirm.setHeaderText(null);
                        confirm.setContentText("Are you sure you want to mark this offense as Settled?");
                        Optional<ButtonType> result = confirm.showAndWait();
                        if (result.isPresent() && result.get() == ButtonType.OK) {
                            dao.resolveOffense(log.getOffenseId());
                            log.setStatus("Settled");
                            masterList.setAll(dao.getAllLogs());
                            tableView.refresh();

                            // Success alert
                            Alert success = new Alert(Alert.AlertType.INFORMATION);
                            success.setTitle("Success");
                            success.setHeaderText(null);
                            success.setContentText("Offense has been resolved successfully!");
                            success.showAndWait();
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    OffenseLog log = getTableRow().getItem();
                    if (log != null && "Pending".equalsIgnoreCase(log.getStatus())) {
                        setGraphic(container);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        };

        colAction.setCellFactory(cellFactory);
    }

    private void setupReportButton() {
        if (btnGenerateReport != null) {
            btnGenerateReport.setOnAction(e -> generateDailyReport());
        }
    }

    private void generateDailyReport() {
        Map<String, List<OffenseLog>> offensesByDate = masterList.stream()
                .collect(Collectors.groupingBy(log -> {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    return sdf.format(log.getDate());
                }));

        StringBuilder report = new StringBuilder();
        report.append("=== DAILY OFFENSE REPORT ===\n\n");
        report.append(String.format("%-15s %-20s %-15s\n", "Date", "User", "Offense Count"));
        report.append("------------------------------------------------------------\n");

        List<String> sortedDates = new ArrayList<>(offensesByDate.keySet());
        Collections.sort(sortedDates, Collections.reverseOrder());

        int totalOffenses = 0;
        for (String date : sortedDates) {
            List<OffenseLog> dayOffenses = offensesByDate.get(date);
            Map<String, Long> userOffenseCount = dayOffenses.stream()
                    .collect(Collectors.groupingBy(
                            OffenseLog::getUserName,
                            Collectors.counting()
                    ));
            for (Map.Entry<String, Long> entry : userOffenseCount.entrySet()) {
                report.append(String.format("%-15s %-20s %-15d\n",
                        date, entry.getKey(), entry.getValue()));
                totalOffenses += entry.getValue();
            }
        }

        report.append("------------------------------------------------------------\n");
        report.append(String.format("Total Offenses: %d\n", totalOffenses));
        report.append(String.format("Total Days: %d\n", sortedDates.size()));

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Daily Offense Report");
        alert.setHeaderText("Offense Statistics by Day");

        TextArea textArea = new TextArea(report.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefRowCount(20);
        textArea.setPrefColumnCount(60);

        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setPrefSize(600, 500);
        alert.showAndWait();
    }
}
