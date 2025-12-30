package iparking.controller;

import iparking.dao.AdminDAO;
import iparking.model.Admin;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.geometry.Pos;

import java.util.Optional;

public class AdminController {

    @FXML private TextField txtSearch;
    @FXML private TableView<Admin> tblAdmins;
    @FXML private TableColumn<Admin, Integer> colAdminID;
    @FXML private TableColumn<Admin, String> colUsername;
    @FXML private TableColumn<Admin, String> colRoleType;
    @FXML private TableColumn<Admin, Void> colActions;
    @FXML private Button btnGenerateReport;

    private final ObservableList<Admin> adminList = FXCollections.observableArrayList();
    private final AdminDAO adminDAO = new AdminDAO();

    @FXML
    public void initialize() {
        colAdminID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colRoleType.setCellValueFactory(new PropertyValueFactory<>("roleType"));

        centerColumnText(colAdminID);
        centerColumnText(colUsername);
        centerColumnText(colRoleType);

        setupActionColumn();
        tblAdmins.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadAdmins();
        
        if (btnGenerateReport != null) {
            btnGenerateReport.setOnAction(e -> generateReport());
        }
    }

    private <T> void centerColumnText(TableColumn<Admin, T> column) {
        column.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.toString());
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

                Admin admin = getTableView().getItems().get(getIndex());

                Button btnEdit = new Button();
                btnEdit.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/iparking/icon/pen.png"), 20, 20, true, true)));
                btnEdit.setStyle("-fx-background-color: transparent;");
                btnEdit.setOnAction(e -> handleEditAdmin(admin));

                Button btnDelete = new Button();
                btnDelete.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/iparking/icon/delete.png"), 20, 20, true, true)));
                btnDelete.setStyle("-fx-background-color: transparent;");
                btnDelete.setDisable("SuperAdmin".equals(admin.getRoleType()));
                btnDelete.setOnAction(e -> handleDeleteAdmin(admin));

                HBox box = new HBox(8, btnEdit, btnDelete);
                box.setStyle("-fx-alignment: CENTER;");
                setGraphic(box);
            }
        });
    }

    private void loadAdmins() {
        adminList.setAll(adminDAO.getAllAdmins());
        tblAdmins.setItems(adminList);
    }

    @FXML
    private void searchAdmins() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            tblAdmins.setItems(adminList);
            return;
        }
        tblAdmins.setItems(FXCollections.observableArrayList(adminDAO.searchAdmins(keyword)));
    }

    @FXML
    private void handleAddAdmin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/iparking/views/AdminForm.fxml"));
            Parent root = loader.load();
            AddAdminFormController controller = loader.getController();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Add Admin");
            stage.setResizable(false);
            stage.showAndWait();

            loadAdmins();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleEditAdmin(Admin admin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/iparking/views/AdminForm.fxml"));
            Parent root = loader.load();
            AddAdminFormController controller = loader.getController();
            controller.loadAdminForEdit(admin);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Edit Admin");
            stage.setResizable(false);
            stage.showAndWait();

            loadAdmins();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleDeleteAdmin(Admin admin) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete admin " + admin.getUsername() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (adminDAO.deleteAdmin(admin.getId())) {
                adminList.remove(admin);
                tblAdmins.refresh();
            }
        }
    }
    
    @FXML
    private void generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== ADMIN MANAGEMENT REPORT ===\n\n");
        report.append(String.format("%-10s %-25s %-15s\n", "ID", "Username", "Role Type"));
        report.append("--------------------------------------------------------\n");
        
        long superAdminCount = adminList.stream()
                .filter(a -> "SuperAdmin".equalsIgnoreCase(a.getRoleType()))
                .count();
        long adminCount = adminList.stream()
                .filter(a -> "Admin".equalsIgnoreCase(a.getRoleType()))
                .count();
        long activeCount = adminList.stream()
                .filter(a -> "Active".equalsIgnoreCase(a.getStatus()))
                .count();
        
        for (Admin admin : adminList) {
            report.append(String.format("%-10s %-25s %-15s\n",
                    admin.getId(),
                    admin.getUsername() != null ? admin.getUsername() : "",
                    admin.getRoleType() != null ? admin.getRoleType() : ""));
        }
        
        report.append("--------------------------------------------------------\n");
        report.append(String.format("Total Admins: %d\n", adminList.size()));
        report.append(String.format("Super Admins: %d\n", superAdminCount));
        report.append(String.format("Regular Admins: %d\n", adminCount));
        report.append(String.format("Active Admins: %d\n", activeCount));
        
        showReportDialog("Admin Management Report", report.toString());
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
