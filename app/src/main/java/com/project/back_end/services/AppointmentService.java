package com.project.back_end.services;

import com.project.back_end.models.Appointment;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @Transactional
    public int bookAppointment(Appointment appointment) {
        if (appointment == null || appointment.getDoctor() == null || appointment.getPatient() == null) {
            return 0;
        }

        Long doctorId = appointment.getDoctor().getId();
        Long patientId = appointment.getPatient().getId();

        if (!doctorRepository.existsById(doctorId) || !patientRepository.existsById(patientId)) {
            return 0;
        }

        LocalDateTime requestedTime = appointment.getAppointmentTime();
        List<Appointment> existing = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(
                doctorId,
                requestedTime.minusMinutes(29),
                requestedTime.plusMinutes(29)
        );

        boolean conflict = existing.stream().anyMatch(a -> a.getStatus() != 2);
        if (conflict) {
            return -1;
        }

        appointment.setStatus(0);
        appointmentRepository.save(appointment);
        return 1;
    }

    public Map<String, Object> getAppointmentsForDoctorOnDate(Long doctorId, LocalDate date, String patientName) {
        Map<String, Object> result = new HashMap<>();
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        List<Appointment> appointments;
        if (patientName != null && !patientName.isBlank() && !"null".equalsIgnoreCase(patientName)) {
            appointments = appointmentRepository
                    .findByDoctorIdAndPatientNameContainingIgnoreCaseAndAppointmentTimeBetween(
                            doctorId, patientName, startOfDay, endOfDay);
        } else {
            appointments = appointmentRepository
                    .findByDoctorIdAndAppointmentTimeBetween(doctorId, startOfDay, endOfDay);
        }

        result.put("appointments", appointments);
        result.put("count", appointments.size());
        return result;
    }
}
