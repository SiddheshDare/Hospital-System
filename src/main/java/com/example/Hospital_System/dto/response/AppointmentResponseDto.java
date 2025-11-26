package com.example.Hospital_System.dto.response;

import com.example.Hospital_System.model.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointmentResponseDto {
    private Long id;
    private Long doctorId;
    private String doctorName;
    private Long patientId;
    private LocalDateTime appointmentTime;
    private double duration;
    private String notes;
    private AppointmentStatus status;
}