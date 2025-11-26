package com.example.Hospital_System.controller;

import com.example.Hospital_System.dto.request.PrescriptionRequestDto;
import com.example.Hospital_System.dto.response.PrescriptionResponseDto;
import com.example.Hospital_System.service.PrescriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/prescription")
@RequiredArgsConstructor
@Slf4j
public class PrescriptionController {
    private final PrescriptionService prescriptionService;

    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/doctor/{doctorId}")
    public ResponseEntity<PrescriptionResponseDto> createPrescription(
            @PathVariable Long doctorId,
            @RequestBody PrescriptionRequestDto dto) {
        log.info("Doctor {} creating prescription", doctorId);
        return ResponseEntity.ok(prescriptionService.createPrescription(doctorId, dto));
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @PutMapping("/{prescriptionId}/doctor/{doctorId}")
    public ResponseEntity<PrescriptionResponseDto> updatePrescription(
            @PathVariable Long prescriptionId,
            @PathVariable Long doctorId,
            @RequestBody PrescriptionRequestDto dto) {
        log.info("Doctor {} updating prescription {}", doctorId, prescriptionId);
        return ResponseEntity.ok(prescriptionService.updatePrescription(doctorId, prescriptionId, dto));
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @DeleteMapping("/{prescriptionId}/doctor/{doctorId}")
    public ResponseEntity<Void> deletePrescription(
            @PathVariable Long prescriptionId,
            @PathVariable Long doctorId) {
        log.info("Doctor {} deleting prescription {}", doctorId, prescriptionId);
        prescriptionService.deletePrescription(doctorId, prescriptionId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<PrescriptionResponseDto>> getDoctorPrescriptions(@PathVariable Long doctorId) {
        log.info("Fetching prescriptions created by doctor {}", doctorId);
        return ResponseEntity.ok(prescriptionService.getDoctorPrescriptions(doctorId));
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<PrescriptionResponseDto>> getPatientPrescriptions(@PathVariable Long patientId) {
        log.info("Fetching prescriptions for patient {}", patientId);
        return ResponseEntity.ok(prescriptionService.getPatientPrescriptions(patientId));
    }
}
