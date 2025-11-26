package com.example.Hospital_System.mapper;

import com.example.Hospital_System.dto.request.*;
import com.example.Hospital_System.dto.response.*;
import com.example.Hospital_System.model.*;

public class DoctorMapper {

    public static DoctorPatientResponseDto toPatientResponse(User patient) {
        return DoctorPatientResponseDto.builder()
                .id(patient.getUserId())
                .name(patient.getName())
                .email(patient.getEmail())
                .build();
    }

    public static DoctorAppointmentResponseDto toAppointmentResponse(Appointment appointment) {
        return DoctorAppointmentResponseDto.builder()
                .id(appointment.getAppointmentId())
                .appointmentTime(appointment.getAppointmentTime())
                .status(appointment.getStatus().name())
                .notes(appointment.getNotes())
                .patientId(appointment.getPatient().getUserId())
                .patientName(appointment.getPatient().getName())
                .build();
    }
}
