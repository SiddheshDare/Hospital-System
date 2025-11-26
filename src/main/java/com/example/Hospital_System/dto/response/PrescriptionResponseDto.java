package com.example.Hospital_System.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrescriptionResponseDto {
    private Long prescriptionId;
    private LocalDateTime createdAt;
    private String notes;
    private Long doctorId;
    private String doctorName;
    private List<PrescriptionMedicineResponseDto> medicines;

}
