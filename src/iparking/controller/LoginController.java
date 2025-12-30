// ==============================
// LoginController.java (FULL)
// Fixes: no DB call during FXML load, DB work runs in background Task (no UI freeze)
// ==============================
package iparking.controller;

import iparking.dao.AdminDAO;
import iparking.model.Admin;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.bson.Document;
import org.mindrot.jbcrypt.BCrypt;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    // IMPORTANT: do NOT create AdminDAO here (it will connect during FXML load)
    private AdminDAO adminDAO;

    @FXML
    private void handleLogin() {
        final String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        final String password = passwordField.getText() == null ? "" : passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields",
                    "Please enter username and password.");
            return;
        }

        // Run MongoDB work in background so UI doesn't hang on DNS timeout
        Task<LoginResult> task = new Task<>() {
            @Override
            protected LoginResult call() {
                adminDAO = new AdminDAO(); // connect only when user clicks login

                // If admins collection is empty, create first SuperAdmin
                if (adminDAO.countAdmins() == 0) {
                    Admin superAdmin = new Admin();
                    superAdmin.setUsername(username);
                    superAdmin.setPassword(password);
                    superAdmin.setRoleType("SuperAdmin");

                    boolean created = adminDAO.addAdmin(superAdmin);
                    if (!created) {
                        return LoginResult.error("Failed to create first SuperAdmin.");
                    }

                    return LoginResult.success("SuperAdmin", true); // createdFirstSuperAdmin = true
                }

                Document adminDoc = adminDAO.findAdminByUsername(username);

                if (adminDoc == null || !"Active".equals(adminDoc.getString("status"))) {
                    return LoginResult.error("Invalid username or inactive account.");
                }

                String hashed = adminDoc.getString("password");
                if (hashed == null || !BCrypt.checkpw(password, hashed)) {
                    return LoginResult.error("Invalid password.");
                }

                String role = adminDoc.getString("role");
                if (role == null) {
                    return LoginResult.error("Account has no role assigned.");
                }

                return LoginResult.success(role, false);
            }
        };

        task.setOnSucceeded(e -> {
            LoginResult result = task.getValue();

            if (!result.ok) {
                showAlert(Alert.AlertType.ERROR, "Login Failed", result.message);
                return;
            }

            if (result.createdFirstSuperAdmin) {
                showAlert(Alert.AlertType.INFORMATION, "SuperAdmin Created",
                        "First SuperAdmin created. Welcome, " + username + "!");
            }

            String fxmlPath;
            switch (result.role) {
                case "SuperAdmin":
                    fxmlPath = "/iparking/views/dashboard.fxml";
                    break;
                case "Admin":
                    fxmlPath = "/iparking/views/AdminDashboard.fxml";
                    break;
                default:
                    showAlert(Alert.AlertType.ERROR, "Access Denied",
                            "Your role does not have access: " + result.role);
                    return;
            }

            if (loadPage(fxmlPath)) {
                ((Stage) usernameField.getScene().getWindow()).close();
            }
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Cannot connect to MongoDB.\n\n" + ex.getMessage());
        });

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private boolean loadPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("iParking System");
            stage.setScene(new Scene(root, 1366, 768));
            stage.show();

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Load Error",
                    "Cannot load page: " + fxmlPath);
            return false;
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Small helper class for returning results from background Task
    private static class LoginResult {
        final boolean ok;
        final String role;
        final boolean createdFirstSuperAdmin;
        final String message;

        private LoginResult(boolean ok, String role, boolean createdFirstSuperAdmin, String message) {
            this.ok = ok;
            this.role = role;
            this.createdFirstSuperAdmin = createdFirstSuperAdmin;
            this.message = message;
        }

        static LoginResult success(String role, boolean createdFirstSuperAdmin) {
            return new LoginResult(true, role, createdFirstSuperAdmin, null);
        }

        static LoginResult error(String message) {
            return new LoginResult(false, null, false, message);
        }
    }
}
