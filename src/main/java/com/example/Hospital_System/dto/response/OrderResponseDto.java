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
public class OrderResponseDto {
    private Long orderId;
    private Double totalAmount;
    private String status;
    private LocalDateTime createdAt;

    private Long pharmacyId;
    private String pharmacyName;

    private List<String> medicineNames;
}
