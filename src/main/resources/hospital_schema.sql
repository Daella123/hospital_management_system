-- ============================================================
-- Hospital Management System - Database Schema
-- Database: hospital_db
-- Standard: MySQL 8+, Normalized to 3NF
-- ============================================================

CREATE DATABASE IF NOT EXISTS hospital_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hospital_db;

-- ============================================================
-- TABLE: departments
-- ============================================================
CREATE TABLE IF NOT EXISTS departments (
    department_id   INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    location        VARCHAR(150),
    phone_number    VARCHAR(20),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: doctors
-- ============================================================
CREATE TABLE IF NOT EXISTS doctors (
    doctor_id       INT AUTO_INCREMENT PRIMARY KEY,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    specialization  VARCHAR(100) NOT NULL,
    email           VARCHAR(100) UNIQUE,
    phone_number    VARCHAR(20),
    department_id   INT,
    hire_date       DATE,
    active          BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doctor_department FOREIGN KEY (department_id)
        REFERENCES departments(department_id) ON DELETE SET NULL ON UPDATE CASCADE
);

-- ============================================================
-- TABLE: patients
-- ============================================================
CREATE TABLE IF NOT EXISTS patients (
    patient_id      INT AUTO_INCREMENT PRIMARY KEY,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    date_of_birth   DATE         NOT NULL,
    gender          ENUM('Male','Female','Other') NOT NULL,
    email           VARCHAR(100) UNIQUE,
    phone_number    VARCHAR(20),
    address         VARCHAR(255),
    blood_type      VARCHAR(5),
    emergency_contact_name  VARCHAR(100),
    emergency_contact_phone VARCHAR(20),
    registered_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: appointments
-- ============================================================
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id  INT AUTO_INCREMENT PRIMARY KEY,
    patient_id      INT NOT NULL,
    doctor_id       INT NOT NULL,
    department_id   INT,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    status          ENUM('Scheduled','Completed','Cancelled','No-Show') DEFAULT 'Scheduled',
    reason          VARCHAR(255),
    notes           TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id)
        REFERENCES patients(patient_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_appt_doctor FOREIGN KEY (doctor_id)
        REFERENCES doctors(doctor_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_appt_department FOREIGN KEY (department_id)
        REFERENCES departments(department_id) ON DELETE SET NULL ON UPDATE CASCADE
);

-- ============================================================
-- TABLE: prescriptions
-- ============================================================
CREATE TABLE IF NOT EXISTS prescriptions (
    prescription_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id      INT NOT NULL,
    doctor_id       INT NOT NULL,
    appointment_id  INT,
    issued_date     DATE NOT NULL,
    notes           TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pres_patient FOREIGN KEY (patient_id)
        REFERENCES patients(patient_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pres_doctor FOREIGN KEY (doctor_id)
        REFERENCES doctors(doctor_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pres_appointment FOREIGN KEY (appointment_id)
        REFERENCES appointments(appointment_id) ON DELETE SET NULL ON UPDATE CASCADE
);

-- ============================================================
-- TABLE: prescription_items
-- ============================================================
CREATE TABLE IF NOT EXISTS prescription_items (
    item_id             INT AUTO_INCREMENT PRIMARY KEY,
    prescription_id     INT NOT NULL,
    medication_name     VARCHAR(150) NOT NULL,
    dosage              VARCHAR(100),
    frequency           VARCHAR(100),
    duration_days       INT,
    quantity            INT,
    CONSTRAINT fk_item_prescription FOREIGN KEY (prescription_id)
        REFERENCES prescriptions(prescription_id) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- TABLE: patient_feedback
-- ============================================================
CREATE TABLE IF NOT EXISTS patient_feedback (
    feedback_id     INT AUTO_INCREMENT PRIMARY KEY,
    patient_id      INT NOT NULL,
    doctor_id       INT,
    appointment_id  INT,
    rating          TINYINT CHECK (rating BETWEEN 1 AND 5),
    comments        TEXT,
    submitted_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fb_patient FOREIGN KEY (patient_id)
        REFERENCES patients(patient_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_fb_doctor FOREIGN KEY (doctor_id)
        REFERENCES doctors(doctor_id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_fb_appointment FOREIGN KEY (appointment_id)
        REFERENCES appointments(appointment_id) ON DELETE SET NULL ON UPDATE CASCADE
);

-- ============================================================
-- TABLE: medical_inventory
-- ============================================================
CREATE TABLE IF NOT EXISTS medical_inventory (
    item_id         INT AUTO_INCREMENT PRIMARY KEY,
    item_name       VARCHAR(150) NOT NULL,
    category        VARCHAR(100),
    quantity        INT DEFAULT 0,
    unit            VARCHAR(50),
    unit_price      DECIMAL(10,2),
    supplier        VARCHAR(150),
    expiry_date     DATE,
    reorder_level   INT DEFAULT 10,
    last_updated    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ============================================================
-- INDEXES — High-frequency columns for fast lookups
-- ============================================================
CREATE INDEX idx_patient_lastname   ON patients(last_name);
CREATE INDEX idx_patient_firstname  ON patients(first_name);
CREATE INDEX idx_patient_email      ON patients(email);
CREATE INDEX idx_patient_dob        ON patients(date_of_birth);

CREATE INDEX idx_doctor_lastname    ON doctors(last_name);
CREATE INDEX idx_doctor_dept        ON doctors(department_id);
CREATE INDEX idx_doctor_spec        ON doctors(specialization);

CREATE INDEX idx_appt_date          ON appointments(appointment_date);
CREATE INDEX idx_appt_patient       ON appointments(patient_id);
CREATE INDEX idx_appt_doctor        ON appointments(doctor_id);
CREATE INDEX idx_appt_status        ON appointments(status);

CREATE INDEX idx_pres_patient       ON prescriptions(patient_id);
CREATE INDEX idx_pres_doctor        ON prescriptions(doctor_id);

CREATE INDEX idx_inventory_name     ON medical_inventory(item_name);
CREATE INDEX idx_inventory_category ON medical_inventory(category);
CREATE INDEX idx_inventory_expiry   ON medical_inventory(expiry_date);

-- ============================================================
-- SAMPLE DATA
-- ============================================================

-- Departments
INSERT INTO departments (name, location, phone_number) VALUES
('Cardiology',        'Wing A - Floor 2', '555-0101'),
('Neurology',         'Wing B - Floor 3', '555-0102'),
('Orthopedics',       'Wing C - Floor 1', '555-0103'),
('Pediatrics',        'Wing D - Floor 4', '555-0104'),
('Emergency',         'Ground Floor',     '555-0105'),
('Oncology',          'Wing E - Floor 5', '555-0106'),
('Dermatology',       'Wing A - Floor 1', '555-0107'),
('General Medicine',  'Wing B - Floor 1', '555-0108');

-- Doctors
INSERT INTO doctors (first_name, last_name, specialization, email, phone_number, department_id, hire_date) VALUES
('Sarah',   'Mitchell',  'Cardiologist',        'sarah.mitchell@hospital.com',  '555-1001', 1, '2018-03-15'),
('James',   'Reynolds',  'Neurologist',         'james.reynolds@hospital.com',  '555-1002', 2, '2015-07-20'),
('Emily',   'Crawford',  'Orthopedic Surgeon',  'emily.crawford@hospital.com',  '555-1003', 3, '2019-01-10'),
('Michael', 'Torres',    'Pediatrician',        'michael.torres@hospital.com',  '555-1004', 4, '2017-06-01'),
('Laura',   'Bennett',   'Emergency Physician', 'laura.bennett@hospital.com',   '555-1005', 5, '2020-09-15'),
('David',   'Harrison',  'Oncologist',          'david.harrison@hospital.com',  '555-1006', 6, '2016-11-22'),
('Sophia',  'Lawson',    'Dermatologist',       'sophia.lawson@hospital.com',   '555-1007', 7, '2021-04-05'),
('Robert',  'Nguyen',    'General Practitioner','robert.nguyen@hospital.com',   '555-1008', 8, '2014-02-28'),
('Anna',    'Patel',     'Cardiologist',        'anna.patel@hospital.com',      '555-1009', 1, '2022-08-11'),
('Chris',   'Wallace',   'Neurologist',         'chris.wallace@hospital.com',   '555-1010', 2, '2023-01-03');

-- Patients
INSERT INTO patients (first_name, last_name, date_of_birth, gender, email, phone_number, address, blood_type, emergency_contact_name, emergency_contact_phone) VALUES
('John',    'Adams',     '1980-05-14', 'Male',   'john.adams@email.com',     '555-2001', '12 Oak St, Springfield', 'A+',  'Mary Adams',    '555-2002'),
('Maria',   'Garcia',    '1995-08-21', 'Female', 'maria.garcia@email.com',   '555-2003', '45 Elm Ave, Riverside',  'O-',  'Carlos Garcia', '555-2004'),
('Peter',   'Johnson',   '1972-12-03', 'Male',   'peter.johnson@email.com',  '555-2005', '78 Pine Rd, Lakewood',   'B+',  'Sue Johnson',   '555-2006'),
('Rachel',  'Williams',  '1988-03-29', 'Female', 'rachel.w@email.com',       '555-2007', '22 Maple Blvd, Newton',  'AB+', 'Tom Williams',  '555-2008'),
('Ahmed',   'Hassan',    '2000-11-15', 'Male',   'ahmed.hassan@email.com',   '555-2009', '9 Cedar Lane, Oldtown',  'A-',  'Layla Hassan',  '555-2010'),
('Chloe',   'Martin',    '1965-07-30', 'Female', 'chloe.martin@email.com',   '555-2011', '33 Birch St, Ferndale',  'O+',  'Paul Martin',   '555-2012'),
('Kevin',   'Lee',       '1990-04-18', 'Male',   'kevin.lee@email.com',      '555-2013', '56 Spruce Ct, Hilltop',  'B-',  'Amy Lee',       '555-2014'),
('Sandra',  'Brown',     '1978-09-05', 'Female', 'sandra.brown@email.com',   '555-2015', '11 Walnut Dr, Eastside', 'AB-', 'Mark Brown',    '555-2016'),
('Tom',     'Davis',     '2005-02-20', 'Male',   'tom.davis@email.com',      '555-2017', '67 Ash Way, Westend',    'A+',  'Linda Davis',   '555-2018'),
('Nina',    'Wilson',    '1983-06-12', 'Female', 'nina.wilson@email.com',    '555-2019', '88 Poplar Blvd, Midtown','O-',  'Rick Wilson',   '555-2020');

-- Appointments
INSERT INTO appointments (patient_id, doctor_id, department_id, appointment_date, appointment_time, status, reason) VALUES
(1, 1, 1, '2025-01-10', '09:00:00', 'Completed',  'Chest pain evaluation'),
(2, 4, 4, '2025-01-12', '10:30:00', 'Completed',  'Routine pediatric checkup'),
(3, 2, 2, '2025-01-15', '14:00:00', 'Completed',  'Migraine follow-up'),
(4, 3, 3, '2025-01-18', '11:00:00', 'Completed',  'Knee pain assessment'),
(5, 8, 8, '2025-02-01', '08:30:00', 'Completed',  'General wellness check'),
(6, 6, 6, '2025-02-05', '13:00:00', 'Completed',  'Cancer screening'),
(7, 7, 7, '2025-02-10', '15:00:00', 'Completed',  'Eczema treatment'),
(8, 5, 5, '2025-02-14', '09:30:00', 'Completed',  'Emergency abdominal pain'),
(9, 4, 4, '2025-03-01', '10:00:00', 'Scheduled',  'Pediatric annual checkup'),
(10,1, 1, '2025-03-05', '11:30:00', 'Scheduled',  'Hypertension monitoring'),
(1, 2, 2, '2025-03-10', '14:30:00', 'Scheduled',  'Neurological assessment'),
(3, 1, 1, '2025-03-12', '09:00:00', 'Cancelled',  'Cardiology consult');

-- Prescriptions
INSERT INTO prescriptions (patient_id, doctor_id, appointment_id, issued_date, notes) VALUES
(1, 1, 1, '2025-01-10', 'Monitor blood pressure daily'),
(2, 4, 2, '2025-01-12', 'Vitamin supplement course'),
(3, 2, 3, '2025-01-15', 'Migraine relief protocol'),
(4, 3, 4, '2025-01-18', 'Post-assessment pain management'),
(5, 8, 5, '2025-02-01', 'General preventive care'),
(6, 6, 6, '2025-02-05', 'Chemotherapy support medication');

-- Prescription Items
INSERT INTO prescription_items (prescription_id, medication_name, dosage, frequency, duration_days, quantity) VALUES
(1, 'Amlodipine',    '5mg',  'Once daily',      30, 30),
(1, 'Aspirin',       '75mg', 'Once daily',      30, 30),
(2, 'Vitamin D3',    '1000IU','Once daily',      60, 60),
(2, 'Calcium',       '500mg', 'Twice daily',     60, 120),
(3, 'Sumatriptan',   '50mg',  'As needed',       14, 6),
(3, 'Ibuprofen',     '400mg', 'Three times daily',7, 21),
(4, 'Naproxen',      '500mg', 'Twice daily',      14, 28),
(5, 'Multivitamin',  '1 tab', 'Once daily',       90, 90),
(6, 'Ondansetron',   '8mg',   'Twice daily',      21, 42),
(6, 'Dexamethasone', '4mg',   'Once daily',       14, 14);

-- Patient Feedback
INSERT INTO patient_feedback (patient_id, doctor_id, appointment_id, rating, comments) VALUES
(1, 1, 1, 5, 'Dr. Mitchell was excellent. Very thorough.'),
(2, 4, 2, 4, 'Great with kids, very patient.'),
(3, 2, 3, 5, 'Very knowledgeable about migraines.'),
(4, 3, 4, 4, 'Good assessment, clear explanation.'),
(5, 8, 5, 3, 'Wait time was long but doctor was helpful.'),
(6, 6, 6, 5, 'Dr. Harrison gave me hope. Outstanding care.'),
(7, 7, 7, 4, 'Effective treatment, would recommend.'),
(8, 5, 8, 5, 'Emergency handled quickly and professionally.');

-- Medical Inventory
INSERT INTO medical_inventory (item_name, category, quantity, unit, unit_price, supplier, expiry_date, reorder_level) VALUES
('Paracetamol 500mg',   'Medication',      500, 'Tablets',  0.05,  'PharmaCo Ltd',    '2026-12-31', 100),
('Ibuprofen 400mg',     'Medication',      300, 'Tablets',  0.08,  'MedSupply Inc',   '2026-06-30', 80),
('Amlodipine 5mg',      'Medication',      200, 'Tablets',  0.20,  'CardioPharm',     '2027-01-15', 50),
('Surgical Gloves L',   'Supplies',       1000, 'Pairs',    0.30,  'SurgiPro',        '2025-12-31', 200),
('Syringe 5ml',         'Supplies',       2000, 'Units',    0.15,  'MedDevices Co',   '2027-03-01', 500),
('Blood Glucose Strips','Diagnostic',      400, 'Strips',   0.50,  'DiagLab SA',      '2025-09-30', 100),
('Bandage Roll',        'Supplies',        600, 'Rolls',    0.25,  'WoundCare Inc',   '2028-01-01', 150),
('Ondansetron 8mg',     'Medication',      150, 'Tablets',  0.90,  'OncoPharma',      '2026-08-20', 30),
('Dexamethasone 4mg',   'Medication',      100, 'Tablets',  0.60,  'OncoPharma',      '2026-11-11', 20),
('Saline Solution 1L',  'Fluids',          250, 'Bags',     2.50,  'FluidMed GmbH',   '2026-05-15', 50);
