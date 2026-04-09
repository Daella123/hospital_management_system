package com.daella.hospital.controller;

import com.daella.hospital.model.Patient;
import com.daella.hospital.service.PatientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the Patient Management view (patients.fxml).
 * Demonstrates: search (DSA), sorting, CRUD with validation and user feedback.
 */
public class PatientController implements Initializable {

    @FXML private TableView<Patient>           patientTable;
    @FXML private TableColumn<Patient, Integer> colId;
    @FXML private TableColumn<Patient, String>  colFirstName;
    @FXML private TableColumn<Patient, String>  colLastName;
    @FXML private TableColumn<Patient, LocalDate> colDob;
    @FXML private TableColumn<Patient, String>  colGender;
    @FXML private TableColumn<Patient, String>  colBlood;
    @FXML private TableColumn<Patient, String>  colPhone;
    @FXML private TableColumn<Patient, String>  colEmail;
    @FXML private TableColumn<Patient, Void>    colActions;
    @FXML private TextField                     searchField;
    @FXML private Label                         statusLabel;

    private final PatientService patientService = new PatientService();
    private final ObservableList<Patient> data  = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        loadPatients();
    }

    // -------------------------------------------------------------- TABLE SETUP
    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colDob.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colBlood.setCellValueFactory(new PropertyValueFactory<>("bloodType"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        setupActionColumn();
        patientTable.setItems(data);
    }

    private void setupActionColumn() {
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button editBtn   = new Button("✏ Edit");
            final Button deleteBtn = new Button("🗑 Delete");
            final HBox   box       = new HBox(6, editBtn, deleteBtn);

            {
                box.setAlignment(Pos.CENTER);
                editBtn.setStyle("-fx-background-color: #3a7bd5; -fx-text-fill: white; -fx-font-size: 11; -fx-padding: 4 10; -fx-background-radius: 4; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-size: 11; -fx-padding: 4 10; -fx-background-radius: 4; -fx-cursor: hand;");
                editBtn.setOnAction(e -> onEditPatient(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> onDeletePatient(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    // --------------------------------------------------------------- DATA LOAD
    private void loadPatients() {
        try {
            List<Patient> patients = patientService.getAllPatientsSortedByName();
            data.setAll(patients);
            statusLabel.setText("Showing " + patients.size() + " patients.");
        } catch (SQLException e) {
            showError("Failed to load patients: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------- SEARCH (DSA)
    /** Case-insensitive in-memory/cache search — triggered on each keystroke. */
    @FXML
    private void onSearch() {
        String keyword = searchField.getText().trim();
        try {
            List<Patient> results = patientService.searchByName(keyword);
            data.setAll(results);
            statusLabel.setText("Found " + results.size() + " patient(s) matching '" + keyword + "'.");
        } catch (SQLException e) {
            showError("Search error: " + e.getMessage());
        }
    }

    // --------------------------------------------------------------- ADD PATIENT
    @FXML
    private void onAddPatient() {
        Dialog<Patient> dialog = buildPatientDialog(null);
        Optional<Patient> result = dialog.showAndWait();
        result.ifPresent(p -> {
            try {
                int id = patientService.addPatient(p);
                if (id > 0) {
                    showSuccess("Patient registered with ID: " + id);
                    loadPatients();
                }
            } catch (SQLException e) {
                showError("Could not add patient: " + e.getMessage());
            }
        });
    }

    // -------------------------------------------------------------- EDIT PATIENT
    private void onEditPatient(Patient patient) {
        Dialog<Patient> dialog = buildPatientDialog(patient);
        Optional<Patient> result = dialog.showAndWait();
        result.ifPresent(updated -> {
            updated.setPatientId(patient.getPatientId());
            try {
                if (patientService.updatePatient(updated)) {
                    showSuccess("Patient updated successfully.");
                    loadPatients();
                }
            } catch (SQLException e) {
                showError("Could not update patient: " + e.getMessage());
            }
        });
    }

    // ------------------------------------------------------------ DELETE PATIENT
    private void onDeletePatient(Patient patient) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete " + patient.getFullName() + "?\nThis will also remove all associated records.",
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirm Deletion");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    if (patientService.deletePatient(patient.getPatientId())) {
                        showSuccess("Patient deleted.");
                        loadPatients();
                    }
                } catch (SQLException e) {
                    showError("Could not delete patient: " + e.getMessage());
                }
            }
        });
    }

    // ------------------------------------------------------------- DIALOG BUILDER
    private Dialog<Patient> buildPatientDialog(Patient existing) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add New Patient" : "Edit Patient");
        dialog.setHeaderText(existing == null ? "Enter Patient Details" : "Update Patient Details");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField fnField    = new TextField(existing != null ? existing.getFirstName()   : "");
        TextField lnField    = new TextField(existing != null ? existing.getLastName()    : "");
        DatePicker dobPicker = new DatePicker(existing != null ? existing.getDateOfBirth() : LocalDate.now());
        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female", "Other");
        if (existing != null) genderBox.setValue(existing.getGender());
        TextField emailField   = new TextField(existing != null ? existing.getEmail()       : "");
        TextField phoneField   = new TextField(existing != null ? existing.getPhoneNumber() : "");
        TextField addressField = new TextField(existing != null ? existing.getAddress()     : "");
        ComboBox<String> bloodBox = new ComboBox<>();
        bloodBox.getItems().addAll("A+","A-","B+","B-","AB+","AB-","O+","O-");
        if (existing != null) bloodBox.setValue(existing.getBloodType());
        TextField ecNameField  = new TextField(existing != null ? existing.getEmergencyContactName()  : "");
        TextField ecPhoneField = new TextField(existing != null ? existing.getEmergencyContactPhone() : "");

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(8);
        String[][] rows = {{"First Name:","Last Name:"},{"Date of Birth:","Gender:"},
                           {"Email:","Phone:"},{"Address:","Blood Type:"},
                           {"Emergency Contact:","Emergency Phone:"}};
        javafx.scene.Node[][] nodes = {{fnField, lnField},{dobPicker, genderBox},
                                       {emailField, phoneField},{addressField, bloodBox},
                                       {ecNameField, ecPhoneField}};
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < 2; c++) {
                grid.add(new Label(rows[r][c]), c * 2, r);
                grid.add(nodes[r][c], c * 2 + 1, r);
            }
        }
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                // Validation
                if (fnField.getText().isBlank() || lnField.getText().isBlank()) {
                    showError("First and last name are required.");
                    return null;
                }
                Patient p = new Patient();
                p.setFirstName(fnField.getText().trim());
                p.setLastName(lnField.getText().trim());
                p.setDateOfBirth(dobPicker.getValue());
                p.setGender(genderBox.getValue());
                p.setEmail(emailField.getText().trim());
                p.setPhoneNumber(phoneField.getText().trim());
                p.setAddress(addressField.getText().trim());
                p.setBloodType(bloodBox.getValue());
                p.setEmergencyContactName(ecNameField.getText().trim());
                p.setEmergencyContactPhone(ecPhoneField.getText().trim());
                return p;
            }
            return null;
        });
        return dialog;
    }

    private void showSuccess(String msg) { statusLabel.setStyle("-fx-text-fill: #81c784;"); statusLabel.setText("✔ " + msg); }
    private void showError(String msg)   { statusLabel.setStyle("-fx-text-fill: #e53e3e;"); statusLabel.setText("✘ " + msg); }
}
