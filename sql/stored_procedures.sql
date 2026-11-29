USE cms;

DELIMITER $$

-- 1. GetDailyAppointmentReportByDoctor
CREATE PROCEDURE GetDailyAppointmentReportByDoctor(IN report_date DATE)
BEGIN
    SELECT
        d.id AS doctor_id,
        d.name AS doctor_name,
        d.specialty,
        COUNT(a.id) AS total_appointments,
        SUM(CASE WHEN a.status = 0 THEN 1 ELSE 0 END) AS scheduled_count,
        SUM(CASE WHEN a.status = 1 THEN 1 ELSE 0 END) AS completed_count,
        SUM(CASE WHEN a.status = 2 THEN 1 ELSE 0 END) AS cancelled_count
    FROM doctors d
    LEFT JOIN appointments a
        ON d.id = a.doctor_id
        AND DATE(a.appointment_time) = report_date
    GROUP BY d.id, d.name, d.specialty
    ORDER BY total_appointments DESC;
END$$

-- 2. GetDoctorWithMostPatientsByMonth
CREATE PROCEDURE GetDoctorWithMostPatientsByMonth(IN target_year INT, IN target_month INT)
BEGIN
    SELECT
        d.id AS doctor_id,
        d.name AS doctor_name,
        d.specialty,
        COUNT(DISTINCT a.patient_id) AS unique_patients,
        COUNT(a.id) AS total_appointments
    FROM doctors d
    INNER JOIN appointments a ON d.id = a.doctor_id
    WHERE YEAR(a.appointment_time) = target_year
      AND MONTH(a.appointment_time) = target_month
    GROUP BY d.id, d.name, d.specialty
    ORDER BY unique_patients DESC, total_appointments DESC
    LIMIT 1;
END$$

-- 3. GetDoctorWithMostPatientsByYear
CREATE PROCEDURE GetDoctorWithMostPatientsByYear(IN target_year INT)
BEGIN
    SELECT
        d.id AS doctor_id,
        d.name AS doctor_name,
        d.specialty,
        COUNT(DISTINCT a.patient_id) AS unique_patients,
        COUNT(a.id) AS total_appointments
    FROM doctors d
    INNER JOIN appointments a ON d.id = a.doctor_id
    WHERE YEAR(a.appointment_time) = target_year
    GROUP BY d.id, d.name, d.specialty
    ORDER BY unique_patients DESC, total_appointments DESC
    LIMIT 1;
END$$

DELIMITER ;
