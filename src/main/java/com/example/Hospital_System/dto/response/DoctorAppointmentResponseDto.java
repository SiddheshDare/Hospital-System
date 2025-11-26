package com.example.Hospital_System.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DoctorAppointmentResponseDto {
    private Long id;
    private LocalDateTime appointmentTime;
    private String status;
    private String notes;
    private Long patientId;
    private String patientName;
}