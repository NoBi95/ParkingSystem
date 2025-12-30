package iparking.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import iparking.dao.PenaltyDAO;
import iparking.model.Penalty;

public class PenaltyController {

    @FXML private TableView<Penalty> tblPenalty;
    @FXML private TableColumn<Penalty, String> colPenaltyType;
    @FXML private TableColumn<Penalty, Double> colAmount;
    @FXML private TableColumn<Penalty, Void> colActions;

    @FXML private TextField txtSearch;
    @FXML private Button btnAddPenalty;
    @FXML private Button btnGenerateReport;

    private final ObservableList<Penalty> penaltyList = FXCollections.observableArrayList();
    private final PenaltyDAO dao = new PenaltyDAO();

    @FXML
    public void initialize() {
        colPenaltyType.setCellValueFactory(new PropertyValueFactory<>("penaltyType"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        centerColumnText(colPenaltyType);
        centerColumnText(colAmount);
        setupActionColumn();

        tblPenalty.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadData();

        txtSearch.textProperty().addListener((obs, o, n) -> filterData(n));
        btnAddPenalty.setOnAction(e -> openPenaltyForm(null));
        
        if (btnGenerateReport != null) {
            btnGenerateReport.setOnAction(e -> generateReport());
        }
    }

    private <T> void centerColumnText(TableColumn<Penalty, T> column) {
        column.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setAlignment(Pos.CENTER);
            }
        });
    }

    private void setupActionColumn() {
        colActions.setCellFactory(param -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                Penalty p = getTableView().getItems().get(getIndex());

                Button btnEdit = createIconButton("/iparking/icon/pen.png", e -> openPenaltyForm(p));
                Button btnDelete = createIconButton("/iparking/icon/delete.png", e -> deletePenalty(p));

                HBox h = new HBox(8, btnEdit, btnDelete);
                h.setAlignment(Pos.CENTER);
                setGraphic(h);
            }
        });
    }

    private Button createIconButton(String icon, javafx.event.EventHandler<javafx.event.ActionEvent> event) {
        ImageView iv = new ImageView(new Image(getClass().getResourceAsStream(icon), 20, 20, true, true));
        Button btn = new Button();
        btn.setGraphic(iv);
        btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        btn.setOnAction(event);
        return btn;
    }

    public void loadData() {
        penaltyList.clear();
        penaltyList.addAll(dao.getAllPenalties());
        tblPenalty.setItems(penaltyList);
    }

    private void deletePenalty(Penalty p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete: " + p.getPenaltyType() + "?",
                ButtonType.OK, ButtonType.CANCEL);

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            dao.deletePenalty(p.getPenaltyID());
            penaltyList.remove(p);
            tblPenalty.refresh();
        }
    }

    private void openPenaltyForm(Penalty p) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/iparking/views/PenaltyForm.fxml"));
            Parent root = loader.load();

            PenaltyFormController controller = loader.getController();
            controller.setPenaltyController(this);
            controller.setPenalty(p);

            Stage stage = new Stage();
            stage.setTitle(p == null ? "Add Penalty" : "Edit Penalty");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            loadData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void filterData(String kw) {
        if (kw == null || kw.isEmpty()) {
            tblPenalty.setItems(penaltyList);
            return;
        }

        tblPenalty.setItems(penaltyList.filtered(p ->
                p.getPenaltyType().toLowerCase().contains(kw.toLowerCase())
        ));
    }
    
    @FXML
    private void generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== PENALTY MANAGEMENT REPORT ===\n\n");
        report.append(String.format("%-30s %-15s\n", "Penalty Type", "Amount"));
        report.append("--------------------------------------------------------\n");
        
        double totalAmount = 0;
        for (Penalty p : penaltyList) {
            report.append(String.format("%-30s $%-15.2f\n",
                    p.getPenaltyType() != null ? p.getPenaltyType() : "",
                    p.getAmount()));
            totalAmount += p.getAmount();
        }
        
        report.append("--------------------------------------------------------\n");
        report.append(String.format("Total Penalty Types: %d\n", penaltyList.size()));
        report.append(String.format("Total Amount: $%.2f\n", totalAmount));
        report.append(String.format("Average Amount: $%.2f\n", 
                penaltyList.isEmpty() ? 0 : totalAmount / penaltyList.size()));
        
        showReportDialog("Penalty Management Report", report.toString());
    }
    
    private void showReportDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText("Report Statistics");
        
        TextArea textArea = new TextArea(content);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefRowCount(20);
        textArea.setPrefColumnCount(60);
        
        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setPrefSize(600, 500);
        alert.showAndWait();
    }
}
