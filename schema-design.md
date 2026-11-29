# Database Schema Design — Smart Clinic Management System

## 1. Relational Database Design (MySQL)

The relational schema manages structured core entities: administrators, doctors, patients, and appointments.

### Table Definitions

#### 1. `admins`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique identifier for the admin |
| `username` | `VARCHAR(100)` | `NOT NULL, UNIQUE` | Admin login username |
| `email` | `VARCHAR(150)` | `NOT NULL, UNIQUE` | Admin email address |
| `password` | `VARCHAR(255)` | `NOT NULL` | Hashed password |

#### 2. `doctors`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique identifier for the doctor |
| `name` | `VARCHAR(100)` | `NOT NULL` | Full name of the doctor |
| `specialty` | `VARCHAR(100)` | `NOT NULL` | Medical specialty |
| `email` | `VARCHAR(150)` | `NOT NULL, UNIQUE` | Doctor email address |
| `password` | `VARCHAR(255)` | `NOT NULL` | Hashed account password |
| `phone` | `VARCHAR(20)` | `NOT NULL, UNIQUE` | Contact phone number |

#### 3. `doctor_available_times`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `doctor_id` | `BIGINT` | `NOT NULL, FOREIGN KEY REFERENCES doctors(id) ON DELETE CASCADE` | Associated doctor ID |
| `available_times` | `VARCHAR(50)` | `NOT NULL` | Available time slot (e.g., `09:00-10:00`) |

#### 4. `patients`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique identifier for the patient |
| `name` | `VARCHAR(100)` | `NOT NULL` | Full name of the patient |
| `email` | `VARCHAR(150)` | `NOT NULL, UNIQUE` | Patient email address |
| `password` | `VARCHAR(255)` | `NOT NULL` | Hashed account password |
| `phone` | `VARCHAR(20)` | `NOT NULL, UNIQUE` | Patient phone number |
| `address` | `VARCHAR(255)` | `NULL` | Residential address |

#### 5. `appointments`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique identifier for the appointment |
| `doctor_id` | `BIGINT` | `NOT NULL, FOREIGN KEY REFERENCES doctors(id)` | References `doctors(id)` |
| `patient_id` | `BIGINT` | `NOT NULL, FOREIGN KEY REFERENCES patients(id)` | References `patients(id)` |
| `appointment_time` | `DATETIME` | `NOT NULL` | Scheduled date and time of appointment |
| `status` | `INT` | `NOT NULL DEFAULT 0` | `0` = Scheduled, `1` = Completed, `2` = Cancelled |

---

## 2. NoSQL Database Design (MongoDB)

Prescriptions are stored in MongoDB under the `prescriptions` collection:

```json
{
  "_id": "ObjectId('6650a1f2e4b0c12a34567890')",
  "patientName": "Aarav Sharma",
  "appointmentId": 101,
  "medication": "Paracetamol 500mg",
  "dosage": "1 tablet twice daily after meals for 5 days",
  "doctorNotes": "Stay hydrated and rest."
}
```
