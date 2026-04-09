package com.daella.hospital.controller;

import com.daella.hospital.model.Department;
import com.daella.hospital.model.Doctor;
import com.daella.hospital.service.DoctorService;
import com.daella.hospital.dao.DepartmentDAO;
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
 * Controller for the Doctor Management view (doctors.fxml).
 */
public class DoctorController implements Initializable {

    @FXML private TableView<Doctor>              doctorTable;
    @FXML private TableColumn<Doctor, Integer>   colId;
    @FXML private TableColumn<Doctor, String>    colName;
    @FXML private TableColumn<Doctor, String>    colSpec;
    @FXML private TableColumn<Doctor, String>    colDept;
    @FXML private TableColumn<Doctor, String>    colPhone;
    @FXML private TableColumn<Doctor, String>    colEmail;
    @FXML private TableColumn<Doctor, Boolean>   colActive;
    @FXML private TableColumn<Doctor, Void>      colActions;
    @FXML private ComboBox<String>               deptFilter;
    @FXML private Label                          statusLabel;

    private final DoctorService     doctorService  = new DoctorService();
    private final DepartmentDAO     departmentDAO  = new DepartmentDAO();
    private final ObservableList<Doctor> data      = FXCollections.observableArrayList();
    private List<Department> departments;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        loadDepartments();
        loadDoctors();
    }

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("doctorId"));
        colName.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty("Dr. " + c.getValue().getFullName()));
        colSpec.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        colDept.setCellValueFactory(new PropertyValueFactory<>("departmentName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colActive.setCellValueFactory(new PropertyValueFactory<>("active"));
        setupActionColumn();
        doctorTable.setItems(data);
    }

    private void setupActionColumn() {
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button editBtn   = new Button("✏ Edit");
            final Button deleteBtn = new Button("🗑 Delete");
            final HBox box = new HBox(6, editBtn, deleteBtn);
            {
                box.setAlignment(Pos.CENTER);
                editBtn.setStyle("-fx-background-color: #3a7bd5; -fx-text-fill: white; -fx-font-size: 11; -fx-padding: 4 10; -fx-background-radius: 4; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-size: 11; -fx-padding: 4 10; -fx-background-radius: 4; -fx-cursor: hand;");
                editBtn.setOnAction(e -> onEditDoctor(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> onDeleteDoctor(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadDepartments() {
        try {
            departments = departmentDAO.getAllDepartments();
            deptFilter.getItems().add("All Departments");
            departments.forEach(d -> deptFilter.getItems().add(d.getName()));
            deptFilter.setValue("All Departments");
        } catch (SQLException e) {
            showError("Failed to load departments: " + e.getMessage());
        }
    }

    private void loadDoctors() {
        try {
            List<Doctor> doctors = doctorService.getAllDoctors();
            data.setAll(doctors);
            statusLabel.setText("Showing " + doctors.size() + " doctors.");
        } catch (SQLException e) {
            showError("Failed to load doctors: " + e.getMessage());
        }
    }

    @FXML
    private void onDeptFilter() {
        String selected = deptFilter.getValue();
        if (selected == null || selected.equals("All Departments")) {
            loadDoctors();
            return;
        }
        try {
            Department dept = departments.stream()
                .filter(d -> d.getName().equals(selected)).findFirst().orElse(null);
            if (dept != null) {
                List<Doctor> filtered = doctorService.getDoctorsByDepartment(dept.getDepartmentId());
                data.setAll(filtered);
                statusLabel.setText("Showing " + filtered.size() + " doctors in " + selected + ".");
            }
        } catch (SQLException e) {
            showError("Filter error: " + e.getMessage());
        }
    }

    @FXML
    private void onAddDoctor() {
        Dialog<Doctor> dialog = buildDoctorDialog(null);
        dialog.showAndWait().ifPresent(d -> {
            try {
                int id = doctorService.addDoctor(d);
                if (id > 0) { showSuccess("Doctor added with ID: " + id); loadDoctors(); }
            } catch (SQLException e) { showError("Add failed: " + e.getMessage()); }
        });
    }

    private void onEditDoctor(Doctor doctor) {
        Dialog<Doctor> dialog = buildDoctorDialog(doctor);
        dialog.showAndWait().ifPresent(updated -> {
            updated.setDoctorId(doctor.getDoctorId());
            try {
                if (doctorService.updateDoctor(updated)) { showSuccess("Doctor updated."); loadDoctors(); }
            } catch (SQLException e) { showError("Update failed: " + e.getMessage()); }
        });
    }

    private void onDeleteDoctor(Doctor doctor) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete Dr. " + doctor.getFullName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    if (doctorService.deleteDoctor(doctor.getDoctorId())) { showSuccess("Doctor deleted."); loadDoctors(); }
                } catch (SQLException e) { showError("Delete failed: " + e.getMessage()); }
            }
        });
    }

    private Dialog<Doctor> buildDoctorDialog(Doctor existing) {
        Dialog<Doctor> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Doctor" : "Edit Doctor");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField fnField   = new TextField(existing != null ? existing.getFirstName()   : "");
        TextField lnField   = new TextField(existing != null ? existing.getLastName()    : "");
        TextField specField = new TextField(existing != null ? existing.getSpecialization() : "");
        TextField emailField = new TextField(existing != null ? existing.getEmail()      : "");
        TextField phoneField = new TextField(existing != null ? existing.getPhoneNumber() : "");
        ComboBox<String> deptBox = new ComboBox<>();
        departments.forEach(d -> deptBox.getItems().add(d.getName()));
        if (existing != null) deptBox.setValue(existing.getDepartmentName());
        DatePicker hirePicker = new DatePicker(existing != null ? existing.getHireDate() : LocalDate.now());
        CheckBox activeBox = new CheckBox("Active");
        activeBox.setSelected(existing == null || existing.isActive());

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(8);
        grid.addRow(0, new Label("First Name:"), fnField,   new Label("Last Name:"), lnField);
        grid.addRow(1, new Label("Specialization:"), specField, new Label("Email:"), emailField);
        grid.addRow(2, new Label("Phone:"), phoneField, new Label("Department:"), deptBox);
        grid.addRow(3, new Label("Hire Date:"), hirePicker, new Label(""), activeBox);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                if (fnField.getText().isBlank() || lnField.getText().isBlank()) {
                    showError("First and last name are required."); return null;
                }
                Doctor d = new Doctor();
                d.setFirstName(fnField.getText().trim());
                d.setLastName(lnField.getText().trim());
                d.setSpecialization(specField.getText().trim());
                d.setEmail(emailField.getText().trim());
                d.setPhoneNumber(phoneField.getText().trim());
                d.setHireDate(hirePicker.getValue());
                d.setActive(activeBox.isSelected());
                Department dept = departments.stream()
                    .filter(dep -> dep.getName().equals(deptBox.getValue())).findFirst().orElse(null);
                if (dept != null) d.setDepartmentId(dept.getDepartmentId());
                return d;
            }
            return null;
        });
        return dialog;
    }

    private void showSuccess(String msg) { statusLabel.setStyle("-fx-text-fill: #81c784;"); statusLabel.setText("✔ " + msg); }
    private void showError(String msg)   { statusLabel.setStyle("-fx-text-fill: #e53e3e;"); statusLabel.setText("✘ " + msg); }
}
