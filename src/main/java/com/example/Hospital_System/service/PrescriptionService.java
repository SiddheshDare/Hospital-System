package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.request.PrescriptionRequestDto;
import com.example.Hospital_System.dto.response.PrescriptionResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.PrescriptionMapper;
import com.example.Hospital_System.model.Prescription;
import com.example.Hospital_System.model.PrescriptionMedicine;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.MedicineRepository;
import com.example.Hospital_System.repository.PrescriptionRepository;
import com.example.Hospital_System.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;

    @Transactional
    public PrescriptionResponseDto createPrescription(Long doctorId, PrescriptionRequestDto dto) {
        log.info("Doctor {} is creating a prescription for patient {}", doctorId, dto.getPatientId());

        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));
        User patient = userRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + dto.getPatientId()));

        Prescription prescription = new Prescription();
        prescription.setDoctor(doctor);
        prescription.setPatient(patient);
        prescription.setNotes(dto.getNotes());

        List<PrescriptionMedicine> pmList = dto.getMedicines().stream().map(m -> {
            PrescriptionMedicine pm = new PrescriptionMedicine();
            pm.setPrescription(prescription);
            pm.setMedicine(medicineRepository.findById(m.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Medicine not found with id: " + m.getMedicineId())));
            pm.setDosage(m.getDosage());
            pm.setInstructions(m.getInstructions());
            return pm;
        }).collect(Collectors.toList());

        prescription.setPrescriptionMedicines(pmList);

        Prescription saved = prescriptionRepository.save(prescription);
        log.info("Prescription {} created successfully", saved.getPrescriptionId());

        return PrescriptionMapper.toResponseDto(saved);
    }

    public List<PrescriptionResponseDto> getPatientPrescriptions(Long patientId) {
        log.info("Fetching prescriptions for patient {}", patientId);

        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        List<Prescription> prescriptions = prescriptionRepository.findByPatient(patient);

        return prescriptions.stream()
                .map(PrescriptionMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<PrescriptionResponseDto> getDoctorPrescriptions(Long doctorId) {
        log.info("Fetching prescriptions created by doctor {}", doctorId);

        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        List<Prescription> prescriptions = prescriptionRepository.findByDoctor(doctor);

        return prescriptions.stream()
                .map(PrescriptionMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public PrescriptionResponseDto updatePrescription(Long doctorId, Long prescriptionId, PrescriptionRequestDto dto) {
        log.info("Doctor {} updating prescription {}", doctorId, prescriptionId);

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + prescriptionId));

        if (!prescription.getDoctor().getUserId().equals(doctorId)) {
            log.error("Doctor {} not authorized to update prescription {}", doctorId, prescriptionId);
            throw new IllegalStateException("Not authorized to update this prescription");
        }

        prescription.setNotes(dto.getNotes());

        prescription.getPrescriptionMedicines().clear();
        List<PrescriptionMedicine> updatedMedicines = dto.getMedicines().stream().map(m -> {
            PrescriptionMedicine pm = new PrescriptionMedicine();
            pm.setPrescription(prescription);
            pm.setMedicine(medicineRepository.findById(m.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Medicine not found with id: " + m.getMedicineId())));
            pm.setDosage(m.getDosage());
            pm.setInstructions(m.getInstructions());
            return pm;
        }).collect(Collectors.toList());

        prescription.setPrescriptionMedicines(updatedMedicines);

        Prescription saved = prescriptionRepository.save(prescription);
        log.info("Prescription {} updated successfully", saved.getPrescriptionId());

        return PrescriptionMapper.toResponseDto(saved);
    }

    @Transactional
    public void deletePrescription(Long doctorId, Long prescriptionId) {
        log.info("Doctor {} deleting prescription {}", doctorId, prescriptionId);

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + prescriptionId));

        if (!prescription.getDoctor().getUserId().equals(doctorId)) {
            log.error("Doctor {} not authorized to delete prescription {}", doctorId, prescriptionId);
            throw new IllegalStateException("Not authorized to delete this prescription");
        }

        prescriptionRepository.delete(prescription);
        log.info("Prescription {} deleted successfully", prescriptionId);
    }
}