package com.daella.hospital.service;

import com.daella.hospital.dao.PatientDAO;
import com.daella.hospital.model.Patient;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for Patient business logic.
 *
 * DSA Integration:
 *  - HashMap<Integer, Patient> as in-memory cache (mirrors a hash-index — O(1) lookup by ID)
 *  - Collections.sort() with Comparator for flexible sorting
 *  - Case-insensitive linear search on cached list (supplemented by DB index for large datasets)
 *  - Cache invalidation after create/update/delete to maintain consistency
 */
public class PatientService {

    private final PatientDAO patientDAO = new PatientDAO();

    /**
     * HASHING / CACHING
     * HashMap keyed by patient_id.  O(1) average lookup by ID.
     * Mirrors a database hash-index: avoids a full table scan for single-record retrieval.
     */
    private final Map<Integer, Patient> cache = new HashMap<>();
    private boolean cacheLoaded = false;

    // ------------------------------------------------------------ CACHE LOAD
    /** Loads all patients from DB into cache (lazy init). */
    private void ensureCacheLoaded() throws SQLException {
        if (!cacheLoaded) {
            List<Patient> patients = patientDAO.getAllPatients();
            cache.clear();
            for (Patient p : patients) {
                cache.put(p.getPatientId(), p);
            }
            cacheLoaded = true;
            System.out.println("[Cache] Patient cache loaded: " + cache.size() + " entries.");
        }
    }

    /** Invalidates the cache (called after any write operation). */
    private void invalidateCache() {
        cache.clear();
        cacheLoaded = false;
        System.out.println("[Cache] Patient cache invalidated.");
    }

    // --------------------------------------------------------------- SORTING
    /**
     * SORTING — returns all patients sorted by last name then first name.
     * Uses Collections.sort() with a Comparator (TimSort: O(n log n)).
     */
    public List<Patient> getAllPatientsSortedByName() throws SQLException {
        ensureCacheLoaded();
        List<Patient> list = new ArrayList<>(cache.values());
        list.sort(Comparator.comparing(Patient::getLastName)
                            .thenComparing(Patient::getFirstName));
        return list;
    }

    /** Sorts patients by date-of-birth (age). */
    public List<Patient> getAllPatientsSortedByAge() throws SQLException {
        ensureCacheLoaded();
        List<Patient> list = new ArrayList<>(cache.values());
        list.sort(Comparator.comparing(Patient::getDateOfBirth));
        return list;
    }

    // -------------------------------------------------------------- SEARCHING
    /**
     * SEARCHING — case-insensitive search by full name on the in-memory cache.
     * For very large datasets the DB index on last_name is used via PatientDAO.searchByName().
     * Here we demonstrate in-memory search: O(n) scan but avoids DB round-trip.
     */
    public List<Patient> searchByName(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) return getAllPatientsSortedByName();
        ensureCacheLoaded();
        String lower = keyword.toLowerCase();
        return cache.values().stream()
            .filter(p -> p.getFirstName().toLowerCase().contains(lower)
                      || p.getLastName().toLowerCase().contains(lower))
            .sorted(Comparator.comparing(Patient::getLastName))
            .collect(Collectors.toList());
    }

    /**
     * O(1) lookup by ID using the HashMap cache.
     * If not in cache, falls back to DB query and warm-loads the entry.
     */
    public Patient getPatientById(int id) throws SQLException {
        ensureCacheLoaded();
        if (cache.containsKey(id)) {
            System.out.println("[Cache] HIT  — patient id=" + id);
            return cache.get(id);
        }
        System.out.println("[Cache] MISS — querying DB for patient id=" + id);
        Patient p = patientDAO.getPatientById(id);
        if (p != null) cache.put(id, p);
        return p;
    }

    // -------------------------------------------------------------- CRUD
    public int addPatient(Patient p) throws SQLException {
        int id = patientDAO.addPatient(p);
        invalidateCache();
        return id;
    }

    public boolean updatePatient(Patient p) throws SQLException {
        boolean ok = patientDAO.updatePatient(p);
        invalidateCache();
        return ok;
    }

    public boolean deletePatient(int id) throws SQLException {
        boolean ok = patientDAO.deletePatient(id);
        invalidateCache();
        return ok;
    }

    public int getTotalCount() throws SQLException {
        return patientDAO.getTotalPatientCount();
    }
}
