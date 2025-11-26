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
public class DoctorScheduleDto {
    private Long doctorId;
    private String doctorName;
    private List<LocalDateTime> availableTimes;
}