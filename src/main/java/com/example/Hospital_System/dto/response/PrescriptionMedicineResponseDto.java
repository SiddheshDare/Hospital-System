package com.example.Hospital_System.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrescriptionMedicineResponseDto {
    private Long medicineId;
    private String medicineName;
    private String dosage;
    private String instructions;

}
