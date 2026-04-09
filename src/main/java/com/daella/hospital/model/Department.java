package com.daella.hospital.model;

import java.time.LocalDate;

/**
 * Model class representing a Department entity.
 */
public class Department {

    private int departmentId;
    private String name;
    private String location;
    private String phoneNumber;

    public Department() {}

    public Department(int departmentId, String name, String location, String phoneNumber) {
        this.departmentId = departmentId;
        this.name         = name;
        this.location     = location;
        this.phoneNumber  = phoneNumber;
    }

    // --- Getters & Setters ---
    public int    getDepartmentId()              { return departmentId; }
    public void   setDepartmentId(int id)        { this.departmentId = id; }

    public String getName()                      { return name; }
    public void   setName(String name)           { this.name = name; }

    public String getLocation()                  { return location; }
    public void   setLocation(String location)   { this.location = location; }

    public String getPhoneNumber()               { return phoneNumber; }
    public void   setPhoneNumber(String phone)   { this.phoneNumber = phone; }

    @Override
    public String toString() {
        return "Department{id=" + departmentId + ", name='" + name + "', location='" + location + "'}";
    }
}
