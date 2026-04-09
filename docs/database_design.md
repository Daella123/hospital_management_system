# Hospital Management System — Database Design Document

---

## 2.1 Conceptual Model (ERD — Text Form)

```
DEPARTMENTS
    |──< DOCTORS (many doctors belong to one department)
    |──< APPOINTMENTS (many appointments in one department)

PATIENTS
    |──< APPOINTMENTS  (one patient can have many appointments)
    |──< PRESCRIPTIONS (one patient can have many prescriptions)
    |──< PATIENT_FEEDBACK

DOCTORS
    |──< APPOINTMENTS  (one doctor can have many appointments)
    |──< PRESCRIPTIONS (one doctor can issue many prescriptions)
    |──< PATIENT_FEEDBACK

APPOINTMENTS
    |──< PRESCRIPTIONS     (one appointment may produce a prescription)
    |──< PATIENT_FEEDBACK  (one appointment may receive one feedback)

PRESCRIPTIONS
    |──< PRESCRIPTION_ITEMS (one prescription contains multiple medication lines)

MEDICAL_INVENTORY (standalone — tracks hospital stock)
```

---

## 2.2 Logical Model

### Departments
| Attribute       | Type        | Constraints       |
|----------------|-------------|-------------------|
| department_id  | INT         | PK, AUTO_INCREMENT|
| name           | VARCHAR(100)| NOT NULL, UNIQUE  |
| location       | VARCHAR(150)|                   |
| phone_number   | VARCHAR(20) |                   |

### Doctors
| Attribute      | Type        | Constraints           |
|---------------|-------------|-----------------------|
| doctor_id     | INT         | PK, AUTO_INCREMENT    |
| first_name    | VARCHAR(50) | NOT NULL              |
| last_name     | VARCHAR(50) | NOT NULL              |
| specialization| VARCHAR(100)| NOT NULL              |
| email         | VARCHAR(100)| UNIQUE                |
| phone_number  | VARCHAR(20) |                       |
| department_id | INT         | FK → departments      |
| hire_date     | DATE        |                       |
| active        | BOOLEAN     | DEFAULT TRUE          |

### Patients
| Attribute               | Type         | Constraints           |
|------------------------|--------------|-----------------------|
| patient_id             | INT          | PK, AUTO_INCREMENT    |
| first_name             | VARCHAR(50)  | NOT NULL              |
| last_name              | VARCHAR(50)  | NOT NULL              |
| date_of_birth          | DATE         | NOT NULL              |
| gender                 | ENUM         | Male/Female/Other     |
| email                  | VARCHAR(100) | UNIQUE                |
| phone_number           | VARCHAR(20)  |                       |
| address                | VARCHAR(255) |                       |
| blood_type             | VARCHAR(5)   |                       |
| emergency_contact_name | VARCHAR(100) |                       |
| emergency_contact_phone| VARCHAR(20)  |                       |

### Appointments
| Attribute        | Type      | Constraints                |
|-----------------|-----------|----------------------------|
| appointment_id  | INT       | PK, AUTO_INCREMENT         |
| patient_id      | INT       | FK → patients (CASCADE)    |
| doctor_id       | INT       | FK → doctors (RESTRICT)    |
| department_id   | INT       | FK → departments (SET NULL)|
| appointment_date| DATE      | NOT NULL                   |
| appointment_time| TIME      | NOT NULL                   |
| status          | ENUM      | Scheduled/Completed/...    |
| reason          | VARCHAR   |                            |
| notes           | TEXT      |                            |

### Prescriptions
| Attribute      | Type  | Constraints                  |
|---------------|-------|------------------------------|
| prescription_id| INT  | PK, AUTO_INCREMENT           |
| patient_id     | INT  | FK → patients (CASCADE)      |
| doctor_id      | INT  | FK → doctors (RESTRICT)      |
| appointment_id | INT  | FK → appointments (SET NULL) |
| issued_date    | DATE | NOT NULL                     |
| notes          | TEXT |                              |

### PrescriptionItems
| Attribute      | Type         | Constraints                     |
|---------------|--------------|---------------------------------|
| item_id        | INT         | PK, AUTO_INCREMENT              |
| prescription_id| INT         | FK → prescriptions (CASCADE)    |
| medication_name| VARCHAR(150)| NOT NULL                        |
| dosage         | VARCHAR(100)|                                 |
| frequency      | VARCHAR(100)|                                 |
| duration_days  | INT         |                                 |
| quantity       | INT         |                                 |

### PatientFeedback
| Attribute      | Type     | Constraints                 |
|---------------|----------|-----------------------------|
| feedback_id   | INT      | PK, AUTO_INCREMENT          |
| patient_id    | INT      | FK → patients (CASCADE)     |
| doctor_id     | INT      | FK → doctors (SET NULL)     |
| appointment_id| INT      | FK → appointments (SET NULL)|
| rating        | TINYINT  | CHECK (1–5)                 |
| comments      | TEXT     |                             |

### MedicalInventory
| Attribute    | Type          | Constraints          |
|-------------|---------------|----------------------|
| item_id     | INT           | PK, AUTO_INCREMENT   |
| item_name   | VARCHAR(150)  | NOT NULL             |
| category    | VARCHAR(100)  |                      |
| quantity    | INT           | DEFAULT 0            |
| unit        | VARCHAR(50)   |                      |
| unit_price  | DECIMAL(10,2) |                      |
| supplier    | VARCHAR(150)  |                      |
| expiry_date | DATE          |                      |
| reorder_level| INT          | DEFAULT 10           |

---

## 2.3 Normalization (3NF Compliance)

**1NF:** All tables have atomic values, unique rows keyed by a single-column INT PK.

**2NF:** No partial dependencies — every non-key attribute depends fully on the entire PK.

**3NF:** No transitive dependencies:
- Doctor's department name was moved out of the doctors table into its own `departments` table.
- Medication details are in `prescription_items`, not duplicated in `prescriptions`.
- `PatientFeedback` links to `appointments` via FK (not embedding appointment data).

---

## 2.4 Physical Schema Indexes

| Index Name              | Table              | Column(s)            | Purpose                        |
|------------------------|--------------------|----------------------|--------------------------------|
| idx_patient_lastname   | patients           | last_name            | Name search (most common query)|
| idx_patient_firstname  | patients           | first_name           | Name search                    |
| idx_patient_email      | patients           | email                | Duplicate email prevention     |
| idx_doctor_lastname    | doctors            | last_name            | Doctor lookup                  |
| idx_doctor_dept        | doctors            | department_id        | Department filter join         |
| idx_appt_date          | appointments       | appointment_date     | Upcoming/range queries         |
| idx_appt_patient       | appointments       | patient_id           | Patient history lookup         |
| idx_appt_doctor        | appointments       | doctor_id            | Doctor workload queries        |
| idx_appt_status        | appointments       | status               | Status filter                  |
| idx_inventory_name     | medical_inventory  | item_name            | Inventory search               |
| idx_inventory_expiry   | medical_inventory  | expiry_date          | Expiry alert queries           |

All foreign keys are enforced with ON UPDATE CASCADE and appropriate ON DELETE behaviour (CASCADE for patient-owned records, SET NULL for optional links, RESTRICT for doctor references to prevent accidental deletion).
