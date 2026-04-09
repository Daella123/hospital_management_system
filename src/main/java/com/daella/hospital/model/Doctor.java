package com.daella.hospital.model;

import java.time.LocalDate;

/**
 * Model class representing a Doctor entity.
 */
public class Doctor {

    private int     doctorId;
    private String  firstName;
    private String  lastName;
    private String  specialization;
    private String  email;
    private String  phoneNumber;
    private int     departmentId;
    private String  departmentName;  // convenience — joined from departments table
    private LocalDate hireDate;
    private boolean active;

    public Doctor() {}

    public Doctor(int doctorId, String firstName, String lastName, String specialization,
                  String email, String phoneNumber, int departmentId, LocalDate hireDate, boolean active) {
        this.doctorId       = doctorId;
        this.firstName      = firstName;
        this.lastName       = lastName;
        this.specialization = specialization;
        this.email          = email;
        this.phoneNumber    = phoneNumber;
        this.departmentId   = departmentId;
        this.hireDate       = hireDate;
        this.active         = active;
    }

    // --- Getters & Setters ---
    public int      getDoctorId()                     { return doctorId; }
    public void     setDoctorId(int id)               { this.doctorId = id; }

    public String   getFirstName()                    { return firstName; }
    public void     setFirstName(String fn)           { this.firstName = fn; }

    public String   getLastName()                     { return lastName; }
    public void     setLastName(String ln)            { this.lastName = ln; }

    public String   getFullName()                     { return firstName + " " + lastName; }

    public String   getSpecialization()               { return specialization; }
    public void     setSpecialization(String spec)    { this.specialization = spec; }

    public String   getEmail()                        { return email; }
    public void     setEmail(String email)            { this.email = email; }

    public String   getPhoneNumber()                  { return phoneNumber; }
    public void     setPhoneNumber(String phone)      { this.phoneNumber = phone; }

    public int      getDepartmentId()                 { return departmentId; }
    public void     setDepartmentId(int id)           { this.departmentId = id; }

    public String   getDepartmentName()               { return departmentName; }
    public void     setDepartmentName(String name)    { this.departmentName = name; }

    public LocalDate getHireDate()                    { return hireDate; }
    public void      setHireDate(LocalDate hd)        { this.hireDate = hd; }

    public boolean  isActive()                        { return active; }
    public void     setActive(boolean active)         { this.active = active; }

    @Override
    public String toString() {
        return "Doctor{id=" + doctorId + ", name='Dr. " + getFullName()
             + "', spec='" + specialization + "'}";
    }
}
