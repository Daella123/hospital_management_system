package com.daella.hospital.service;

import com.daella.hospital.dao.PrescriptionDAO;
import com.daella.hospital.model.Prescription;
import com.daella.hospital.model.PrescriptionItem;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for Prescription and PrescriptionItem business logic.
 */
public class PrescriptionService {

    private final PrescriptionDAO prescriptionDAO = new PrescriptionDAO();

    public List<Prescription> getAllPrescriptions() throws SQLException {
        return prescriptionDAO.getAllPrescriptions();
    }

    public List<Prescription> getPrescriptionsByPatient(int patientId) throws SQLException {
        return prescriptionDAO.getPrescriptionsByPatient(patientId);
    }

    public List<PrescriptionItem> getItems(int prescriptionId) throws SQLException {
        return prescriptionDAO.getItemsByPrescription(prescriptionId);
    }

    public int addPrescription(Prescription pr) throws SQLException {
        return prescriptionDAO.addPrescription(pr);
    }

    public int addItem(PrescriptionItem item) throws SQLException {
        return prescriptionDAO.addItem(item);
    }

    public boolean deletePrescription(int id) throws SQLException {
        return prescriptionDAO.deletePrescription(id);
    }

    public boolean deleteItem(int itemId) throws SQLException {
        return prescriptionDAO.deleteItem(itemId);
    }
}
