package com.daella.hospital.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model class representing a Patient entity.
 */
public class Patient {

    private int    patientId;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String email;
    private String phoneNumber;
    private String address;
    private String bloodType;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private LocalDateTime registeredAt;

    public Patient() {}

    public Patient(int patientId, String firstName, String lastName, LocalDate dateOfBirth,
                   String gender, String email, String phoneNumber, String address,
                   String bloodType, String emergencyContactName, String emergencyContactPhone) {
        this.patientId             = patientId;
        this.firstName             = firstName;
        this.lastName              = lastName;
        this.dateOfBirth           = dateOfBirth;
        this.gender                = gender;
        this.email                 = email;
        this.phoneNumber           = phoneNumber;
        this.address               = address;
        this.bloodType             = bloodType;
        this.emergencyContactName  = emergencyContactName;
        this.emergencyContactPhone = emergencyContactPhone;
    }

    // --- Getters & Setters ---
    public int getPatientId(){
        return patientId; }
    public void setPatientId(int id){
        this.patientId = id; }

    public String    getFirstName()                         { return firstName; }
    public void      setFirstName(String fn)                { this.firstName = fn; }

    public String    getLastName()                          { return lastName; }
    public void      setLastName(String ln)                 { this.lastName = ln; }

    public String    getFullName()                          { return firstName + " " + lastName; }

    public LocalDate getDateOfBirth()                       { return dateOfBirth; }
    public void      setDateOfBirth(LocalDate dob)          { this.dateOfBirth = dob; }

    public String    getGender()                            { return gender; }
    public void      setGender(String gender)               { this.gender = gender; }

    public String    getEmail()                             { return email; }
    public void      setEmail(String email)                 { this.email = email; }

    public String    getPhoneNumber()                       { return phoneNumber; }
    public void      setPhoneNumber(String phone)           { this.phoneNumber = phone; }

    public String    getAddress()                           { return address; }
    public void      setAddress(String address)             { this.address = address; }

    public String    getBloodType()                         { return bloodType; }
    public void      setBloodType(String bt)                { this.bloodType = bt; }

    public String    getEmergencyContactName()              { return emergencyContactName; }
    public void      setEmergencyContactName(String name)   { this.emergencyContactName = name; }

    public String    getEmergencyContactPhone()             { return emergencyContactPhone; }
    public void      setEmergencyContactPhone(String phone) { this.emergencyContactPhone = phone; }

    public LocalDateTime getRegisteredAt()                  { return registeredAt; }
    public void          setRegisteredAt(LocalDateTime ts)  { this.registeredAt = ts; }

    @Override
    public String toString() {
        return "Patient{id=" + patientId + ", name='" + getFullName() + "', dob=" + dateOfBirth + "}";
    }
}
