package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.request.AppointmentRequestDto;
import com.example.Hospital_System.dto.response.AppointmentResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.AppointmentMapper;
import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.AppointmentStatus;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.AppointmentRepository;
import com.example.Hospital_System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    private boolean overlaps(LocalDateTime startNew,
                             LocalDateTime endNew,
                             Appointment existing) {
        LocalDateTime s = existing.getAppointmentTime();
        double d = existing.getDuration() != null
                ? existing.getDuration() : 0;
        LocalDateTime e = s.plusMinutes((long)(d * 60));
        return startNew.isBefore(e) && s.isBefore(endNew);
    }

    private void autoCompleteIfPast(Appointment appt) {
        if (appt.getStatus() == AppointmentStatus.CONFIRMED &&
                appt.getAppointmentTime().isBefore(LocalDateTime.now())) {
            appt.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepository.save(appt);
            log.info("Appointment {} auto-marked COMPLETED",
                    appt.getAppointmentId());
        }
    }

    @Transactional
    public AppointmentResponseDto createAppointment(
            AppointmentRequestDto dto,
            Long patientId
    ) {
        log.info("Booking appointment for patient {} with doctor {} at {} ({}h)",
                patientId,
                dto.getDoctorId(),
                dto.getAppointmentTime(),
                dto.getDuration());

        User doctor = userRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with id: " + dto.getDoctorId()));
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with id: " + patientId));

        LocalDateTime startNew = dto.getAppointmentTime();
        LocalDateTime endNew   = startNew.plusMinutes(
                (long)(dto.getDuration() * 60));

        boolean doctorSafe = appointmentRepository
                .findByDoctorUserId(doctor.getUserId())
                .stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .noneMatch(a -> overlaps(startNew, endNew, a));

        boolean patientSafe = appointmentRepository
                .findByPatientUserId(patient.getUserId())
                .stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .noneMatch(a -> overlaps(startNew, endNew, a));

        Appointment appt = AppointmentMapper.toEntity(dto, doctor, patient);
        appt.setStatus(doctorSafe && patientSafe
                ? AppointmentStatus.CONFIRMED
                : AppointmentStatus.CANCELLED);

        Appointment saved = appointmentRepository.save(appt);
        log.info("Appointment {} saved with status {}",
                saved.getAppointmentId(),
                saved.getStatus());

        return AppointmentMapper.toResponseDto(saved);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAppointmentsByDoctor(
            Long doctorId,
            LocalDateTime start,
            LocalDateTime end
    ) {
        log.info("Fetching appointments for doctor {} between {} and {}",
                doctorId, start, end);

        List<Appointment> list = appointmentRepository
                .findByDoctorUserIdAndAppointmentTimeBetween(
                        doctorId, start, end);

        list.forEach(this::autoCompleteIfPast);

        return list.stream()
                .map(AppointmentMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public AppointmentResponseDto cancelAppointment(Long appointmentId) {
        log.info("Cancelling appointment id={}", appointmentId);

        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Appointment not found with id: " + appointmentId));

        autoCompleteIfPast(appt);

        if (appt.getStatus() == AppointmentStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment is already cancelled"
            );
        }
        if (appt.getStatus() == AppointmentStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot cancel a completed appointment"
            );
        }

        appt.setStatus(AppointmentStatus.CANCELLED);
        Appointment saved = appointmentRepository.save(appt);
        log.info("Appointment {} marked CANCELLED", appointmentId);
        return AppointmentMapper.toResponseDto(saved);
    }
}