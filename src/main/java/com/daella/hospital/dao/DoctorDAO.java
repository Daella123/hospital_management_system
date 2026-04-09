package com.daella.hospital.dao;

import com.daella.hospital.db.DatabaseConnection;
import com.daella.hospital.model.Doctor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Doctor CRUD operations.
 */
public class DoctorDAO {

    public List<Doctor> getAllDoctors() throws SQLException {
        List<Doctor> list = new ArrayList<>();
        String sql = """
            SELECT d.*, dep.name AS department_name
            FROM doctors d
            LEFT JOIN departments dep ON d.department_id = dep.department_id
            ORDER BY d.last_name
            """;
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Doctor getDoctorById(int doctorId) throws SQLException {
        String sql = """
            SELECT d.*, dep.name AS department_name
            FROM doctors d
            LEFT JOIN departments dep ON d.department_id = dep.department_id
            WHERE d.doctor_id = ?
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Doctor> getDoctorsByDepartment(int departmentId) throws SQLException {
        List<Doctor> list = new ArrayList<>();
        String sql = """
            SELECT d.*, dep.name AS department_name
            FROM doctors d
            LEFT JOIN departments dep ON d.department_id = dep.department_id
            WHERE d.department_id = ?
            ORDER BY d.last_name
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int addDoctor(Doctor d) throws SQLException {
        String sql = """
            INSERT INTO doctors
              (first_name, last_name, specialization, email, phone_number, department_id, hire_date, active)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getFirstName());
            ps.setString(2, d.getLastName());
            ps.setString(3, d.getSpecialization());
            ps.setString(4, d.getEmail());
            ps.setString(5, d.getPhoneNumber());
            ps.setInt(6,    d.getDepartmentId());
            ps.setDate(7,   d.getHireDate() != null ? Date.valueOf(d.getHireDate()) : null);
            ps.setBoolean(8, d.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean updateDoctor(Doctor d) throws SQLException {
        String sql = """
            UPDATE doctors SET
              first_name = ?, last_name = ?, specialization = ?,
              email = ?, phone_number = ?, department_id = ?, hire_date = ?, active = ?
            WHERE doctor_id = ?
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, d.getFirstName());
            ps.setString(2, d.getLastName());
            ps.setString(3, d.getSpecialization());
            ps.setString(4, d.getEmail());
            ps.setString(5, d.getPhoneNumber());
            ps.setInt(6,    d.getDepartmentId());
            ps.setDate(7,   d.getHireDate() != null ? Date.valueOf(d.getHireDate()) : null);
            ps.setBoolean(8, d.isActive());
            ps.setInt(9,    d.getDoctorId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteDoctor(int doctorId) throws SQLException {
        String sql = "DELETE FROM doctors WHERE doctor_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            return ps.executeUpdate() > 0;
        }
    }

    public int getTotalDoctorCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM doctors WHERE active = TRUE";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Doctor mapRow(ResultSet rs) throws SQLException {
        Doctor d = new Doctor();
        d.setDoctorId(rs.getInt("doctor_id"));
        d.setFirstName(rs.getString("first_name"));
        d.setLastName(rs.getString("last_name"));
        d.setSpecialization(rs.getString("specialization"));
        d.setEmail(rs.getString("email"));
        d.setPhoneNumber(rs.getString("phone_number"));
        d.setDepartmentId(rs.getInt("department_id"));
        d.setDepartmentName(rs.getString("department_name"));
        Date hd = rs.getDate("hire_date");
        if (hd != null) d.setHireDate(hd.toLocalDate());
        d.setActive(rs.getBoolean("active"));
        return d;
    }
}
