# NoSQL Design for Patient Notes & Medical Logs

---

## Why NoSQL for Patient Notes?

Relational databases excel at structured, consistent data (appointments, prescriptions). However, patient notes and medical logs are:

- **Unstructured** — free text, varying fields per encounter
- **Nested** — a single visit may have lab results, vital signs, and physician notes
- **Append-only** — logs grow continuously; rows are rarely updated
- **Variable schema** — different specialties record different fields

A document-oriented NoSQL store (e.g., **MongoDB**) fits these requirements naturally.

---

## JSON Document Model

### Collection: `patient_medical_logs`

```json
{
  "_id": "ObjectId('507f1f77bcf86cd799439011')",
  "patient_id": 1,
  "patient_name": "John Adams",
  "encounter_date": "2025-01-10T09:00:00Z",
  "doctor_id": 1,
  "doctor_name": "Dr. Sarah Mitchell",
  "department": "Cardiology",
  "encounter_type": "Outpatient",

  "vitals": {
    "blood_pressure": "138/88 mmHg",
    "heart_rate": "82 bpm",
    "temperature": "36.8°C",
    "oxygen_saturation": "97%",
    "weight_kg": 84.5
  },

  "chief_complaint": "Intermittent chest tightness over the past 2 weeks.",

  "physician_notes": [
    "Patient presents with mild hypertension.",
    "ECG shows normal sinus rhythm.",
    "Advised lifestyle modifications: reduced sodium diet, regular aerobic exercise."
  ],

  "diagnoses": [
    { "code": "I10", "description": "Essential (primary) hypertension" }
  ],

  "lab_results": [
    { "test": "Complete Blood Count",  "result": "Normal", "date": "2025-01-10" },
    { "test": "Lipid Panel", "result": "LDL: 4.1 mmol/L (borderline high)", "date": "2025-01-10" }
  ],

  "attachments": [
    { "type": "X-ray", "url": "/files/xray_johnAdams_20250110.pdf" }
  ],

  "follow_up": "Return in 4 weeks for blood pressure monitoring.",
  "created_at": "2025-01-10T09:45:00Z",
  "updated_at": "2025-01-10T09:45:00Z"
}
```

---

## Comparison: Relational vs NoSQL

| Aspect              | Relational (MySQL)          | NoSQL (MongoDB)              |
|--------------------|-----------------------------|------------------------------|
| Schema             | Fixed, enforced             | Flexible, per-document       |
| Nested data        | Requires multiple JOIN tables| Native nested objects/arrays |
| Free-text support  | TEXT column (limited query) | Full-text index built-in     |
| Scalability        | Vertical scaling            | Horizontal sharding          |
| Best for           | Appointments, prescriptions | Notes, logs, attachments     |
| ACID compliance    | Full transactions           | Per-document in most cases   |

---

## Hybrid Architecture Recommendation

Use **both** databases together:

```
MySQL (hospital_db)            MongoDB (hospital_logs)
─────────────────────          ────────────────────────
Patients                  ──→  patient_medical_logs
Doctors                         (linked via patient_id)
Appointments
Prescriptions
```

The relational DB holds structured transactional data. MongoDB stores unstructured encounter logs, physician notes, and attachments. `patient_id` serves as the cross-store foreign key.
