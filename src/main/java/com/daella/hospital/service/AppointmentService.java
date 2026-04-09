package com.daella.hospital.service;

import com.daella.hospital.dao.AppointmentDAO;
import com.daella.hospital.model.Appointment;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for Appointment business logic.
 * Includes date-based sorting and status filtering.
 */
public class AppointmentService {

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    public List<Appointment> getAllAppointments() throws SQLException {
        return appointmentDAO.getAllAppointments();
    }

    public List<Appointment> getUpcomingAppointments() throws SQLException {
        return appointmentDAO.getUpcomingAppointments();
    }

    public List<Appointment> getAppointmentsByPatient(int patientId) throws SQLException {
        return appointmentDAO.getAppointmentsByPatient(patientId);
    }

    public List<Appointment> getAppointmentsByDoctor(int doctorId) throws SQLException {
        return appointmentDAO.getAppointmentsByDoctor(doctorId);
    }

    /** Sort in-memory list by date then time — uses Comparator chaining. */
    public List<Appointment> sortByDateAscending(List<Appointment> appointments) {
        return appointments.stream()
            .sorted(Comparator.comparing(Appointment::getAppointmentDate)
                              .thenComparing(Appointment::getAppointmentTime))
            .collect(Collectors.toList());
    }

    /** Filter by status (Scheduled, Completed, Cancelled, No-Show). */
    public List<Appointment> filterByStatus(List<Appointment> appointments, String status) {
        return appointments.stream()
            .filter(a -> a.getStatus().equalsIgnoreCase(status))
            .collect(Collectors.toList());
    }

    public int addAppointment(Appointment a) throws SQLException {
        return appointmentDAO.addAppointment(a);
    }

    public boolean updateAppointment(Appointment a) throws SQLException {
        return appointmentDAO.updateAppointment(a);
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        return appointmentDAO.updateStatus(id, status);
    }

    public boolean deleteAppointment(int id) throws SQLException {
        return appointmentDAO.deleteAppointment(id);
    }

    public int getTotalCount() throws SQLException {
        return appointmentDAO.getTotalAppointmentCount();
    }
}
