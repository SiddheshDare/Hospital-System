package com.example.Hospital_System.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentRequestDto {
    @NotNull
    private Long doctorId;
    @NotNull
    @Future
    private LocalDateTime appointmentTime;
    @Positive
    private double duration;
    private String notes;
}
