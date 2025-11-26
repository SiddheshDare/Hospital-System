package com.example.Hospital_System.mapper;

import com.example.Hospital_System.dto.response.PrescriptionMedicineResponseDto;
import com.example.Hospital_System.dto.response.PrescriptionResponseDto;
import com.example.Hospital_System.model.Prescription;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PrescriptionMapper {
    public static PrescriptionResponseDto toResponseDto(Prescription prescription) {
        List<PrescriptionMedicineResponseDto> medicineDtos = Optional.ofNullable(prescription.getPrescriptionMedicines())
                .orElse(Collections.emptyList())
                .stream()
                .map(pm -> new PrescriptionMedicineResponseDto(
                        pm.getMedicine().getMedicineId(),
                        pm.getMedicine().getName(),
                        pm.getDosage(),
                        pm.getInstructions()
                ))
                .collect(Collectors.toList());

        return new PrescriptionResponseDto(
                prescription.getPrescriptionId(),
                prescription.getCreatedAt(),
                prescription.getNotes(),
                prescription.getDoctor().getUserId(),
                prescription.getDoctor().getName(),
                medicineDtos
        );
    }
}
