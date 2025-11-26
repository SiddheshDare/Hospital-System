package com.example.Hospital_System.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MedicineResponseDto {
    private long medicineId;
    private String name;
    private String description;
    private double price;
    private int stock;
}

