package iparking.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import iparking.dao.PenaltyDAO;
import iparking.model.Penalty;

public class PenaltyFormController {

    @FXML private TextField txtPenaltyType;
    @FXML private TextField txtAmount;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    private Penalty penalty;
    private PenaltyController penaltyController;
    private final PenaltyDAO dao = new PenaltyDAO();

    public void setPenaltyController(PenaltyController controller) {
        this.penaltyController = controller;
    }

    public void setPenalty(Penalty penalty) {
        this.penalty = penalty;
        if (penalty != null) {
            txtPenaltyType.setText(penalty.getPenaltyType());
            txtAmount.setText(String.valueOf(penalty.getAmount()));
        }
    }

    @FXML
    private void handleSave() {
        String type = txtPenaltyType.getText();
        double amount = Double.parseDouble(txtAmount.getText());

        if (penalty == null) {
            // INSERT
            int newId = dao.addPenalty(type, amount);
            penalty = new Penalty(newId, type, amount);
        } else {
            // UPDATE
            penalty.setPenaltyType(type);
            penalty.setAmount(amount);
            dao.updatePenalty(penalty);
        }

        if (penaltyController != null) {
            penaltyController.loadData();
        }

        ((Stage) btnSave.getScene().getWindow()).close();
    }

    @FXML
    private void handleCancel() {
        ((Stage) btnCancel.getScene().getWindow()).close();
    }
}
