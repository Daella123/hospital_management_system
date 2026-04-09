package com.daella.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * Model class representing an Appointment entity.
 */
public class Appointment {

    private int       appointmentId;
    private int       patientId;
    private int       doctorId;
    private int       departmentId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String    status;   // Scheduled, Completed, Cancelled, No-Show
    private String    reason;
    private String    notes;
    private LocalDateTime createdAt;

    // Convenience fields (from JOINs)
    private String patientName;
    private String doctorName;
    private String departmentName;

    public Appointment() {}

    public Appointment(int appointmentId, int patientId, int doctorId, int departmentId,
                       LocalDate appointmentDate, LocalTime appointmentTime,
                       String status, String reason, String notes) {
        this.appointmentId   = appointmentId;
        this.patientId       = patientId;
        this.doctorId        = doctorId;
        this.departmentId    = departmentId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status          = status;
        this.reason          = reason;
        this.notes           = notes;
    }

    // --- Getters & Setters ---
    public int       getAppointmentId()                   { return appointmentId; }
    public void      setAppointmentId(int id)             { this.appointmentId = id; }

    public int       getPatientId()                       { return patientId; }
    public void      setPatientId(int id)                 { this.patientId = id; }

    public int       getDoctorId()                        { return doctorId; }
    public void      setDoctorId(int id)                  { this.doctorId = id; }

    public int       getDepartmentId()                    { return departmentId; }
    public void      setDepartmentId(int id)              { this.departmentId = id; }

    public LocalDate getAppointmentDate()                 { return appointmentDate; }
    public void      setAppointmentDate(LocalDate d)      { this.appointmentDate = d; }

    public LocalTime getAppointmentTime()                 { return appointmentTime; }
    public void      setAppointmentTime(LocalTime t)      { this.appointmentTime = t; }

    public String    getStatus()                          { return status; }
    public void      setStatus(String status)             { this.status = status; }

    public String    getReason()                          { return reason; }
    public void      setReason(String reason)             { this.reason = reason; }

    public String    getNotes()                           { return notes; }
    public void      setNotes(String notes)               { this.notes = notes; }

    public LocalDateTime getCreatedAt()                   { return createdAt; }
    public void          setCreatedAt(LocalDateTime ts)   { this.createdAt = ts; }

    public String    getPatientName()                     { return patientName; }
    public void      setPatientName(String n)             { this.patientName = n; }

    public String    getDoctorName()                      { return doctorName; }
    public void      setDoctorName(String n)              { this.doctorName = n; }

    public String    getDepartmentName()                  { return departmentName; }
    public void      setDepartmentName(String n)          { this.departmentName = n; }

    @Override
    public String toString() {
        return "Appointment{id=" + appointmentId + ", date=" + appointmentDate
             + ", patient='" + patientName + "', status='" + status + "'}";
    }
}
