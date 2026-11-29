# User Stories — Smart Clinic Management System

## Admin User Stories

1. **Manage Doctors**
   - **As an** Admin,
   - **I want to** add, update, view, and remove doctor profiles in the system,
   - **So that** the clinic's doctor directory stays accurate and up to date.
   - **Acceptance Criteria:**
     - Admin can submit a form with doctor details (name, specialty, email, phone, password, available time slots).
     - System validates unique email and required fields before saving to the database.
     - Admin can delete or deactivate a doctor profile.

2. **View System Reports**
   - **As an** Admin,
   - **I want to** run analytical reports on daily appointments and top-performing doctors by month/year,
   - **So that** I can monitor clinic utilization and make informed staffing decisions.
   - **Acceptance Criteria:**
     - Stored procedures (`GetDailyAppointmentReportByDoctor`, `GetDoctorWithMostPatientsByMonth`, `GetDoctorWithMostPatientsByYear`) return accurate metrics.

3. **Portal Authentication**
   - **As an** Admin,
   - **I want to** securely log in to the Admin Portal using my credentials,
   - **So that** unauthorized users cannot modify system configurations or doctor records.

---

## Doctor User Stories

1. **Doctor Login**
   - **As a** Doctor,
   - **I want to** log in to the Doctor Portal with my email and password,
   - **So that** I can access my personalized schedule and patient records.
   - **Acceptance Criteria:**
     - Valid credentials return a signed JWT token for authenticated API calls.
     - Invalid credentials return an appropriate HTTP 401/400 error response.

2. **View Scheduled Appointments**
   - **As a** Doctor,
   - **I want to** view a list of all my booked patient appointments filtered by date or patient name,
   - **So that** I can prepare for consultations efficiently.
   - **Acceptance Criteria:**
     - Appointments display patient name, contact details, appointment date/time, and status.

3. **Create Patient Prescriptions**
   - **As a** Doctor,
   - **I want to** issue digital prescriptions linked to a patient's appointment,
   - **So that** patients have clear medication, dosage, and follow-up instructions.
   - **Acceptance Criteria:**
     - Prescription endpoint validates JWT token and request payload before storing the prescription document in MongoDB.

4. **Manage Availability**
   - **As a** Doctor,
   - **I want to** define and update my available consultation time slots,
   - **So that** patients only book appointments when I am available.

---

## Patient User Stories

1. **Patient Registration & Login**
   - **As a** Patient,
   - **I want to** register an account and log in to the Patient Portal,
   - **So that** I can manage my healthcare appointments online.
   - **Acceptance Criteria:**
     - Unique email and phone validation during signup.
     - JWT token issued upon successful login.

2. **Search Doctors & Check Availability**
   - **As a** Patient,
   - **I want to** search for doctors by name, specialty, and available time slots,
   - **So that** I can find a suitable specialist at a convenient time.
   - **Acceptance Criteria:**
     - Dynamic search filters return matching doctors and open slots for a selected date.

3. **Book & View Appointments**
   - **As a** Patient,
   - **I want to** book an appointment with a chosen doctor and view my upcoming/past appointments,
   - **So that** I can keep track of my clinic visits.
   - **Acceptance Criteria:**
     - Booking prevents double-booking of an already reserved slot.
     - Patient dashboard lists all booked appointments with doctor details and status.

4. **View Prescriptions**
   - **As a** Patient,
   - **I want to** view prescriptions issued by my doctor after an appointment,
   - **So that** I can follow my prescribed treatment plan accurately.
