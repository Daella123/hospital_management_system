package com.daella.hospital.service;

import com.daella.hospital.dao.DoctorDAO;
import com.daella.hospital.model.Doctor;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for Doctor business logic.
 * Includes HashMap caching and stream-based filtering/sorting.
 */
public class DoctorService {

    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final Map<Integer, Doctor> cache = new HashMap<>();
    private boolean cacheLoaded = false;

    private void ensureCacheLoaded() throws SQLException {
        if (!cacheLoaded) {
            cache.clear();
            doctorDAO.getAllDoctors().forEach(d -> cache.put(d.getDoctorId(), d));
            cacheLoaded = true;
        }
    }

    private void invalidateCache() {
        cache.clear();
        cacheLoaded = false;
    }

    public List<Doctor> getAllDoctors() throws SQLException {
        ensureCacheLoaded();
        List<Doctor> list = new ArrayList<>(cache.values());
        list.sort(Comparator.comparing(Doctor::getLastName));
        return list;
    }

    /** Filter doctors by department using in-memory cache — avoids extra DB query. */
    public List<Doctor> getDoctorsByDepartment(int departmentId) throws SQLException {
        ensureCacheLoaded();
        return cache.values().stream()
            .filter(d -> d.getDepartmentId() == departmentId)
            .sorted(Comparator.comparing(Doctor::getLastName))
            .collect(Collectors.toList());
    }

    public Doctor getDoctorById(int id) throws SQLException {
        ensureCacheLoaded();
        return cache.getOrDefault(id, doctorDAO.getDoctorById(id));
    }

    public int addDoctor(Doctor d) throws SQLException {
        int id = doctorDAO.addDoctor(d);
        invalidateCache();
        return id;
    }

    public boolean updateDoctor(Doctor d) throws SQLException {
        boolean ok = doctorDAO.updateDoctor(d);
        invalidateCache();
        return ok;
    }

    public boolean deleteDoctor(int id) throws SQLException {
        boolean ok = doctorDAO.deleteDoctor(id);
        invalidateCache();
        return ok;
    }

    public int getTotalCount() throws SQLException {
        return doctorDAO.getTotalDoctorCount();
    }
}
