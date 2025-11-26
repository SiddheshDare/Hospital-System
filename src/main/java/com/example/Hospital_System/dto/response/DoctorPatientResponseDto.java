package com.example.Hospital_System.dto.response;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DoctorPatientResponseDto {
    private Long id;
    private String name;
    private String email;
}