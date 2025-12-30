package iparking.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import iparking.dao.AdminDAO;
import iparking.model.Admin;

public class AddAdminFormController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cbRoleType;

    private Admin editAdmin = null;
    private final AdminDAO adminDAO = new AdminDAO();

    @FXML
    public void initialize() {
        cbRoleType.getItems().addAll("Moderator", "Admin"); // exclude SuperAdmin
    }

    @FXML
    private void handleSave() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        String roleType = cbRoleType.getValue();

        if (username.isEmpty() || (editAdmin == null && password.isEmpty()) || roleType == null) {
            new Alert(Alert.AlertType.WARNING, "All fields are required!").show();
            return;
        }

        if (editAdmin == null) {
            Admin admin = new Admin();
            admin.setUsername(username);
            admin.setPassword(password);
            admin.setRoleType(roleType);

            if (adminDAO.addAdmin(admin)) {
                new Alert(Alert.AlertType.INFORMATION, "Admin added successfully!").show();
                closeForm();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to add admin! SuperAdmin exists or DB error.").show();
            }

        } else {
            editAdmin.setUsername(username);
            if (adminDAO.updateAdmin(editAdmin)) {
                new Alert(Alert.AlertType.INFORMATION, "Admin updated successfully!").show();
                closeForm();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to update admin!").show();
            }
        }
    }

    public void loadAdminForEdit(Admin admin) {
        this.editAdmin = admin;
        txtUsername.setText(admin.getUsername());
        txtPassword.setVisible(false);
        cbRoleType.setValue(admin.getRoleType());
        cbRoleType.setDisable(true); // cannot change role
    }

    @FXML private void handleCancel() { closeForm(); }

    private void closeForm() {
        Stage stage = (Stage) txtUsername.getScene().getWindow();
        stage.close();
    }
}
