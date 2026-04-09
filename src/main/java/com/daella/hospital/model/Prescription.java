package com.daella.hospital.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model class representing a Prescription entity.
 */
public class Prescription {

    private int           prescriptionId;
    private int           patientId;
    private int           doctorId;
    private int           appointmentId;
    private LocalDate     issuedDate;
    private String        notes;
    private LocalDateTime createdAt;

    // Convenience fields
    private String patientName;
    private String doctorName;

    public Prescription() {}

    public Prescription(int prescriptionId, int patientId, int doctorId,
                        int appointmentId, LocalDate issuedDate, String notes) {
        this.prescriptionId = prescriptionId;
        this.patientId      = patientId;
        this.doctorId       = doctorId;
        this.appointmentId  = appointmentId;
        this.issuedDate     = issuedDate;
        this.notes          = notes;
    }

    // --- Getters & Setters ---
    public int       getPrescriptionId()                  { return prescriptionId; }
    public void      setPrescriptionId(int id)            { this.prescriptionId = id; }

    public int       getPatientId()                       { return patientId; }
    public void      setPatientId(int id)                 { this.patientId = id; }

    public int       getDoctorId()                        { return doctorId; }
    public void      setDoctorId(int id)                  { this.doctorId = id; }

    public int       getAppointmentId()                   { return appointmentId; }
    public void      setAppointmentId(int id)             { this.appointmentId = id; }

    public LocalDate getIssuedDate()                      { return issuedDate; }
    public void      setIssuedDate(LocalDate d)           { this.issuedDate = d; }

    public String    getNotes()                           { return notes; }
    public void      setNotes(String notes)               { this.notes = notes; }

    public LocalDateTime getCreatedAt()                   { return createdAt; }
    public void          setCreatedAt(LocalDateTime ts)   { this.createdAt = ts; }

    public String    getPatientName()                     { return patientName; }
    public void      setPatientName(String n)             { this.patientName = n; }

    public String    getDoctorName()                      { return doctorName; }
    public void      setDoctorName(String n)              { this.doctorName = n; }

    @Override
    public String toString() {
        return "Prescription{id=" + prescriptionId + ", patient='" + patientName
             + "', issued=" + issuedDate + "}";
    }
}
