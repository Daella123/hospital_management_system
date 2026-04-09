package com.daella.hospital.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model class representing a MedicalInventory entity.
 */
public class MedicalInventory {

    private int        itemId;
    private String     itemName;
    private String     category;
    private int        quantity;
    private String     unit;
    private BigDecimal unitPrice;
    private String     supplier;
    private LocalDate  expiryDate;
    private int        reorderLevel;
    private LocalDateTime lastUpdated;

    public MedicalInventory() {}

    public MedicalInventory(int itemId, String itemName, String category, int quantity,
                            String unit, BigDecimal unitPrice, String supplier,
                            LocalDate expiryDate, int reorderLevel) {
        this.itemId       = itemId;
        this.itemName     = itemName;
        this.category     = category;
        this.quantity     = quantity;
        this.unit         = unit;
        this.unitPrice    = unitPrice;
        this.supplier     = supplier;
        this.expiryDate   = expiryDate;
        this.reorderLevel = reorderLevel;
    }

    // --- Getters & Setters ---
    public int        getItemId()                       { return itemId; }
    public void       setItemId(int id)                 { this.itemId = id; }

    public String     getItemName()                     { return itemName; }
    public void       setItemName(String name)          { this.itemName = name; }

    public String     getCategory()                     { return category; }
    public void       setCategory(String category)      { this.category = category; }

    public int        getQuantity()                     { return quantity; }
    public void       setQuantity(int qty)              { this.quantity = qty; }

    public String     getUnit()                         { return unit; }
    public void       setUnit(String unit)              { this.unit = unit; }

    public BigDecimal getUnitPrice()                    { return unitPrice; }
    public void       setUnitPrice(BigDecimal price)    { this.unitPrice = price; }

    public String     getSupplier()                     { return supplier; }
    public void       setSupplier(String supplier)      { this.supplier = supplier; }

    public LocalDate  getExpiryDate()                   { return expiryDate; }
    public void       setExpiryDate(LocalDate d)        { this.expiryDate = d; }

    public int        getReorderLevel()                 { return reorderLevel; }
    public void       setReorderLevel(int level)        { this.reorderLevel = level; }

    public LocalDateTime getLastUpdated()               { return lastUpdated; }
    public void          setLastUpdated(LocalDateTime ts){ this.lastUpdated = ts; }

    /** Returns true if current quantity is at or below reorder level. */
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    @Override
    public String toString() {
        return "MedicalInventory{id=" + itemId + ", item='" + itemName
             + "', qty=" + quantity + ", reorder=" + reorderLevel + "}";
    }
}
