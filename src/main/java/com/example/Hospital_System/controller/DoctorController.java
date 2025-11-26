package com.example.Hospital_System.controller;

import com.example.Hospital_System.dto.UserResponseDto;
import com.example.Hospital_System.dto.request.FollowUpNotesRequestDto;
import com.example.Hospital_System.dto.response.PrescriptionResponseDto;
import com.example.Hospital_System.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping("/{doctorId}/patients")
    public ResponseEntity<List<UserResponseDto>> getMyPatients(@PathVariable Long doctorId) {
        return ResponseEntity.ok(doctorService.getMyPatients(doctorId));
    }

    @GetMapping("/{doctorId}/patients/{patientId}/history")
    public ResponseEntity<List<PrescriptionResponseDto>> getPatientHistory(
            @PathVariable Long doctorId,
            @PathVariable Long patientId
    ) {
        return ResponseEntity.ok(doctorService.getPatientHistory(doctorId, patientId));
    }

    @PostMapping("/appointments/follow-up")
    public ResponseEntity<String> addFollowUpNotes(@RequestBody FollowUpNotesRequestDto request) {
        doctorService.addFollowUpNotes(request.getDoctorId(), request.getAppointmentId(), request.getNotes());
        return ResponseEntity.ok("Follow-up notes added successfully");
    }

}
