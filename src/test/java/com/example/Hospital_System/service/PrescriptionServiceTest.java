package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.request.PrescriptionRequestDto;
import com.example.Hospital_System.dto.response.PrescriptionMedicineResponseDto;
import com.example.Hospital_System.dto.response.PrescriptionResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.model.Medicine;
import com.example.Hospital_System.model.Prescription;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.MedicineRepository;
import com.example.Hospital_System.repository.PrescriptionRepository;
import com.example.Hospital_System.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PrescriptionServiceTest {
    @Mock
    private PrescriptionRepository prescriptionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MedicineRepository medicineRepository;
    @InjectMocks
    private PrescriptionService service;

    private User doctor;
    private User patient;
    private PrescriptionMedicineResponseDto medDto;
    private PrescriptionRequestDto prescriptionRequest;

    @BeforeEach
    void setup() {
        doctor = new User();
        doctor.setUserId(1L);
        doctor.setName("Dr. Smith");

        patient = new User();
        patient.setUserId(2L);
        patient.setName("Patient John");

        medDto = new PrescriptionMedicineResponseDto();
        medDto.setMedicineId(10L);
        medDto.setDosage("2x daily");
        medDto.setInstructions("After meals");

        prescriptionRequest = new PrescriptionRequestDto();
        prescriptionRequest.setPatientId(patient.getUserId());
        prescriptionRequest.setNotes("Take care");
        prescriptionRequest.setMedicines(List.of(medDto));
    }

    @Test
    void testCreatePrescription_HappyPath() {
        Medicine medicine = new Medicine();
        medicine.setMedicineId(10L);

        when(userRepository.findById(doctor.getUserId())).thenReturn(Optional.of(doctor));
        when(userRepository.findById(patient.getUserId())).thenReturn(Optional.of(patient));
        when(medicineRepository.findById(10L)).thenReturn(Optional.of(medicine));

        Prescription savedPrescription = new Prescription();
        savedPrescription.setPrescriptionId(100L);
        savedPrescription.setDoctor(doctor);
        savedPrescription.setPatient(patient);
        savedPrescription.setNotes(prescriptionRequest.getNotes());
        when(prescriptionRepository.save(any(Prescription.class))).thenReturn(savedPrescription);

        PrescriptionResponseDto result = service.createPrescription(doctor.getUserId(), prescriptionRequest);

        assertEquals(100L, result.getPrescriptionId());
        verify(prescriptionRepository, times(1)).save(any(Prescription.class));
    }

    @Test
    void testCreatePrescription_DoctorNotFound() {
        when(userRepository.findById(doctor.getUserId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.createPrescription(doctor.getUserId(), prescriptionRequest));
    }

    @Test
    void testGetPatientPrescriptions_HappyPath() {
        Prescription prescription = new Prescription();
        prescription.setPrescriptionId(101L);
        prescription.setDoctor(doctor);
        prescription.setPrescriptionMedicines(new ArrayList<>());

        when(userRepository.findById(patient.getUserId())).thenReturn(Optional.of(patient));
        when(prescriptionRepository.findByPatient(patient)).thenReturn(List.of(prescription));

        List<PrescriptionResponseDto> results = service.getPatientPrescriptions(patient.getUserId());

        assertEquals(1, results.size());
        assertEquals(101L, results.get(0).getPrescriptionId());
    }


    @Test
    void testGetDoctorPrescriptions_HappyPath() {
        Prescription prescription = new Prescription();
        prescription.setPrescriptionId(102L);
        prescription.setDoctor(doctor);
        prescription.setPrescriptionMedicines(new ArrayList<>());

        when(userRepository.findById(doctor.getUserId())).thenReturn(Optional.of(doctor));
        when(prescriptionRepository.findByDoctor(doctor)).thenReturn(List.of(prescription));

        List<PrescriptionResponseDto> results = service.getDoctorPrescriptions(doctor.getUserId());

        assertEquals(1, results.size());
        assertEquals(102L, results.get(0).getPrescriptionId());
    }

    @Test
    void testUpdatePrescription_HappyPath() {
        Medicine medicine = new Medicine();
        medicine.setMedicineId(10L);

        Prescription prescription = new Prescription();
        prescription.setPrescriptionId(200L);
        prescription.setDoctor(doctor);
        prescription.setPrescriptionMedicines(new ArrayList<>());

        when(prescriptionRepository.findById(200L)).thenReturn(Optional.of(prescription));
        when(medicineRepository.findById(10L)).thenReturn(Optional.of(medicine));
        when(prescriptionRepository.save(any(Prescription.class))).thenReturn(prescription);

        PrescriptionResponseDto result = service.updatePrescription(doctor.getUserId(), 200L, prescriptionRequest);

        assertEquals(200L, result.getPrescriptionId());
        verify(prescriptionRepository, times(1)).save(any(Prescription.class));
    }

    @Test
    void testUpdatePrescription_Unauthorized() {
        User anotherDoctor = new User();
        anotherDoctor.setUserId(99L);

        Prescription prescription = new Prescription();
        prescription.setPrescriptionId(201L);
        prescription.setDoctor(anotherDoctor);

        when(prescriptionRepository.findById(201L)).thenReturn(Optional.of(prescription));

        assertThrows(IllegalStateException.class,
                () -> service.updatePrescription(doctor.getUserId(), 201L, prescriptionRequest));
    }

    @Test
    void testDeletePrescription_HappyPath() {
        Prescription prescription = new Prescription();
        prescription.setPrescriptionId(300L);
        prescription.setDoctor(doctor);

        when(prescriptionRepository.findById(300L)).thenReturn(Optional.of(prescription));

        service.deletePrescription(doctor.getUserId(), 300L);

        verify(prescriptionRepository, times(1)).delete(prescription);
    }

    @Test
    void testDeletePrescription_Unauthorized() {
        User anotherDoctor = new User();
        anotherDoctor.setUserId(99L);

        Prescription prescription = new Prescription();
        prescription.setPrescriptionId(301L);
        prescription.setDoctor(anotherDoctor);

        when(prescriptionRepository.findById(301L)).thenReturn(Optional.of(prescription));

        assertThrows(IllegalStateException.class,
                () -> service.deletePrescription(doctor.getUserId(), 301L));
    }
}
