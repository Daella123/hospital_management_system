package com.daella.hospital.model;

/**
 * Model class representing a PrescriptionItem entity.
 * Each prescription can have multiple items (medications).
 */
public class PrescriptionItem {

    private int    itemId;
    private int    prescriptionId;
    private String medicationName;
    private String dosage;
    private String frequency;
    private int    durationDays;
    private int    quantity;

    public PrescriptionItem() {}

    public PrescriptionItem(int itemId, int prescriptionId, String medicationName,
                            String dosage, String frequency, int durationDays, int quantity) {
        this.itemId         = itemId;
        this.prescriptionId = prescriptionId;
        this.medicationName = medicationName;
        this.dosage         = dosage;
        this.frequency      = frequency;
        this.durationDays   = durationDays;
        this.quantity       = quantity;
    }

    // --- Getters & Setters ---
    public int    getItemId()                           { return itemId; }
    public void   setItemId(int id)                     { this.itemId = id; }

    public int    getPrescriptionId()                   { return prescriptionId; }
    public void   setPrescriptionId(int id)             { this.prescriptionId = id; }

    public String getMedicationName()                   { return medicationName; }
    public void   setMedicationName(String name)        { this.medicationName = name; }

    public String getDosage()                           { return dosage; }
    public void   setDosage(String dosage)              { this.dosage = dosage; }

    public String getFrequency()                        { return frequency; }
    public void   setFrequency(String freq)             { this.frequency = freq; }

    public int    getDurationDays()                     { return durationDays; }
    public void   setDurationDays(int days)             { this.durationDays = days; }

    public int    getQuantity()                         { return quantity; }
    public void   setQuantity(int qty)                  { this.quantity = qty; }

    @Override
    public String toString() {
        return "PrescriptionItem{id=" + itemId + ", medication='" + medicationName
             + "', dosage='" + dosage + "', qty=" + quantity + "}";
    }
}
