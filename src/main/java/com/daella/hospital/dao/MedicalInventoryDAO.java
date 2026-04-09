package com.daella.hospital.dao;

import com.daella.hospital.db.DatabaseConnection;
import com.daella.hospital.model.MedicalInventory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for MedicalInventory CRUD operations.
 */
public class MedicalInventoryDAO {

    public List<MedicalInventory> getAllItems() throws SQLException {
        List<MedicalInventory> list = new ArrayList<>();
        String sql = "SELECT * FROM medical_inventory ORDER BY category, item_name";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<MedicalInventory> getLowStockItems() throws SQLException {
        List<MedicalInventory> list = new ArrayList<>();
        String sql = "SELECT * FROM medical_inventory WHERE quantity <= reorder_level ORDER BY quantity ASC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<MedicalInventory> searchByName(String keyword) throws SQLException {
        List<MedicalInventory> list = new ArrayList<>();
        String sql = "SELECT * FROM medical_inventory WHERE LOWER(item_name) LIKE ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int addItem(MedicalInventory item) throws SQLException {
        String sql = """
            INSERT INTO medical_inventory
              (item_name, category, quantity, unit, unit_price, supplier, expiry_date, reorder_level)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getItemName());
            ps.setString(2, item.getCategory());
            ps.setInt(3,    item.getQuantity());
            ps.setString(4, item.getUnit());
            ps.setBigDecimal(5, item.getUnitPrice());
            ps.setString(6, item.getSupplier());
            ps.setDate(7,   item.getExpiryDate() != null ? Date.valueOf(item.getExpiryDate()) : null);
            ps.setInt(8,    item.getReorderLevel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean updateItem(MedicalInventory item) throws SQLException {
        String sql = """
            UPDATE medical_inventory SET
              item_name = ?, category = ?, quantity = ?, unit = ?,
              unit_price = ?, supplier = ?, expiry_date = ?, reorder_level = ?
            WHERE item_id = ?
            """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, item.getItemName());
            ps.setString(2, item.getCategory());
            ps.setInt(3,    item.getQuantity());
            ps.setString(4, item.getUnit());
            ps.setBigDecimal(5, item.getUnitPrice());
            ps.setString(6, item.getSupplier());
            ps.setDate(7,   item.getExpiryDate() != null ? Date.valueOf(item.getExpiryDate()) : null);
            ps.setInt(8,    item.getReorderLevel());
            ps.setInt(9,    item.getItemId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteItem(int itemId) throws SQLException {
        String sql = "DELETE FROM medical_inventory WHERE item_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    private MedicalInventory mapRow(ResultSet rs) throws SQLException {
        MedicalInventory item = new MedicalInventory();
        item.setItemId(rs.getInt("item_id"));
        item.setItemName(rs.getString("item_name"));
        item.setCategory(rs.getString("category"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnit(rs.getString("unit"));
        item.setUnitPrice(rs.getBigDecimal("unit_price"));
        item.setSupplier(rs.getString("supplier"));
        Date ed = rs.getDate("expiry_date");
        if (ed != null) item.setExpiryDate(ed.toLocalDate());
        item.setReorderLevel(rs.getInt("reorder_level"));
        Timestamp ts = rs.getTimestamp("last_updated");
        if (ts != null) item.setLastUpdated(ts.toLocalDateTime());
        return item;
    }
}
