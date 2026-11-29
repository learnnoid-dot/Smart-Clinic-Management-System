package com.project.back_end.controllers;

import com.project.back_end.models.Appointment;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.TokenService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public AppointmentController(AppointmentService appointmentService,
                                 AppointmentRepository appointmentRepository,
                                 TokenService tokenService) {
        this.appointmentService = appointmentService;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    @PostMapping("/{token}")
    public ResponseEntity<Map<String, Object>> bookAppointment(
            @PathVariable String token,
            @Valid @RequestBody Appointment appointment) {

        Map<String, Object> response = new HashMap<>();
        if (!tokenService.validateToken(token)) {
            response.put("message", "Unauthorized: Invalid or expired token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        int status = appointmentService.bookAppointment(appointment);
        if (status == 1) {
            response.put("message", "Appointment booked successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else if (status == -1) {
            response.put("message", "Time slot is already booked");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } else {
            response.put("message", "Invalid doctor or patient details");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/{doctorId}/{date}/{patientName}/{token}")
    public ResponseEntity<Map<String, Object>> getAppointmentsForDoctor(
            @PathVariable Long doctorId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PathVariable String patientName,
            @PathVariable String token) {

        Map<String, Object> response = new HashMap<>();
        if (!tokenService.validateToken(token)) {
            response.put("message", "Unauthorized: Invalid or expired token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        return ResponseEntity.ok(appointmentService.getAppointmentsForDoctorOnDate(doctorId, date, patientName));
    }

    @GetMapping("/patient/{patientId}/{token}")
    public ResponseEntity<Map<String, Object>> getPatientAppointments(
            @PathVariable Long patientId,
            @PathVariable String token) {

        Map<String, Object> response = new HashMap<>();
        if (!tokenService.validateToken(token)) {
            response.put("message", "Unauthorized: Invalid or expired token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        List<Appointment> appointments = appointmentRepository.findByPatientId(patientId);
        response.put("appointments", appointments);
        return ResponseEntity.ok(response);
    }
}
