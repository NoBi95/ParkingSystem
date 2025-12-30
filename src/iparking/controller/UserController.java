package iparking.controller;

import iparking.dao.UserDAO;
import iparking.model.User;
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

import java.io.IOException;
import java.util.Optional;

public class UserController {

    @FXML private TableView<User> tblUsers;
    @FXML private TableColumn<User, String> colID;
    @FXML private TableColumn<User, String> colName, colAddress, colGender, colPhone, colType;
    @FXML private TableColumn<User, String> colSchoolId;
    @FXML private TableColumn<User, Void> colActions;
    @FXML private TextField txtSearch;
    @FXML private Button btnGenerateReport;

    private final UserDAO userDAO = new UserDAO();
    private final ObservableList<User> userList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colActions.setPrefWidth(160);

        // Bind columns
        colID.setCellValueFactory(new PropertyValueFactory<>("userID"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("userType"));
        colSchoolId.setCellValueFactory(new PropertyValueFactory<>("schoolId"));

        // Center text
        centerColumnText(colID);
        centerColumnText(colName);
        centerColumnText(colAddress);
        centerColumnText(colGender);
        centerColumnText(colPhone);
        centerColumnText(colType);
        centerColumnText(colSchoolId);

        setupActionColumn();
        tblUsers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        loadUsers();

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> searchUsers());

        if (btnGenerateReport != null) {
            btnGenerateReport.setOnAction(e -> generateReport());
        }
    }

    private <T> void centerColumnText(TableColumn<User, T> column) {
        column.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.toString());
                setAlignment(Pos.CENTER);
            }
        });
    }

    private void setupActionColumn() {
        colActions.setCellFactory(param -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }

                User user = getTableView().getItems().get(getIndex());

                Button btnEdit = createIconButton("/iparking/icon/pen.png", e -> openUserForm(user));
                Button btnVehicle = createIconButton("/iparking/icon/car.png", e -> openVehicleForm(user));
                Button btnDelete = createIconButton("/iparking/icon/delete.png", e -> deleteUser(user));

                HBox box = new HBox(10, btnEdit, btnVehicle, btnDelete);
                box.setAlignment(Pos.CENTER);
                setGraphic(box);
            }
        });
    }

    private Button createIconButton(String iconPath, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(iconPath), 20, 20, true, true));
        Button btn = new Button();
        btn.setGraphic(icon);
        btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        btn.setOnAction(action);
        return btn;
    }

    private void loadUsers() {
        userList.setAll(userDAO.getAllUsers());
        tblUsers.setItems(userList);
    }

    @FXML
    private void addUser() { openUserForm(null); }

    private void openUserForm(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/iparking/views/UserForm.fxml"));
            Parent root = loader.load();
            UserFormController controller = loader.getController();
            if (user != null) controller.setUser(user);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle(user == null ? "Add User" : "Edit User");
            stage.showAndWait();
            loadUsers();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void openVehicleForm(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/iparking/views/VehicleForm.fxml"));
            Parent root = loader.load();
            VehicleFormController controller = loader.getController();
            controller.setUser(user);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Vehicles - " + user.getName());
            stage.showAndWait();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void deleteUser(User user) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete user: " + user.getName() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (userDAO.softDeleteUser(user.getUserID())) {
                userList.remove(user);
                tblUsers.refresh();
            }
        }
    }

    private void searchUsers() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            tblUsers.setItems(userList);
            return;
        }
        userList.setAll(userDAO.searchUsers(keyword));
        tblUsers.setItems(userList);
    }

    @FXML
    private void generateReport() {
        long totalUsers = userList.size();

        long studentCount = userList.stream()
                .filter(u -> "Student".equalsIgnoreCase(u.getUserType()))
                .count();

        long staffCount = userList.stream()
                .filter(u -> "Staff".equalsIgnoreCase(u.getUserType()))
                .count();

        StringBuilder report = new StringBuilder();
        report.append("=== USER SUMMARY REPORT ===\n\n");
        report.append("Total Users : ").append(totalUsers).append("\n");
        report.append("Students    : ").append(studentCount).append("\n");
        report.append("Staff       : ").append(staffCount).append("\n");

        showReportDialog("User Summary Report", report.toString());
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void showReportDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText("Report Statistics");

        TextArea textArea = new TextArea(content);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefRowCount(25);
        textArea.setPrefColumnCount(80);

        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setPrefSize(700, 600);
        alert.showAndWait();
    }
}
