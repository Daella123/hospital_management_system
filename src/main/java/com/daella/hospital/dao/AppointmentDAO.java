package com.daella.hospital.dao;

import com.daella.hospital.db.DatabaseConnection;
import com.daella.hospital.model.Appointment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Appointment CRUD operations.
 */
public class AppointmentDAO {

    private static final String SELECT_WITH_JOINS = """
        SELECT a.*,
               CONCAT(p.first_name, ' ', p.last_name)  AS patient_name,
               CONCAT(d.first_name, ' ', d.last_name)  AS doctor_name,
               dep.name                                 AS department_name
        FROM appointments a
        JOIN patients    p   ON a.patient_id    = p.patient_id
        JOIN doctors     d   ON a.doctor_id     = d.doctor_id
        LEFT JOIN departments dep ON a.department_id = dep.department_id
        """;

    public List<Appointment> getAllAppointments() throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = SELECT_WITH_JOINS + " ORDER BY a.appointment_date DESC, a.appointment_time DESC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Appointment> getAppointmentsByPatient(int patientId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = SELECT_WITH_JOINS + " WHERE a.patient_id = ? ORDER BY a.appointment_date DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Appointment> getAppointmentsByDoctor(int doctorId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = SELECT_WITH_JOINS + " WHERE a.doctor_id = ? ORDER BY a.appointment_date DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Appointment> getUpcomingAppointments() throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = SELECT_WITH_JOINS + """
             WHERE a.status = 'Scheduled'
               AND a.appointment_date >= CURDATE()
             ORDER BY a.appointment_date, a.appointment_time
            """;
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public int addAppointment(Appointment a) throws SQLException {
        String sql = """
            INSERT INTO appointments
              (patient_id, doctor_id, department_id, appointment_date, appointment_time, status, reason, notes)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setInt(3, a.getDepartmentId());
            ps.setDate(4, Date.valueOf(a.getAppointmentDate()));
            ps.setTime(5, Time.valueOf(a.getAppointmentTime()));
            ps.setString(6, a.getStatus());
            ps.setString(7, a.getReason());
            ps.setString(8, a.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean updateAppointment(Appointment a) throws SQLException {
        String sql = """
            UPDATE appointments SET
              patient_id = ?, doctor_id = ?, department_id = ?,
              appointment_date = ?, appointment_time = ?,
              status = ?, reason = ?, notes = ?
            WHERE appointment_id = ?
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setInt(3, a.getDepartmentId());
            ps.setDate(4, Date.valueOf(a.getAppointmentDate()));
            ps.setTime(5, Time.valueOf(a.getAppointmentTime()));
            ps.setString(6, a.getStatus());
            ps.setString(7, a.getReason());
            ps.setString(8, a.getNotes());
            ps.setInt(9, a.getAppointmentId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int appointmentId, String status) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, appointmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteAppointment(int appointmentId) throws SQLException {
        String sql = "DELETE FROM appointments WHERE appointment_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public int getTotalAppointmentCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setAppointmentId(rs.getInt("appointment_id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        a.setDepartmentId(rs.getInt("department_id"));
        a.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
        a.setAppointmentTime(rs.getTime("appointment_time").toLocalTime());
        a.setStatus(rs.getString("status"));
        a.setReason(rs.getString("reason"));
        a.setNotes(rs.getString("notes"));
        a.setPatientName(rs.getString("patient_name"));
        a.setDoctorName(rs.getString("doctor_name"));
        a.setDepartmentName(rs.getString("department_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) a.setCreatedAt(ts.toLocalDateTime());
        return a;
    }
}
