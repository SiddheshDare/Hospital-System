package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.request.AppointmentRequestDto;
import com.example.Hospital_System.dto.response.AppointmentResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.AppointmentStatus;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.AppointmentRepository;
import com.example.Hospital_System.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private User doctor;
    private User patient;

    @BeforeEach
    void setUp() {
        doctor = new User();
        doctor.setUserId(1L);
        doctor.setName("Dr");

        patient = new User();
        patient.setUserId(2L);
        patient.setName("Pt");
    }

    @Test
    void createAppointment_noOverlap_confirms() {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        var dto = new AppointmentRequestDto(1L, start, 1.0, "notes");

        when(userRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(userRepository.findById(2L)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findByDoctorUserId(1L))
                .thenReturn(Collections.emptyList());
        when(appointmentRepository.findByPatientUserId(2L))
                .thenReturn(Collections.emptyList());
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> {
                    Appointment a = invocation.getArgument(0, Appointment.class);
                    a.setAppointmentId(100L);
                    return a;
                });

        AppointmentResponseDto resp =
                appointmentService.createAppointment(dto, 2L);

        assertThat(resp.getId()).isEqualTo(100L);
        assertThat(resp.getStatus())
                .isEqualTo(AppointmentStatus.CONFIRMED);
        verify(appointmentRepository)
                .save(any(Appointment.class));
    }

    @Test
    void createAppointment_overlapDoctor_cancels() {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        var dto = new AppointmentRequestDto(1L, start, 1.0, null);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(doctor));
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(patient));

        Appointment existing = new Appointment();
        existing.setAppointmentId(50L);
        existing.setDoctor(doctor);
        existing.setPatient(patient);
        existing.setAppointmentTime(start.plusMinutes(30));
        existing.setDuration(1.0);
        existing.setStatus(AppointmentStatus.CONFIRMED);

        when(appointmentRepository.findByDoctorUserId(1L))
                .thenReturn(List.of(existing));
        when(appointmentRepository.findByPatientUserId(2L))
                .thenReturn(Collections.emptyList());
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> {
                    Appointment a = invocation
                            .getArgument(0, Appointment.class);
                    a.setAppointmentId(101L);
                    return a;
                });

        AppointmentResponseDto resp =
                appointmentService.createAppointment(dto, 2L);

        assertThat(resp.getStatus())
                .isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void createAppointment_missingDoctor_throws() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        var dto = new AppointmentRequestDto(
                1L,
                LocalDateTime.now().plusDays(1),
                1.0,
                null
        );

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService
                        .createAppointment(dto, 2L));
    }

    @Test
    void cancelAppointment_success() {
        Appointment existing = new Appointment();
        existing.setAppointmentId(200L);
        existing.setDoctor(doctor);
        existing.setPatient(patient);
        existing.setAppointmentTime(
                LocalDateTime.now().plusHours(1));
        existing.setDuration(1.0);            // ← ensure non-null duration
        existing.setStatus(AppointmentStatus.CONFIRMED);

        when(appointmentRepository.findById(200L))
                .thenReturn(Optional.of(existing));
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(inv ->
                        inv.getArgument(0, Appointment.class)
                );

        AppointmentResponseDto resp =
                appointmentService.cancelAppointment(200L);

        assertThat(resp.getStatus())
                .isEqualTo(AppointmentStatus.CANCELLED);
        verify(appointmentRepository).save(existing);
    }

    @Test
    void cancelAppointment_alreadyCancelled_throws() {
        Appointment existing = new Appointment();
        existing.setAppointmentId(400L);
        existing.setDoctor(doctor);
        existing.setPatient(patient);
        existing.setAppointmentTime(
                LocalDateTime.now().plusHours(1));
        existing.setDuration(1.0);            // ← ensure non-null duration
        existing.setStatus(AppointmentStatus.CANCELLED);

        when(appointmentRepository.findById(400L))
                .thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> appointmentService
                        .cancelAppointment(400L)
        );

        assertThat(ex.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void cancelAppointment_notFound_throws() {
        when(appointmentRepository.findById(300L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.cancelAppointment(300L));
    }

    @Test
    void createAppointment_overlapPatient_cancels() {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        var dto = new AppointmentRequestDto(
                1L, start, 2.0, null);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(doctor));
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(patient));
        when(appointmentRepository.findByDoctorUserId(1L))
                .thenReturn(Collections.emptyList());

        Appointment existing = new Appointment();
        existing.setAppointmentTime(start.plusHours(1));
        existing.setDuration(2.0);
        existing.setStatus(AppointmentStatus.CONFIRMED);
        when(appointmentRepository.findByPatientUserId(2L))
                .thenReturn(List.of(existing));

        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(inv ->
                        inv.getArgument(0, Appointment.class)
                );

        AppointmentResponseDto resp =
                appointmentService.createAppointment(dto, 2L);

        assertThat(resp.getStatus())
                .isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void createAppointment_missingPatient_throws() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(doctor));
        when(userRepository.findById(2L))
                .thenReturn(Optional.empty());

        var dto = new AppointmentRequestDto(
                1L, LocalDateTime.now().plusDays(1), 1.0, null
        );

        assertThrows(ResourceNotFoundException.class,
                () -> appointmentService.createAppointment(dto, 2L));
    }

    @Test
    void cancelAppointment_completed_throws() {
        Appointment existing = new Appointment();
        existing.setAppointmentId(300L);
        existing.setDoctor(doctor);
        existing.setPatient(patient);
        existing.setAppointmentTime(
                LocalDateTime.now().plusHours(1));
        existing.setDuration(1.0);            // ← ensure non-null duration
        existing.setStatus(AppointmentStatus.COMPLETED);

        when(appointmentRepository.findById(300L))
                .thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> appointmentService.cancelAppointment(300L)
        );
        assertThat(ex.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getAppointmentsByDoctor_autoCompletesPast() {
        LocalDateTime past   = LocalDateTime.now().minusHours(2);
        LocalDateTime future = LocalDateTime.now().plusHours(2);

        Appointment a1 = new Appointment();
        a1.setAppointmentId(600L);
        a1.setDoctor(doctor);
        a1.setPatient(patient);
        a1.setAppointmentTime(past);
        a1.setDuration(1.0);
        a1.setStatus(AppointmentStatus.CONFIRMED);

        Appointment a2 = new Appointment();
        a2.setAppointmentId(601L);
        a2.setDoctor(doctor);
        a2.setPatient(patient);
        a2.setAppointmentTime(future);
        a2.setDuration(1.0);
        a2.setStatus(AppointmentStatus.CONFIRMED);

        when(appointmentRepository
                .findByDoctorUserIdAndAppointmentTimeBetween(
                        eq(1L), any(), any()))
                .thenReturn(List.of(a1, a2));
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(inv -> inv.getArgument(0, Appointment.class));

        var dtos = appointmentService.getAppointmentsByDoctor(
                1L, past.minusHours(1), future.plusHours(1)
        );

        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getStatus())
                .isEqualTo(AppointmentStatus.COMPLETED);
        assertThat(dtos.get(1).getStatus())
                .isEqualTo(AppointmentStatus.CONFIRMED);
        verify(appointmentRepository).save(a1);
    }
}