# Testing Evidence
## Hospital Management System

---

## Test Cases — CRUD Operations

### TC-01: Add New Patient

| Field                | Value                        |
|---------------------|------------------------------|
| First Name          | Alice                        |
| Last Name           | Thompson                     |
| Date of Birth       | 1992-07-14                   |
| Gender              | Female                       |
| Email               | alice.t@email.com            |
| Phone               | 555-9999                     |
| Blood Type          | B+                           |

**Expected Result:**
- Patient inserted with new `patient_id`.
- Status label shows: `✔ Patient registered with ID: 11`
- Patient appears in the table sorted alphabetically under 'T'.

**SQL Verification:**
```sql
SELECT * FROM patients WHERE email = 'alice.t@email.com';
-- Returns 1 row with patient_id = 11
```

---

### TC-02: Search Patient by Name (Case-Insensitive)

**Input:** Search field → `"john"`

**Expected Result:**
- Results show: "John Adams"
- Search is case-insensitive; "JOHN", "john", "John" all return the same result.
- Status label: `Found 1 patient(s) matching 'john'.`
- Cache HIT logged to console if patient was recently loaded.

---

### TC-03: Update Patient Phone Number

**Steps:**
1. Click ✏ Edit on patient "Peter Johnson"
2. Change phone to `555-8888`
3. Click OK

**Expected Result:**
- Cache is invalidated and reloaded.
- Updated phone number visible in table.
- SQL: `SELECT phone_number FROM patients WHERE patient_id = 3;` → returns `555-8888`

---

### TC-04: Delete Patient with Cascade

**Steps:**
1. Click 🗑 Delete on patient "Tom Davis" (patient_id = 9)
2. Confirm deletion in dialog

**Expected Result:**
- Patient row removed from table.
- All associated appointments deleted (ON DELETE CASCADE).
- Status: `✔ Patient deleted.`

**SQL Verification:**
```sql
SELECT COUNT(*) FROM patients WHERE patient_id = 9;
-- Returns: 0
SELECT COUNT(*) FROM appointments WHERE patient_id = 9;
-- Returns: 0 (cascade deleted)
```

---

### TC-05: Schedule Appointment

**Input:**
- Patient: "Maria Garcia"
- Doctor: "Dr. Michael Torres"
- Date: 2025-04-15
- Time: 10:30
- Reason: Pediatric annual checkup

**Expected Result:**
- New appointment created with status `Scheduled`.
- Appears in appointment table sorted by date.
- Status: `✔ Appointment scheduled, ID: 13`

---

### TC-06: Update Appointment Status to Completed

**Steps:** Click ✔ Complete on appointment ID 9

**Expected Result:**
- Status column updates to `Completed`.
- SQL: `SELECT status FROM appointments WHERE appointment_id = 9;` → `Completed`

---

### TC-07: Inventory Low-Stock Alert

**Setup:** Set quantity of "Dexamethasone 4mg" to 5 (below reorder level 20).

**Expected Result:**
- Stock Status column shows `⚠ LOW STOCK` for that item.
- Checking "Low Stock Only" checkbox filters to show only low-stock items.

---

### TC-08: Reports Dashboard — KPI Counts

**Expected Result:**
| KPI            | Expected Value |
|---------------|----------------|
| Total Patients | 10             |
| Active Doctors | 10             |
| Total Appointments | 12         |
| Low Stock Alerts | Depends on current inventory |

---

### TC-09: Input Validation — Missing Required Fields

**Attempt:** Open Add Patient dialog, leave First Name blank, click OK.

**Expected Result:**
- Error message shown: `✘ First and last name are required.`
- No database insert occurs.
- Dialog remains open (in real dialog implementation, prevented by null return).

---

### TC-10: SQL Injection Prevention

**Attempt:** Enter `' OR '1'='1` into patient search field.

**Expected Result:**
- Query uses `PreparedStatement` — the input is treated as a literal string.
- Result: 0 patients found matching `' or '1'='1`.
- No unauthorized data returned.

**Verification:**
```java
// In PatientDAO.searchByName():
ps.setString(1, "%" + keyword.toLowerCase() + "%");
// keyword is parameterized — never concatenated directly into SQL
```

---

## Complex Query Outputs

### Doctor Workload Query (Query 4 from hospital_queries.sql)

Expected output (first 3 rows):

| doctor_name       | specialization   | department       | total | completed | cancelled |
|------------------|-----------------|-----------------|-------|-----------|-----------|
| Sarah Mitchell   | Cardiologist    | Cardiology       | 2     | 1         | 1         |
| Michael Torres   | Pediatrician    | Pediatrics       | 2     | 1         | 0         |
| James Reynolds   | Neurologist     | Neurology        | 2     | 1         | 0         |

---

### Patient Feedback Ratings (Query 7)

| doctor_name     | avg_rating | total_reviews |
|----------------|------------|---------------|
| Sarah Mitchell | 5.00       | 1             |
| David Harrison | 5.00       | 1             |
| Laura Bennett  | 5.00       | 1             |
| James Reynolds | 5.00       | 1             |
| Emily Crawford | 4.00       | 1             |
| Michael Torres | 4.00       | 1             |

---

## What Screenshots Would Show

> Since screenshots cannot be generated in this document, below is a precise description:

1. **Patient Management Screen** — Dark-themed table with 10 patient rows, search bar at top, blue "＋ Add Patient" button. Each row has ✏ Edit (blue) and 🗑 Delete (red) buttons.

2. **Appointment Scheduling Screen** — Purple-accented table with 12 appointments, status filter dropdown, rows colored by status.

3. **Reports Dashboard** — Four colorful KPI cards (blue=patients, green=doctors, purple=appointments, orange=inventory alerts) above a doctor workload table.

4. **Inventory Screen** — Orange-accented table showing medication items with "⚠ LOW STOCK" badges. Low Stock Only checkbox filters view.

5. **Add Patient Dialog** — Form grid with fields for all patient attributes, DatePicker for DOB, ComboBox for gender and blood type.
