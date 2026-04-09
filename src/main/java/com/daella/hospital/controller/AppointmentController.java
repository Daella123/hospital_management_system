package com.daella.hospital.controller;

import com.daella.hospital.dao.DepartmentDAO;
import com.daella.hospital.model.Appointment;
import com.daella.hospital.model.Department;
import com.daella.hospital.model.Doctor;
import com.daella.hospital.model.Patient;
import com.daella.hospital.service.AppointmentService;
import com.daella.hospital.service.DoctorService;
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
import java.time.LocalTime;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Appointment Scheduling view (appointments.fxml).
 */
public class AppointmentController implements Initializable {

    @FXML private TableView<Appointment>                 appointmentTable;
    @FXML private TableColumn<Appointment, Integer>       colId;
    @FXML private TableColumn<Appointment, LocalDate>     colDate;
    @FXML private TableColumn<Appointment, LocalTime>     colTime;
    @FXML private TableColumn<Appointment, String>        colPatient, colDoctor, colDept, colReason, colStatus;
    @FXML private TableColumn<Appointment, Void>          colActions;
    @FXML private ComboBox<String>                        statusFilter;
    @FXML private Label                                   statusLabel;

    private final AppointmentService appointmentService = new AppointmentService();
    private final PatientService     patientService     = new PatientService();
    private final DoctorService      doctorService      = new DoctorService();
    private final DepartmentDAO      departmentDAO      = new DepartmentDAO();
    private final ObservableList<Appointment> data      = FXCollections.observableArrayList();
    private List<Appointment> allAppointments;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        statusFilter.getItems().addAll("All", "Scheduled", "Completed", "Cancelled", "No-Show");
        statusFilter.setValue("All");
        loadAppointments();
    }

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("appointmentId"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("appointmentDate"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("appointmentTime"));
        colPatient.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        colDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colDept.setCellValueFactory(new PropertyValueFactory<>("departmentName"));
        colReason.setCellValueFactory(new PropertyValueFactory<>("reason"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        setupActionColumn();
        appointmentTable.setItems(data);
    }

    private void setupActionColumn() {
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button completeBtn = new Button("✔ Complete");
            final Button cancelBtn   = new Button("✘ Cancel");
            final HBox box = new HBox(6, completeBtn, cancelBtn);
            {
                box.setAlignment(Pos.CENTER);
                completeBtn.setStyle("-fx-background-color: #38a169; -fx-text-fill: white; -fx-font-size: 10; -fx-padding: 4 8; -fx-background-radius: 4; -fx-cursor: hand;");
                cancelBtn.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-size: 10; -fx-padding: 4 8; -fx-background-radius: 4; -fx-cursor: hand;");
                completeBtn.setOnAction(e -> updateStatus(getTableView().getItems().get(getIndex()), "Completed"));
                cancelBtn.setOnAction(e -> updateStatus(getTableView().getItems().get(getIndex()), "Cancelled"));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadAppointments() {
        try {
            allAppointments = appointmentService.getAllAppointments();
            data.setAll(allAppointments);
            statusLabel.setText("Total: " + allAppointments.size() + " appointments.");
        } catch (SQLException e) {
            statusLabel.setText("Error loading appointments: " + e.getMessage());
        }
    }

    @FXML
    private void onStatusFilter() {
        String selected = statusFilter.getValue();
        if (selected == null || selected.equals("All")) {
            data.setAll(allAppointments);
        } else {
            data.setAll(appointmentService.filterByStatus(allAppointments, selected));
        }
        statusLabel.setText("Showing " + data.size() + " appointments.");
    }

    @FXML
    private void onAddAppointment() {
        Dialog<Appointment> dialog = buildAppointmentDialog();
        dialog.showAndWait().ifPresent(a -> {
            try {
                int id = appointmentService.addAppointment(a);
                if (id > 0) { showSuccess("Appointment scheduled, ID: " + id); loadAppointments(); }
            } catch (SQLException e) { showError("Failed: " + e.getMessage()); }
        });
    }

    private void updateStatus(Appointment appt, String status) {
        try {
            if (appointmentService.updateStatus(appt.getAppointmentId(), status)) {
                showSuccess("Appointment marked as " + status + ".");
                loadAppointments();
            }
        } catch (SQLException e) { showError("Status update failed: " + e.getMessage()); }
    }

    private Dialog<Appointment> buildAppointmentDialog() {
        Dialog<Appointment> dialog = new Dialog<>();
        dialog.setTitle("Schedule Appointment");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> patientBox = new ComboBox<>();
        ComboBox<String> doctorBox  = new ComboBox<>();
        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextField timeField = new TextField("09:00");
        TextField reasonField = new TextField();

        try {
            patientService.getAllPatientsSortedByName().forEach(p -> patientBox.getItems().add(p.getPatientId() + " - " + p.getFullName()));
            doctorService.getAllDoctors().forEach(d -> doctorBox.getItems().add(d.getDoctorId() + " - Dr. " + d.getFullName()));
        } catch (SQLException e) { showError("Failed to load patients/doctors."); }

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(8);
        grid.addRow(0, new Label("Patient:"), patientBox);
        grid.addRow(1, new Label("Doctor:"),  doctorBox);
        grid.addRow(2, new Label("Date:"),    datePicker);
        grid.addRow(3, new Label("Time (HH:MM):"), timeField);
        grid.addRow(4, new Label("Reason:"),  reasonField);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Appointment a = new Appointment();
                if (patientBox.getValue() != null)
                    a.setPatientId(Integer.parseInt(patientBox.getValue().split(" - ")[0]));
                if (doctorBox.getValue() != null)
                    a.setDoctorId(Integer.parseInt(doctorBox.getValue().split(" - ")[0]));
                a.setAppointmentDate(datePicker.getValue());
                a.setAppointmentTime(LocalTime.parse(timeField.getText()));
                a.setStatus("Scheduled");
                a.setReason(reasonField.getText().trim());
                return a;
            }
            return null;
        });
        return dialog;
    }

    private void showSuccess(String msg) { statusLabel.setStyle("-fx-text-fill: #81c784;"); statusLabel.setText("✔ " + msg); }
    private void showError(String msg)   { statusLabel.setStyle("-fx-text-fill: #e53e3e;"); statusLabel.setText("✘ " + msg); }
}
