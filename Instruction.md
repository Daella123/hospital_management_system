You are a senior software engineer, database architect, Java developer, and academic project assistant.

Your task is to generate a COMPLETE Hospital/Healthcare Management System project based strictly on the attached project brief.

IMPORTANT INSTRUCTIONS:
- Follow ALL requirements from the brief exactly
- Do NOT skip any required section
- Keep everything well-structured, academic, professional, and submission-ready
- Use clear headings and formatting
- Ensure consistency across all parts (ERD → SQL → JavaFX/JDBC → README → Testing)
- Where diagrams are needed, use text-based ERD representations or clearly structured descriptions
- Make sure the final output reflects the epics, user stories, acceptance criteria, technical requirements, deliverables, and evaluation criteria from the assignment
- Use MySQL or PostgreSQL for the relational database
- Normalize the database to Third Normal Form (3NF)

---

# PROJECT: Hospital/Healthcare Management System

## Project Objectives
The system must:
- Design and normalize a relational database schema for a hospital management domain
- Develop conceptual, logical, and physical database models
- Implement CRUD operations and complex queries using SQL and JDBC
- Integrate database operations into a JavaFX application
- Apply indexing, hashing, searching, and sorting to optimize access
- Measure and document performance improvement through optimization and indexing
- Compare relational and NoSQL design for unstructured data such as patient notes or medical logs

---

# Required Entity Groups
The relational design must include at least these entities:
- Patients
- Doctors
- Departments
- Appointments
- Prescriptions
- PrescriptionItems
- PatientFeedback
- MedicalInventory

---

# REQUIRED OUTPUT STRUCTURE

## 1. Epics, User Stories, and Acceptance Criteria
Rewrite the project in a clear structured way using the same epics and user stories from the brief:
- Epic 1: Database Design and Modeling
- Epic 2: Data Access and CRUD Operations
- Epic 3: Searching, Sorting, and Optimization
- Epic 4: Performance and Query Optimization
- Epic 5: Reporting and Documentation

For each epic:
- Include the user stories
- Include the acceptance criteria
- Ensure the generated solution satisfies them

---

## 2. Database Design Document

### 2.1 Conceptual Model
- Identify all major entities and relationships
- Present a conceptual ERD in text form

### 2.2 Logical Model
- Define all attributes
- Define primary keys
- Define foreign keys
- Explain relationships
- Ensure normalization up to 3NF

### 2.3 Physical Model
- Provide the physical schema
- Include SQL data types
- Include constraints
- Include indexes
- Enforce referential integrity

---

## 3. SQL Implementation Script

Provide:
- CREATE TABLE statements
- ALTER statements if needed
- Constraints
- Foreign keys
- Index creation
- Sample data inserts
- At least 10 complex SQL queries involving:
    - joins
    - aggregations
    - filtering
    - reporting
    - appointment or prescription analysis
    - patient history retrieval

Make sure the SQL is valid and executable.

---

## 4. JavaFX + JDBC Application

Build the application according to this architecture:
- Controller → Service → DAO

The application must include:
- Patient registration
- Doctor management
- Appointment scheduling
- CRUD operations
- Patient listing
- Viewing patient medical history
- Search filters and/or pagination
- Reporting
- Admin panel for patient/doctor management and performance monitoring

Requirements:
- Use JavaFX for user interaction
- Use JDBC with parameterized queries (PreparedStatement)
- Prevent SQL injection
- Include validation and user feedback messages
- Apply clean OOP and separation of concerns

Provide:
- Full project structure
- Main classes
- Model classes
- DAO classes
- Service classes
- Controller classes
- JDBC connection utility
- Sample Java code for key operations

---

## 5. Data Structures and Algorithms Integration

Implement and explain:

### 5.1 Hashing / Caching
- Use in-memory structures such as Map or List
- Show how caching improves lookup speed
- Include cache invalidation after updates

### 5.2 Searching
- Implement fast patient search by name or ID
- Make it case-insensitive
- Explain optimization through indexing and/or hashing

### 5.3 Sorting
- Sort patients, appointments, or reports
- Explain the algorithm or Java collection approach used

### 5.4 Indexing Concept
- Explain how database indexes work
- Explain how in-memory structures mirror indexing logic

---

## 6. Performance Optimization Report

Provide a before-and-after optimization report.

Include:
- Slow queries before optimization
- Optimized queries after indexing and caching
- Query execution time comparison
- Explanation of measurable improvements
- Clear methodology and findings

---

## 7. NoSQL Design for Unstructured Data
Include a NoSQL design section for patient notes or medical logs.

This section should:
- Provide an example NoSQL/JSON document model
- Explain why NoSQL is suitable for unstructured data
- Compare it briefly with the relational approach

Note:
- Treat this as a design/documentation extension aligned with the brief, not necessarily a full implementation unless clearly stated

---

## 8. README File

Write a complete README including:
- Project title
- Project description
- Features
- Technologies used
- Database setup instructions
- How to run SQL scripts
- How to configure the database connection
- How to run the JavaFX application
- Dependencies
- Project structure
- Notes on performance optimization

---

## 9. Testing Evidence

Provide:
- Test cases
- Expected outputs
- Validation scenarios
- Example successful CRUD results
- Example search/report outputs

If screenshots cannot be generated, clearly describe what the screenshots would show.

---

# QUALITY RULES
- Keep naming consistent across ERD, SQL, and Java code
- Use realistic hospital data
- Keep the work professional and submission-ready
- Do not use vague placeholders
- Ensure SQL is syntactically correct
- Ensure Java code is realistic and follows best practices
- Ensure all requirements from the brief are reflected

---

# FINAL OUTPUT ORDER
Generate the project in this exact order:

1. Epics, User Stories, and Acceptance Criteria
2. Database Design Document
3. SQL Implementation Script
4. JavaFX + JDBC Application
5. Data Structures and Algorithms Integration
6. Performance Optimization Report
7. NoSQL Design
8. README File
9. Testing Evidence

Generate full content.
Do not summarize.
Do not skip sections.