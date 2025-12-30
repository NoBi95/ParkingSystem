package iparking.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import iparking.dao.UserDAO;
import iparking.model.User;

import java.util.Date;

public class UserFormController {

    @FXML private TextField txtName;
    @FXML private TextField txtSchoolID;
    @FXML private TextField txtAddress;
    @FXML private TextField txtPhone;

    @FXML private ComboBox<String> cbGender;
    @FXML private ComboBox<String> cbUserType;

    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    private User currentUser;
    private final UserDAO userDAO = new UserDAO();
    private boolean saved = false;
    private boolean skipVehicleForm = false;

    @FXML
    public void initialize() {
        cbUserType.getItems().addAll("Student", "Staff");
        cbGender.getItems().addAll("Male", "Female");

        btnSave.setOnAction(e -> saveUser());
        btnCancel.setOnAction(e -> ((Stage) btnCancel.getScene().getWindow()).close());
    }

    public void setUser(User user) {
        this.currentUser = user;
        if (user != null) {
            txtName.setText(user.getName());
            txtSchoolID.setText(user.getSchoolID());
            txtAddress.setText(user.getAddress());
            txtPhone.setText(user.getPhoneNumber());
            cbGender.setValue(user.getGender());
            cbUserType.setValue(user.getUserType());
        }
    }

    public void setSkipVehicleForm(boolean skip) {
        this.skipVehicleForm = skip;
    }

    private void saveUser() {
        String name = txtName.getText().trim();
        String schoolId = txtSchoolID.getText().trim();
        String address = txtAddress.getText().trim();
        String phone = txtPhone.getText().trim();
        String gender = cbGender.getValue();
        String type = cbUserType.getValue();

        // Basic validation (including School ID)
        if (name.isEmpty() || schoolId.isEmpty() || address.isEmpty() || phone.isEmpty()
                || gender == null || type == null) {
            new Alert(Alert.AlertType.ERROR, "Please fill all fields").showAndWait();
            return;
        }

        boolean isNewUser = (currentUser == null || currentUser.getUserID() == null);
        if (currentUser == null) {
            currentUser = new User();
        }

        currentUser.setName(name);
        currentUser.setSchoolID(schoolId);
        currentUser.setAddress(address);
        currentUser.setPhoneNumber(phone);
        currentUser.setGender(gender);
        currentUser.setUserType(type);
        if (isNewUser) {
            currentUser.setCreatedAt(new Date());
        }

        boolean success = isNewUser
                ? userDAO.addUser(currentUser)
                : userDAO.updateUser(currentUser);

        if (success) {
            saved = true;
            if (isNewUser && !skipVehicleForm) {
                openVehicleForm(currentUser);
            }
            ((Stage) btnSave.getScene().getWindow()).close();
        } else {
            new Alert(Alert.AlertType.ERROR, "Failed to save user!").showAndWait();
        }
    }

    private void openVehicleForm(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/iparking/views/VehicleForm.fxml")
            );
            Parent root = loader.load();

            VehicleFormController controller = loader.getController();
            controller.setUser(user);

            Stage stage = new Stage();
            stage.setTitle("Register Vehicle");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to open Vehicle Form!").showAndWait();
        }
    }

    public boolean wasSaved() {
        return saved;
    }

    public User getSavedUser() {
        return currentUser;
    }
}
