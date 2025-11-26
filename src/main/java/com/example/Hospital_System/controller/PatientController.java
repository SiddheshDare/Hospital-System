package com.example.Hospital_System.controller;

import com.example.Hospital_System.dto.response.DoctorScheduleDto;
import com.example.Hospital_System.dto.response.MedicineResponseDto;
import com.example.Hospital_System.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATIENT')")
public class PatientController {

    private final PatientService patientService;
    @GetMapping("/doctors/schedules")
    public ResponseEntity<List<DoctorScheduleDto>> getAvailableDoctorSchedules() {
        List<DoctorScheduleDto> schedules = patientService.viewAvailableDoctorSchedules();
        return ResponseEntity.ok(schedules);
    }

    @GetMapping("/medicines")
    public ResponseEntity<List<MedicineResponseDto>> getAvailableMedicines() {
        List<MedicineResponseDto> medicines = patientService.viewAvailableMedicines();
        return ResponseEntity.ok(medicines);
    }
}
