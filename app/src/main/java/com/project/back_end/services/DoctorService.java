package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    public List<String> getDoctorAvailability(Long doctorId, LocalDate date) {
        Optional<Doctor> doctorOpt = doctorRepository.findById(doctorId);
        if (doctorOpt.isEmpty()) {
            return List.of();
        }

        Doctor doctor = doctorOpt.get();
        List<String> allSlots = doctor.getAvailableTimes() != null
                ? new ArrayList<>(doctor.getAvailableTimes())
                : new ArrayList<>();

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        List<Appointment> bookedAppointments =
                appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctorId, startOfDay, endOfDay);

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        Set<String> bookedStartTimes = bookedAppointments.stream()
                .filter(appt -> appt.getStatus() != 2)
                .map(appt -> appt.getAppointmentTime().toLocalTime().format(timeFormatter))
                .collect(Collectors.toSet());

        return allSlots.stream()
                .filter(slot -> {
                    String slotStart = slot.contains("-") ? slot.split("-")[0].trim() : slot.trim();
                    return !bookedStartTimes.contains(slotStart);
                })
                .collect(Collectors.toList());
    }

    public ResponseEntity<Map<String, Object>> validateDoctorLogin(Login login) {
        Map<String, Object> response = new HashMap<>();
        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(login.getEmail());

        if (doctorOpt.isEmpty()) {
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Doctor doctor = doctorOpt.get();
        if (!doctor.getPassword().equals(login.getPassword())) {
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        String token = tokenService.generateToken(doctor.getEmail());
        response.put("message", "Login successful");
        response.put("token", token);
        response.put("doctorId", doctor.getId());
        response.put("name", doctor.getName());
        return ResponseEntity.ok(response);
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public List<Doctor> filterDoctorsBySpecialtyAndTime(String specialty, String timeSlot) {
        List<Doctor> doctors = doctorRepository.findBySpecialtyIgnoreCase(specialty);
        if (timeSlot == null || timeSlot.isBlank()) {
            return doctors;
        }
        return doctors.stream()
                .filter(d -> d.getAvailableTimes() != null &&
                        d.getAvailableTimes().stream().anyMatch(slot -> slot.contains(timeSlot)))
                .collect(Collectors.toList());
    }
}
