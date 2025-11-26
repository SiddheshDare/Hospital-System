package com.example.Hospital_System.dto.request;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FollowUpNotesRequestDto {
    private Long doctorId;
    private Long appointmentId;
    private String notes;
}
