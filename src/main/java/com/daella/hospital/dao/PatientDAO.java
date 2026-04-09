package com.daella.hospital.dao;

import com.daella.hospital.db.DatabaseConnection;
import com.daella.hospital.model.Patient;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Patient CRUD operations.
 * Uses PreparedStatement throughout to prevent SQL injection.
 */
public class PatientDAO {

    // ------------------------------------------------------------------ READ
    /** Retrieves all patients ordered by last name. */
    public List<Patient> getAllPatients() throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY last_name, first_name";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Retrieves a single patient by primary key. */
    public Patient getPatientById(int patientId) throws SQLException {
        String sql = "SELECT * FROM patients WHERE patient_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    /** Case-insensitive search by first or last name. Indexed column → fast lookup. */
    public List<Patient> searchByName(String keyword) throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients WHERE LOWER(first_name) LIKE ? OR LOWER(last_name) LIKE ?";
        String pattern = "%" + keyword.toLowerCase() + "%";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ----------------------------------------------------------------- CREATE
    /** Inserts a new patient and returns the generated ID. */
    public int addPatient(Patient p) throws SQLException {
        String sql = """
            INSERT INTO patients
              (first_name, last_name, date_of_birth, gender, email, phone_number,
               address, blood_type, emergency_contact_name, emergency_contact_phone)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getFirstName());
            ps.setString(2, p.getLastName());
            ps.setDate(3,   Date.valueOf(p.getDateOfBirth()));
            ps.setString(4, p.getGender());
            ps.setString(5, p.getEmail());
            ps.setString(6, p.getPhoneNumber());
            ps.setString(7, p.getAddress());
            ps.setString(8, p.getBloodType());
            ps.setString(9, p.getEmergencyContactName());
            ps.setString(10, p.getEmergencyContactPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    // ----------------------------------------------------------------- UPDATE
    /** Updates an existing patient record. */
    public boolean updatePatient(Patient p) throws SQLException {
        String sql = """
            UPDATE patients SET
              first_name = ?, last_name = ?, date_of_birth = ?, gender = ?,
              email = ?, phone_number = ?, address = ?, blood_type = ?,
              emergency_contact_name = ?, emergency_contact_phone = ?
            WHERE patient_id = ?
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1,  p.getFirstName());
            ps.setString(2,  p.getLastName());
            ps.setDate(3,    Date.valueOf(p.getDateOfBirth()));
            ps.setString(4,  p.getGender());
            ps.setString(5,  p.getEmail());
            ps.setString(6,  p.getPhoneNumber());
            ps.setString(7,  p.getAddress());
            ps.setString(8,  p.getBloodType());
            ps.setString(9,  p.getEmergencyContactName());
            ps.setString(10, p.getEmergencyContactPhone());
            ps.setInt(11,    p.getPatientId());
            return ps.executeUpdate() > 0;
        }
    }

    // ----------------------------------------------------------------- DELETE
    /** Deletes a patient (cascades to appointments/prescriptions via FK). */
    public boolean deletePatient(int patientId) throws SQLException {
        String sql = "DELETE FROM patients WHERE patient_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, patientId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Returns total count of patients — used for admin dashboard. */
    public int getTotalPatientCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM patients";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ---------------------------------------------------------------- MAPPING
    private Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setPatientId(rs.getInt("patient_id"));
        p.setFirstName(rs.getString("first_name"));
        p.setLastName(rs.getString("last_name"));
        p.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        p.setGender(rs.getString("gender"));
        p.setEmail(rs.getString("email"));
        p.setPhoneNumber(rs.getString("phone_number"));
        p.setAddress(rs.getString("address"));
        p.setBloodType(rs.getString("blood_type"));
        p.setEmergencyContactName(rs.getString("emergency_contact_name"));
        p.setEmergencyContactPhone(rs.getString("emergency_contact_phone"));
        Timestamp ts = rs.getTimestamp("registered_at");
        if (ts != null) p.setRegisteredAt(ts.toLocalDateTime());
        return p;
    }
}
