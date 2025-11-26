package com.example.Hospital_System.mapper;

import com.example.Hospital_System.dto.request.AppointmentRequestDto;
import com.example.Hospital_System.dto.response.AppointmentResponseDto;
import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.AppointmentStatus;
import com.example.Hospital_System.model.User;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {
    public static Appointment toEntity(AppointmentRequestDto dto, User doctor, User patient) {
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setDuration((double)dto.getDuration());
        appointment.setNotes(dto.getNotes());
        appointment.setStatus(AppointmentStatus.PENDING);
        return appointment;
    }

    public static AppointmentResponseDto toResponseDto(Appointment appointment) {
        return new AppointmentResponseDto(
                appointment.getAppointmentId(),
                appointment.getDoctor().getUserId(),
                appointment.getDoctor().getName(),
                appointment.getPatient().getUserId(),
                appointment.getAppointmentTime(),
                appointment.getDuration(),
                appointment.getNotes(),
                appointment.getStatus()
        );
    }
}
