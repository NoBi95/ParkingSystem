package iparking.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import iparking.dao.VehicleDAO;
import iparking.model.User;
import iparking.model.Vehicle;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;

public class VehicleFormController {

    @FXML private ComboBox<String> cbVehicleType;
    @FXML private TextField txtColor;
    @FXML private TextField txtPlate;
    @FXML private TextField txtFee;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private User currentUser;
    private boolean saved = false;
    private Vehicle savedVehicle;

    public void setUser(User user) {
        this.currentUser = user;
    }

    @FXML
    public void initialize() {
        cbVehicleType.getItems().addAll("Car", "Motorcycle");
        cbVehicleType.getSelectionModel().clearSelection();

        btnSave.setOnAction(e -> saveVehicle());
        btnCancel.setOnAction(e -> ((Stage) btnCancel.getScene().getWindow()).close());
    }

    private void saveVehicle() {
        try {
            if (currentUser == null) {
                new Alert(Alert.AlertType.ERROR, "No user selected!").showAndWait();
                return;
            }

            String type = cbVehicleType.getValue();
            if (type == null) {
                new Alert(Alert.AlertType.ERROR, "Please select vehicle type!").showAndWait();
                return;
            }

            String color = txtColor.getText().trim();
            String plate = txtPlate.getText().trim();
            if (plate.isEmpty()) plate = "NoPlate";

            BigDecimal fee;
            try {
                fee = new BigDecimal(txtFee.getText().trim());
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Invalid fee amount!").showAndWait();
                return;
            }

            Vehicle vehicle = new Vehicle();
            vehicle.setVehicleType(type);
            vehicle.setColor(color);
            vehicle.setPlateNumber(plate);
            vehicle.setFeePaid(fee);
            vehicle.setUserID(currentUser.getUserID());

            String newID = vehicleDAO.addVehicleAndReturnID(vehicle, currentUser.getName());
            if (newID == null) {
                new Alert(Alert.AlertType.ERROR, "Failed to save vehicle!").showAndWait();
                return;
            }

            vehicle.setVehicleID(newID);

            // ✅ Custom dialog with Open Folder / Close
            showQrDialog(vehicle.getQrCodePath());

            this.saved = true;
            this.savedVehicle = vehicle;

            ((Stage) btnSave.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Could not register vehicle!").showAndWait();
        }
    }

    // --------------------------------------------------
    // QR DIALOG
    // --------------------------------------------------

    private void showQrDialog(String qrFilePath) {
        ButtonType openBtn = new ButtonType("Open Folder");
        ButtonType closeBtn = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Vehicle Registered");
        alert.setHeaderText("QR Code Generated");
        alert.setContentText("QR saved at:\n" + qrFilePath);
        alert.getButtonTypes().setAll(openBtn, closeBtn);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == openBtn) {
            openFolderAndSelectFile(qrFilePath);
        }
    }

    private void openFolderAndSelectFile(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) return;

            String os = System.getProperty("os.name").toLowerCase();

            // ✅ Windows: open folder and highlight file
            if (os.contains("win")) {
                new ProcessBuilder("explorer.exe", "/select,", file.getAbsolutePath()).start();
                return;
            }

            // ✅ macOS: reveal in Finder
            if (os.contains("mac")) {
                new ProcessBuilder("open", "-R", file.getAbsolutePath()).start();
                return;
            }

            // ✅ Linux / others
            File parent = file.getParentFile();
            if (parent != null && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(parent);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --------------------------------------------------

    public boolean wasSaved() {
        return saved;
    }

    public Vehicle getSavedVehicle() {
        return savedVehicle;
    }
}
