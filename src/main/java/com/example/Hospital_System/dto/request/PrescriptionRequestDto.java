package com.example.Hospital_System.dto.request;

import com.example.Hospital_System.dto.response.PrescriptionMedicineResponseDto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionRequestDto {
    @NotNull
    private Long patientId;

    private String notes;

    private List<PrescriptionMedicineResponseDto> medicines;

}