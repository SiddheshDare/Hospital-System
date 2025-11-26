package com.example.Hospital_System.controller;

import com.example.Hospital_System.dto.request.AppointmentRequestDto;
import com.example.Hospital_System.dto.response.AppointmentResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.UserRepository;
import com.example.Hospital_System.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
@Slf4j
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final UserRepository userRepository;

    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping
    public ResponseEntity<AppointmentResponseDto> createAppointment(
            @Valid @RequestBody AppointmentRequestDto dto,
            Principal principal
    ) {
        String email = principal.getName();
        User currentUser = Optional.ofNullable(userRepository.findByEmail(email))
                .flatMap(opt -> opt)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient not found with email: " + email)
                );
        Long patientId = currentUser.getUserId();

        log.info("POST /appointments - patientId={}, doctorId={}, time={}, duration={}",
                patientId, dto.getDoctorId(), dto.getAppointmentTime(),
                dto.getDuration());

        AppointmentResponseDto response =
                appointmentService.createAppointment(dto, patientId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping
    public ResponseEntity<List<AppointmentResponseDto>> getAppointmentsByDoctor(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime end
    ) {
        log.info("GET /appointments - doctorId={}, start={}, end={}",
                doctorId, start, end);

        List<AppointmentResponseDto> list =
                appointmentService.getAppointmentsByDoctor(doctorId, start, end);

        return ResponseEntity.ok(list);
    }

    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR')")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponseDto> cancelAppointment(
            @PathVariable("id") Long appointmentId
    ) {
        log.info("PATCH /appointments/{}/cancel", appointmentId);
        AppointmentResponseDto response =
                appointmentService.cancelAppointment(appointmentId);
        return ResponseEntity.ok(response);
    }
}