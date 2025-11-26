package com.example.Hospital_System.mapper;

import com.example.Hospital_System.dto.request.AppointmentRequestDto;
import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.AppointmentStatus;
import com.example.Hospital_System.model.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class AppointmentMapperTest {

    @Test
    void toEntity_mapsAllFields() {
        var doc = new User(); doc.setUserId(1L); doc.setName("Dr");
        var pat = new User(); pat.setUserId(2L); pat.setName("Pt");
        var ts = LocalDateTime.of(2025,1,1,9,0);
        var dto = new AppointmentRequestDto(1L, ts, 1.5, "xyz");

        var appt = AppointmentMapper.toEntity(dto, doc, pat);

        assertThat(appt.getDoctor()).isSameAs(doc);
        assertThat(appt.getPatient()).isSameAs(pat);
        assertThat(appt.getAppointmentTime()).isEqualTo(ts);
        assertThat(appt.getDuration()).isEqualTo(1.5);
        assertThat(appt.getNotes()).isEqualTo("xyz");
        assertThat(appt.getStatus())
                .isEqualTo(AppointmentStatus.PENDING);
    }

    @Test
    void toResponseDto_mapsAllFields() {
        var doc = new User(); doc.setUserId(1L); doc.setName("DrN");
        var pat = new User(); pat.setUserId(2L); pat.setName("PtN");
        var appt = new Appointment();
        appt.setAppointmentId(5L);
        appt.setDoctor(doc);
        appt.setPatient(pat);
        var ts = LocalDateTime.of(2025,1,1,9,0);
        appt.setAppointmentTime(ts);
        appt.setDuration(2.0);
        appt.setNotes("note");
        appt.setStatus(AppointmentStatus.CONFIRMED);

        var dto = AppointmentMapper.toResponseDto(appt);

        assertThat(dto.getId()).isEqualTo(5L);
        assertThat(dto.getDoctorId()).isEqualTo(1L);
        assertThat(dto.getDoctorName()).isEqualTo("DrN");
        assertThat(dto.getPatientId()).isEqualTo(2L);
        assertThat(dto.getAppointmentTime()).isEqualTo(ts);
        assertThat(dto.getDuration()).isEqualTo(2.0);
        assertThat(dto.getNotes()).isEqualTo("note");
        assertThat(dto.getStatus())
                .isEqualTo(AppointmentStatus.CONFIRMED);
    }
}