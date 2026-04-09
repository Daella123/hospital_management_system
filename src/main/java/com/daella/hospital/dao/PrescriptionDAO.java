package com.daella.hospital.dao;

import com.daella.hospital.db.DatabaseConnection;
import com.daella.hospital.model.Prescription;
import com.daella.hospital.model.PrescriptionItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Prescription and PrescriptionItem operations.
 */
public class PrescriptionDAO {

    // --------------------------------------------------------- PRESCRIPTIONS
    public List<Prescription> getAllPrescriptions() throws SQLException {
        List<Prescription> list = new ArrayList<>();
        String sql = """
            SELECT pr.*,
                   CONCAT(p.first_name, ' ', p.last_name) AS patient_name,
                   CONCAT(d.first_name, ' ', d.last_name) AS doctor_name
            FROM prescriptions pr
            JOIN patients p ON pr.patient_id = p.patient_id
            JOIN doctors  d ON pr.doctor_id  = d.doctor_id
            ORDER BY pr.issued_date DESC
            """;
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapPrescription(rs));
        }
        return list;
    }

    public List<Prescription> getPrescriptionsByPatient(int patientId) throws SQLException {
        List<Prescription> list = new ArrayList<>();
        String sql = """
            SELECT pr.*,
                   CONCAT(p.first_name, ' ', p.last_name) AS patient_name,
                   CONCAT(d.first_name, ' ', d.last_name) AS doctor_name
            FROM prescriptions pr
            JOIN patients p ON pr.patient_id = p.patient_id
            JOIN doctors  d ON pr.doctor_id  = d.doctor_id
            WHERE pr.patient_id = ?
            ORDER BY pr.issued_date DESC
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapPrescription(rs));
            }
        }
        return list;
    }

    public int addPrescription(Prescription pr) throws SQLException {
        String sql = """
            INSERT INTO prescriptions (patient_id, doctor_id, appointment_id, issued_date, notes)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pr.getPatientId());
            ps.setInt(2, pr.getDoctorId());
            if (pr.getAppointmentId() > 0) ps.setInt(3, pr.getAppointmentId());
            else ps.setNull(3, Types.INTEGER);
            ps.setDate(4, Date.valueOf(pr.getIssuedDate()));
            ps.setString(5, pr.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean deletePrescription(int prescriptionId) throws SQLException {
        String sql = "DELETE FROM prescriptions WHERE prescription_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, prescriptionId);
            return ps.executeUpdate() > 0;
        }
    }

    // ---------------------------------------------------- PRESCRIPTION ITEMS
    public List<PrescriptionItem> getItemsByPrescription(int prescriptionId) throws SQLException {
        List<PrescriptionItem> list = new ArrayList<>();
        String sql = "SELECT * FROM prescription_items WHERE prescription_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, prescriptionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapItem(rs));
            }
        }
        return list;
    }

    public int addItem(PrescriptionItem item) throws SQLException {
        String sql = """
            INSERT INTO prescription_items
              (prescription_id, medication_name, dosage, frequency, duration_days, quantity)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getPrescriptionId());
            ps.setString(2, item.getMedicationName());
            ps.setString(3, item.getDosage());
            ps.setString(4, item.getFrequency());
            ps.setInt(5, item.getDurationDays());
            ps.setInt(6, item.getQuantity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean deleteItem(int itemId) throws SQLException {
        String sql = "DELETE FROM prescription_items WHERE item_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    // ---------------------------------------------------------------- MAPPING
    private Prescription mapPrescription(ResultSet rs) throws SQLException {
        Prescription pr = new Prescription();
        pr.setPrescriptionId(rs.getInt("prescription_id"));
        pr.setPatientId(rs.getInt("patient_id"));
        pr.setDoctorId(rs.getInt("doctor_id"));
        pr.setAppointmentId(rs.getInt("appointment_id"));
        pr.setIssuedDate(rs.getDate("issued_date").toLocalDate());
        pr.setNotes(rs.getString("notes"));
        pr.setPatientName(rs.getString("patient_name"));
        pr.setDoctorName(rs.getString("doctor_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) pr.setCreatedAt(ts.toLocalDateTime());
        return pr;
    }

    private PrescriptionItem mapItem(ResultSet rs) throws SQLException {
        return new PrescriptionItem(
            rs.getInt("item_id"),
            rs.getInt("prescription_id"),
            rs.getString("medication_name"),
            rs.getString("dosage"),
            rs.getString("frequency"),
            rs.getInt("duration_days"),
            rs.getInt("quantity")
        );
    }
}
