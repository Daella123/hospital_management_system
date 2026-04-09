package com.daella.hospital.controller;

import com.daella.hospital.dao.MedicalInventoryDAO;
import com.daella.hospital.model.MedicalInventory;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Medical Inventory view (inventory.fxml).
 */
public class InventoryController implements Initializable {

    @FXML private TableView<MedicalInventory>              inventoryTable;
    @FXML private TableColumn<MedicalInventory, Integer>   colId;
    @FXML private TableColumn<MedicalInventory, String>    colName, colCategory, colUnit, colStatus;
    @FXML private TableColumn<MedicalInventory, Integer>   colQty;
    @FXML private TableColumn<MedicalInventory, BigDecimal> colPrice;
    @FXML private TableColumn<MedicalInventory, LocalDate> colExpiry;
    @FXML private TableColumn<MedicalInventory, Void>      colActions;
    @FXML private TextField  searchField;
    @FXML private CheckBox   lowStockOnly;
    @FXML private Label      statusLabel;

    private final MedicalInventoryDAO inventoryDAO = new MedicalInventoryDAO();
    private final ObservableList<MedicalInventory> data = FXCollections.observableArrayList();
    private List<MedicalInventory> allItems;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        loadInventory();
    }

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colExpiry.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isLowStock() ? "⚠ LOW STOCK" : "OK"));
        setupActionColumn();
        inventoryTable.setItems(data);
    }

    private void setupActionColumn() {
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button editBtn   = new Button("✏ Edit");
            final Button deleteBtn = new Button("🗑 Delete");
            final HBox box = new HBox(6, editBtn, deleteBtn);
            {
                box.setAlignment(Pos.CENTER);
                editBtn.setStyle("-fx-background-color: #3a7bd5; -fx-text-fill: white; -fx-font-size: 11; -fx-padding: 4 8; -fx-background-radius: 4; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-size: 11; -fx-padding: 4 8; -fx-background-radius: 4; -fx-cursor: hand;");
                editBtn.setOnAction(e -> onEditItem(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> onDeleteItem(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadInventory() {
        try {
            allItems = inventoryDAO.getAllItems();
            data.setAll(allItems);
            long lowCount = allItems.stream().filter(MedicalInventory::isLowStock).count();
            statusLabel.setText("Total: " + allItems.size() + " items | " + lowCount + " low stock alerts.");
        } catch (SQLException e) { showError("Failed to load inventory: " + e.getMessage()); }
    }

    @FXML private void onSearch() {
        String kw = searchField.getText().toLowerCase();
        List<MedicalInventory> source = Boolean.TRUE.equals(lowStockOnly.isSelected())
            ? allItems.stream().filter(MedicalInventory::isLowStock).toList()
            : allItems;
        data.setAll(source.stream()
            .filter(i -> i.getItemName().toLowerCase().contains(kw))
            .toList());
    }

    @FXML private void onLowStockFilter() {
        if (Boolean.TRUE.equals(lowStockOnly.isSelected())) {
            data.setAll(allItems.stream().filter(MedicalInventory::isLowStock).toList());
        } else {
            data.setAll(allItems);
        }
        statusLabel.setText("Showing " + data.size() + " items.");
    }

    @FXML private void onAddItem() {
        Dialog<MedicalInventory> dialog = buildItemDialog(null);
        dialog.showAndWait().ifPresent(item -> {
            try {
                int id = inventoryDAO.addItem(item);
                if (id > 0) { showSuccess("Item added, ID: " + id); loadInventory(); }
            } catch (SQLException e) { showError("Add failed: " + e.getMessage()); }
        });
    }

    private void onEditItem(MedicalInventory item) {
        Dialog<MedicalInventory> dialog = buildItemDialog(item);
        dialog.showAndWait().ifPresent(updated -> {
            updated.setItemId(item.getItemId());
            try {
                if (inventoryDAO.updateItem(updated)) { showSuccess("Item updated."); loadInventory(); }
            } catch (SQLException e) { showError("Update failed: " + e.getMessage()); }
        });
    }

    private void onDeleteItem(MedicalInventory item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete '" + item.getItemName() + "'?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    if (inventoryDAO.deleteItem(item.getItemId())) { showSuccess("Item deleted."); loadInventory(); }
                } catch (SQLException e) { showError("Delete failed: " + e.getMessage()); }
            }
        });
    }

    private Dialog<MedicalInventory> buildItemDialog(MedicalInventory existing) {
        Dialog<MedicalInventory> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Inventory Item" : "Edit Item");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField nameField     = new TextField(existing != null ? existing.getItemName()           : "");
        TextField categoryField = new TextField(existing != null ? existing.getCategory()           : "");
        TextField qtyField      = new TextField(existing != null ? String.valueOf(existing.getQuantity())  : "0");
        TextField unitField     = new TextField(existing != null ? existing.getUnit()               : "Units");
        TextField priceField    = new TextField(existing != null ? existing.getUnitPrice().toString() : "0.00");
        TextField supplierField = new TextField(existing != null ? existing.getSupplier()           : "");
        DatePicker expiryPicker = new DatePicker(existing != null ? existing.getExpiryDate()        : null);
        TextField reorderField  = new TextField(existing != null ? String.valueOf(existing.getReorderLevel()) : "10");

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(8);
        grid.addRow(0, new Label("Item Name:"),  nameField,    new Label("Category:"),  categoryField);
        grid.addRow(1, new Label("Quantity:"),   qtyField,     new Label("Unit:"),      unitField);
        grid.addRow(2, new Label("Unit Price:"), priceField,   new Label("Supplier:"),  supplierField);
        grid.addRow(3, new Label("Expiry Date:"), expiryPicker, new Label("Reorder Level:"), reorderField);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                MedicalInventory item = new MedicalInventory();
                item.setItemName(nameField.getText().trim());
                item.setCategory(categoryField.getText().trim());
                item.setQuantity(Integer.parseInt(qtyField.getText().trim()));
                item.setUnit(unitField.getText().trim());
                item.setUnitPrice(new BigDecimal(priceField.getText().trim()));
                item.setSupplier(supplierField.getText().trim());
                item.setExpiryDate(expiryPicker.getValue());
                item.setReorderLevel(Integer.parseInt(reorderField.getText().trim()));
                return item;
            }
            return null;
        });
        return dialog;
    }

    private void showSuccess(String msg) { statusLabel.setStyle("-fx-text-fill: #81c784;"); statusLabel.setText("✔ " + msg); }
    private void showError(String msg)   { statusLabel.setStyle("-fx-text-fill: #e53e3e;"); statusLabel.setText("✘ " + msg); }
}
