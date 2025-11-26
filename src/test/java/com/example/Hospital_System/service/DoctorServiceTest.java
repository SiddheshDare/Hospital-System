package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.UserResponseDto;
import com.example.Hospital_System.dto.response.PrescriptionResponseDto;
import com.example.Hospital_System.exception.BadRequestException;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.PrescriptionMapper;
import com.example.Hospital_System.mapper.UserMapper;
import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.Prescription;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.AppointmentRepository;
import com.example.Hospital_System.repository.PrescriptionRepository;
import com.example.Hospital_System.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DoctorService doctorService;

    private User doctor;
    private User patient;
    private Appointment appointment;
    private Prescription prescription;

    @BeforeEach
    void setUp() {
        doctor = new User();
        doctor.setUserId(1L);
        doctor.setName("Dr House");

        patient = new User();
        patient.setUserId(2L);
        patient.setName("John Doe");

        appointment = new Appointment();
        appointment.setAppointmentId(10L);
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);

        prescription = new Prescription();
        prescription.setPrescriptionId(100L);
        prescription.setDoctor(doctor);
        prescription.setPatient(patient);
        prescription.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void getMyPatients_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findByDoctor_UserId(1L))
                .thenReturn(List.of(appointment));

        List<UserResponseDto> patients = doctorService.getMyPatients(1L);

        assertThat(patients).hasSize(1);
        assertThat(patients.get(0).getId()).isEqualTo(2L);
    }

    @Test
    void getMyPatients_doctorNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> doctorService.getMyPatients(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getPatientHistory_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(userRepository.findById(2L)).thenReturn(Optional.of(patient));
        when(prescriptionRepository.findByDoctor(doctor))
                .thenReturn(List.of(prescription));

        List<PrescriptionResponseDto> history = doctorService.getPatientHistory(1L, 2L);

        assertThat(history).hasSize(1);
        assertThat(history.get(0).getPrescriptionId()).isEqualTo(100L);
    }

    @Test
    void getPatientHistory_doctorNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> doctorService.getPatientHistory(1L, 2L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getPatientHistory_patientNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> doctorService.getPatientHistory(1L, 2L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addFollowUpNotes_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        doctorService.addFollowUpNotes(1L, 10L, "Follow-up note");

        assertThat(appointment.getNotes()).isEqualTo("Follow-up note");
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void addFollowUpNotes_doctorNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> doctorService.addFollowUpNotes(1L, 10L, "note"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addFollowUpNotes_appointmentNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> doctorService.addFollowUpNotes(1L, 10L, "note"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addFollowUpNotes_wrongDoctor_throws() {
        User anotherDoctor = new User();
        anotherDoctor.setUserId(3L);
        appointment.setDoctor(anotherDoctor);

        when(userRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> doctorService.addFollowUpNotes(1L, 10L, "note"))
                .isInstanceOf(BadRequestException.class);
    }
}
