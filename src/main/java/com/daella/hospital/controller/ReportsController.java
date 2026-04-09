package com.daella.hospital.controller;

import com.daella.hospital.dao.MedicalInventoryDAO;
import com.daella.hospital.service.AppointmentService;
import com.daella.hospital.service.DoctorService;
import com.daella.hospital.service.PatientService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;

import com.daella.hospital.db.DatabaseConnection;

/**
 * Controller for the Reports & Analytics view (reports.fxml).
 * Displays KPI counters and doctor workload aggregation.
 */
public class ReportsController implements Initializable {

    @FXML private Label   lblPatients, lblDoctors, lblAppts, lblInventory;
    @FXML private TableView<String[]>           workloadTable;
    @FXML private TableColumn<String[], String> colDoctor, colSpec, colDept;
    @FXML private TableColumn<String[], String> colTotal, colCompleted, colCancelled, colRating;

    private final PatientService     patientService  = new PatientService();
    private final DoctorService      doctorService   = new DoctorService();
    private final AppointmentService apptService     = new AppointmentService();
    private final MedicalInventoryDAO inventoryDAO   = new MedicalInventoryDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupWorkloadTable();
        loadKPIs();
        loadWorkload();
    }

    private void setupWorkloadTable() {
        colDoctor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[0]));
        colSpec.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue()[1]));
        colDept.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue()[2]));
        colTotal.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue()[3]));
        colCompleted.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[4]));
        colCancelled.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[5]));
        colRating.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[6]));
    }

    private void loadKPIs() {
        try { lblPatients.setText(String.valueOf(patientService.getTotalCount())); } catch (SQLException e) { lblPatients.setText("N/A"); }
        try { lblDoctors.setText(String.valueOf(doctorService.getTotalCount())); }   catch (SQLException e) { lblDoctors.setText("N/A"); }
        try { lblAppts.setText(String.valueOf(apptService.getTotalCount())); }       catch (SQLException e) { lblAppts.setText("N/A"); }
        try {
            long lowStock = inventoryDAO.getLowStockItems().size();
            lblInventory.setText(String.valueOf(lowStock));
        } catch (SQLException e) { lblInventory.setText("N/A"); }
    }

    private void loadWorkload() {
        String sql = """
            SELECT
                CONCAT(d.first_name, ' ', d.last_name),
                d.specialization,
                dep.name,
                COUNT(a.appointment_id),
                SUM(CASE WHEN a.status = 'Completed' THEN 1 ELSE 0 END),
                SUM(CASE WHEN a.status = 'Cancelled' THEN 1 ELSE 0 END),
                ROUND(AVG(pf.rating), 1)
            FROM doctors d
            LEFT JOIN appointments    a   ON d.doctor_id     = a.doctor_id
            LEFT JOIN departments     dep ON d.department_id = dep.department_id
            LEFT JOIN patient_feedback pf ON a.appointment_id = pf.appointment_id
            GROUP BY d.doctor_id, d.first_name, d.last_name, d.specialization, dep.name
            ORDER BY COUNT(a.appointment_id) DESC
            """;
        ObservableList<String[]> rows = FXCollections.observableArrayList();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6),
                    rs.getString(7) != null ? rs.getString(7) + " ★" : "—"
                });
            }
        } catch (SQLException e) {
            System.err.println("[Reports] Workload query failed: " + e.getMessage());
        }
        workloadTable.setItems(rows);
    }
}
