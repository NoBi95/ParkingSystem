/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package iparking.controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;

public class WelcomepageController {

    @FXML
    private AnchorPane rightPane; // the white panel

    @FXML
    private Button loginButton; // the yellow LOGIN button

    @FXML
    private void btnLoggin() {
        // hide the button
        loginButton.setVisible(false);

        try {
            // Load login FXML
            AnchorPane loginPane = FXMLLoader.load(getClass().getResource("/iparking/views/login.fxml"));

            // Replace rightPane content with loginPane
            rightPane.getChildren().setAll(loginPane);

            // Make loginPane fill rightPane
            AnchorPane.setTopAnchor(loginPane, 0.0);
            AnchorPane.setBottomAnchor(loginPane, 0.0);
            AnchorPane.setLeftAnchor(loginPane, 0.0);
            AnchorPane.setRightAnchor(loginPane, 0.0);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

