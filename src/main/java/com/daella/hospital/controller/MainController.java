package com.daella.hospital.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the main navigation shell (main.fxml).
 * Handles sidebar navigation by dynamically loading sub-views into the content area.
 */
public class MainController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Button btnDashboard;
    @FXML private Button btnPatients;
    @FXML private Button btnDoctors;
    @FXML private Button btnAppointments;
    @FXML private Button btnPrescriptions;
    @FXML private Button btnInventory;
    @FXML private Button btnReports;
    @FXML private Button btnAdmin;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showDashboard();   // default view on startup
    }

    @FXML public void showDashboard()      { loadView("/fxml/reports.fxml");      highlight(btnDashboard); }
    @FXML public void showPatients()       { loadView("/fxml/patients.fxml");     highlight(btnPatients); }
    @FXML public void showDoctors()        { loadView("/fxml/doctors.fxml");      highlight(btnDoctors); }
    @FXML public void showAppointments()   { loadView("/fxml/appointments.fxml"); highlight(btnAppointments); }
    @FXML public void showPrescriptions()  { loadView("/fxml/patients.fxml");     highlight(btnPrescriptions); }
    @FXML public void showInventory()      { loadView("/fxml/inventory.fxml");    highlight(btnInventory); }
    @FXML public void showReports()        { loadView("/fxml/reports.fxml");      highlight(btnReports); }
    @FXML public void showAdmin()          { loadView("/fxml/reports.fxml");      highlight(btnAdmin); }

    private void loadView(String fxmlPath) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            System.err.println("[MainController] Failed to load view: " + fxmlPath);
            e.printStackTrace();
        }
    }

    private void highlight(Button active) {
        Button[] all = {btnDashboard, btnPatients, btnDoctors, btnAppointments,
                        btnPrescriptions, btnInventory, btnReports, btnAdmin};
        for (Button b : all) {
            b.setStyle("-fx-background-color: transparent; -fx-text-fill: #a0aec0; -fx-font-size: 13; " +
                       "-fx-padding: 14 20; -fx-alignment: CENTER_LEFT; -fx-cursor: hand;");
        }
        active.setStyle("-fx-background-color: #1e2235; -fx-text-fill: #4fc3f7; -fx-font-size: 13; " +
                        "-fx-padding: 14 20; -fx-alignment: CENTER_LEFT; -fx-cursor: hand; " +
                        "-fx-border-color: #4fc3f7 transparent transparent transparent; -fx-border-width: 0 0 0 3;");
    }
}
