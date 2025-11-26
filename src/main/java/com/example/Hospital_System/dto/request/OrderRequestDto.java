package com.example.Hospital_System.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDto {
        @NotNull
        private Long pharmacyId;
        private Map<Long, Integer> medicineQuantities;
}

