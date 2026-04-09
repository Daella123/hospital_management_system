# Hospital Management System

A full-stack **JavaFX + JDBC + MySQL** Hospital Management System for academic project submission. Built to 3NF database standards with integrated Data Structures & Algorithms (caching, sorting, searching).

---

## Features

- 👤 **Patient Registration** — CRUD with validation, blood type, emergency contacts
- 🩺 **Doctor Management** — Department assignment, specialization tracking
- 📅 **Appointment Scheduling** — Status lifecycle (Scheduled → Completed / Cancelled)
- 💊 **Prescription Management** — Prescriptions with multiple medication items
- 🏪 **Medical Inventory** — Stock tracking with low-stock and expiry alerts
- 📈 **Reports & Analytics** — KPI dashboard, doctor workload aggregation
- 🔍 **Smart Search** — Case-insensitive patient search with in-memory caching
- ⚡ **Performance Optimization** — HashMap cache (O(1) lookups), DB indexes, sorted views

---

## Technologies Used

| Layer       | Technology                  |
|-------------|----------------------------|
| UI          | JavaFX 21 + FXML           |
| Database    | MySQL 8+                   |
| DB Access   | JDBC (PreparedStatement)   |
| Build       | Apache Maven               |
| Java        | Java 21                    |
| Pattern     | MVC (Controller→Service→DAO)|

---

## Prerequisites

1. **Java 21** — [Download JDK 21](https://adoptium.net/)
2. **MySQL 8+** — [Download MySQL](https://dev.mysql.com/downloads/mysql/)
3. **Apache Maven 3.8+** — [Download Maven](https://maven.apache.org/)

---

## Database Setup

### 1. Start MySQL and create the database

```sql
-- Option A: Run the full setup script
mysql -u root -p < src/main/resources/hospital_schema.sql
```

### 2. Configure connection credentials

Edit `src/main/java/com/daella/hospital/db/DatabaseConnection.java`:

```java
private static final String URL      = "jdbc:mysql://localhost:3306/hospital_db?serverTimezone=UTC&useSSL=false";
private static final String USERNAME = "root";       // ← your MySQL username
private static final String PASSWORD = "root";       // ← your MySQL password
```

### 3. (Optional) Run complex query examples

```bash
mysql -u root -p hospital_db < src/main/resources/hospital_queries.sql
```

---

## Running the Application

```bash
# Navigate to project root
cd hospitalManagementSystem

# Run with Maven JavaFX plugin
mvn javafx:run
```

Or open in IntelliJ IDEA → right-click `MainApp.java` → Run.

---

## Project Structure

```
hospitalManagementSystem/
├── src/main/java/com/daella/hospital/
│   ├── MainApp.java                    ← JavaFX entry point
│   ├── db/
│   │   └── DatabaseConnection.java    ← Singleton JDBC
│   ├── model/                          ← 8 POJO entities
│   ├── dao/                            ← 6 DAO classes (CRUD)
│   ├── service/                        ← 4 service classes (cache/sort/search)
│   └── controller/                     ← 6 JavaFX controllers
├── src/main/resources/
│   ├── fxml/                           ← 6 FXML view files
│   ├── hospital_schema.sql             ← DDL + sample data
│   └── hospital_queries.sql            ← 12 complex SQL queries
├── docs/
│   ├── database_design.md             ← Deliverable 1
│   ├── performance_report.md          ← Deliverable 4
│   ├── nosql_design.md               ← Deliverable 5
│   ├── README.md                      ← Deliverable 6 (this file)
│   └── testing_evidence.md            ← Deliverable 7
└── pom.xml
```

---

## Dependencies (pom.xml)

| Dependency            | Version |
|----------------------|---------|
| javafx-controls      | 21.0.2  |
| javafx-fxml          | 21.0.2  |
| mysql-connector-j    | 8.3.0   |
| javafx-maven-plugin  | 0.0.8   |

---

## Performance Notes

- Patient lookups by ID use a **HashMap cache** — O(1) after first load, avoids repeated DB round-trips.
- Name searches use a **case-insensitive** stream filter on the cached list; the DB index `idx_patient_lastname` provides O(log n) for large-scale queries.
- All write operations (`add`, `update`, `delete`) **invalidate the cache** automatically.
- Use `EXPLAIN SELECT * FROM patients WHERE last_name = 'Adams'` to verify index usage in MySQL Workbench.

---

## DSA Integration Summary

| DSA Concept   | Implementation                         | Location            |
|--------------|----------------------------------------|---------------------|
| Hashing      | `HashMap<Integer, Patient>` cache      | `PatientService`    |
| Cache Inv.   | `cache.clear()` on write ops           | All service classes |
| Searching    | Stream filter (case-insensitive)       | `PatientService`    |
| Sorting      | `Comparator` chaining + `Collections.sort()` | All services  |
| Indexing     | MySQL B-tree indexes on FK/search cols | `hospital_schema.sql` |
