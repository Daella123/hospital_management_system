-- ============================================================
-- Hospital Management System - Complex SQL Queries
-- ============================================================

USE hospital_db;

-- ============================================================
-- Query 1: Full patient listing with age calculation
-- ============================================================
SELECT
    p.patient_id,
    CONCAT(p.first_name, ' ', p.last_name)          AS full_name,
    p.gender,
    p.blood_type,
    TIMESTAMPDIFF(YEAR, p.date_of_birth, CURDATE())  AS age,
    p.phone_number,
    p.email
FROM patients p
ORDER BY p.last_name, p.first_name;

-- ============================================================
-- Query 2: Appointments with patient and doctor details
-- JOIN across patients, doctors, departments
-- ============================================================
SELECT
    a.appointment_id,
    a.appointment_date,
    a.appointment_time,
    a.status,
    CONCAT(p.first_name, ' ', p.last_name)  AS patient_name,
    CONCAT(d.first_name, ' ', d.last_name)  AS doctor_name,
    d.specialization,
    dep.name                                AS department
FROM appointments a
JOIN patients    p   ON a.patient_id    = p.patient_id
JOIN doctors     d   ON a.doctor_id     = d.doctor_id
JOIN departments dep ON a.department_id = dep.department_id
ORDER BY a.appointment_date DESC, a.appointment_time;

-- ============================================================
-- Query 3: Patient medical history (all appointments + prescriptions)
-- ============================================================
SELECT
    CONCAT(p.first_name, ' ', p.last_name)      AS patient_name,
    a.appointment_date,
    a.reason,
    a.status,
    CONCAT(dr.first_name, ' ', dr.last_name)    AS doctor_name,
    pr.prescription_id,
    pr.issued_date                              AS prescription_date,
    pr.notes                                    AS prescription_notes
FROM patients p
LEFT JOIN appointments  a  ON p.patient_id = a.patient_id
LEFT JOIN doctors       dr ON a.doctor_id  = dr.doctor_id
LEFT JOIN prescriptions pr ON pr.patient_id = p.patient_id
                          AND pr.appointment_id = a.appointment_id
WHERE p.patient_id = 1
ORDER BY a.appointment_date DESC;

-- ============================================================
-- Query 4: Doctor workload report — total appointments per doctor
-- AGGREGATION: COUNT, GROUP BY, HAVING
-- ============================================================
SELECT
    CONCAT(d.first_name, ' ', d.last_name)  AS doctor_name,
    d.specialization,
    dep.name                                AS department,
    COUNT(a.appointment_id)                 AS total_appointments,
    SUM(CASE WHEN a.status = 'Completed'  THEN 1 ELSE 0 END) AS completed,
    SUM(CASE WHEN a.status = 'Cancelled'  THEN 1 ELSE 0 END) AS cancelled,
    SUM(CASE WHEN a.status = 'Scheduled'  THEN 1 ELSE 0 END) AS scheduled
FROM doctors d
LEFT JOIN appointments  a   ON d.doctor_id     = a.doctor_id
LEFT JOIN departments   dep ON d.department_id = dep.department_id
GROUP BY d.doctor_id, d.first_name, d.last_name, d.specialization, dep.name
HAVING COUNT(a.appointment_id) > 0
ORDER BY total_appointments DESC;

-- ============================================================
-- Query 5: Monthly appointment trend (aggregation by month)
-- ============================================================
SELECT
    YEAR(appointment_date)  AS year,
    MONTH(appointment_date) AS month,
    MONTHNAME(appointment_date) AS month_name,
    COUNT(*)                AS total_appointments,
    SUM(CASE WHEN status = 'Completed' THEN 1 ELSE 0 END) AS completed,
    SUM(CASE WHEN status = 'Cancelled' THEN 1 ELSE 0 END) AS cancelled
FROM appointments
GROUP BY YEAR(appointment_date), MONTH(appointment_date), MONTHNAME(appointment_date)
ORDER BY year, month;

-- ============================================================
-- Query 6: Prescription item analysis — most prescribed medications
-- ============================================================
SELECT
    pi.medication_name,
    COUNT(pi.item_id)           AS times_prescribed,
    SUM(pi.quantity)            AS total_units_prescribed,
    AVG(pi.duration_days)       AS avg_duration_days
FROM prescription_items pi
JOIN prescriptions pr ON pi.prescription_id = pr.prescription_id
GROUP BY pi.medication_name
ORDER BY times_prescribed DESC;

-- ============================================================
-- Query 7: Patient feedback report — average rating per doctor
-- ============================================================
SELECT
    CONCAT(d.first_name, ' ', d.last_name)  AS doctor_name,
    d.specialization,
    dep.name                                AS department,
    COUNT(pf.feedback_id)                   AS total_reviews,
    ROUND(AVG(pf.rating), 2)               AS average_rating,
    MIN(pf.rating)                          AS lowest_rating,
    MAX(pf.rating)                          AS highest_rating
FROM doctors d
JOIN patient_feedback pf ON d.doctor_id  = pf.doctor_id
JOIN departments     dep ON d.department_id = dep.department_id
GROUP BY d.doctor_id, d.first_name, d.last_name, d.specialization, dep.name
ORDER BY average_rating DESC;

-- ============================================================
-- Query 8: Inventory alerts — items below reorder level or expiring
-- FILTERING: WHERE, AND, OR
-- ============================================================
SELECT
    item_name,
    category,
    quantity,
    reorder_level,
    expiry_date,
    unit_price,
    supplier,
    CASE
        WHEN quantity   <= reorder_level         THEN 'LOW STOCK'
        WHEN expiry_date <= DATE_ADD(CURDATE(), INTERVAL 90 DAY) THEN 'EXPIRING SOON'
        ELSE 'OK'
    END AS alert_status
FROM medical_inventory
WHERE quantity <= reorder_level
   OR expiry_date <= DATE_ADD(CURDATE(), INTERVAL 90 DAY)
ORDER BY quantity ASC, expiry_date ASC;

-- ============================================================
-- Query 9: Department performance summary
-- Joins departments, doctors, appointments
-- ============================================================
SELECT
    dep.name                                AS department,
    dep.location,
    COUNT(DISTINCT d.doctor_id)             AS total_doctors,
    COUNT(DISTINCT a.patient_id)            AS unique_patients_served,
    COUNT(a.appointment_id)                 AS total_appointments,
    ROUND(AVG(pf.rating), 2)               AS avg_patient_rating
FROM departments dep
LEFT JOIN doctors      d   ON dep.department_id = d.department_id
LEFT JOIN appointments a   ON dep.department_id = a.department_id
LEFT JOIN patient_feedback pf ON a.appointment_id = pf.appointment_id
GROUP BY dep.department_id, dep.name, dep.location
ORDER BY total_appointments DESC;

-- ============================================================
-- Query 10: Patients who have never had an appointment
-- Reporting: LEFT JOIN + NULL filter
-- ============================================================
SELECT
    p.patient_id,
    CONCAT(p.first_name, ' ', p.last_name)          AS patient_name,
    p.email,
    p.phone_number,
    p.registered_at
FROM patients p
LEFT JOIN appointments a ON p.patient_id = a.patient_id
WHERE a.appointment_id IS NULL
ORDER BY p.registered_at DESC;

-- ============================================================
-- Query 11: Upcoming appointments in the next 30 days
-- ============================================================
SELECT
    a.appointment_date,
    a.appointment_time,
    CONCAT(p.first_name, ' ', p.last_name)  AS patient_name,
    CONCAT(d.first_name, ' ', d.last_name)  AS doctor_name,
    d.specialization,
    a.reason
FROM appointments a
JOIN patients p ON a.patient_id = p.patient_id
JOIN doctors  d ON a.doctor_id  = d.doctor_id
WHERE a.status = 'Scheduled'
  AND a.appointment_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
ORDER BY a.appointment_date, a.appointment_time;

-- ============================================================
-- Query 12: Top prescribed doctors (research use)
-- Subquery + ORDER BY
-- ============================================================
SELECT
    CONCAT(d.first_name, ' ', d.last_name)  AS doctor_name,
    d.specialization,
    total_prescriptions
FROM doctors d
JOIN (
    SELECT doctor_id, COUNT(*) AS total_prescriptions
    FROM prescriptions
    GROUP BY doctor_id
) AS prc ON d.doctor_id = prc.doctor_id
ORDER BY total_prescriptions DESC
LIMIT 5;

-- ============================================================
-- PERFORMANCE: EXPLAIN plans for index validation
-- ============================================================
EXPLAIN SELECT * FROM patients WHERE last_name = 'Adams';
EXPLAIN SELECT * FROM appointments WHERE appointment_date = '2025-03-05';
EXPLAIN SELECT * FROM appointments WHERE patient_id = 1;
