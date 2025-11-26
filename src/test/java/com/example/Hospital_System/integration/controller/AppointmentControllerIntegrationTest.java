package com.example.Hospital_System.integration.controller;

import com.example.Hospital_System.dto.request.AppointmentRequestDto;
import com.example.Hospital_System.dto.response.AppointmentResponseDto;
import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.AppointmentStatus;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.AppointmentRepository;
import com.example.Hospital_System.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.show-sql=true"
        }
)
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class AppointmentControllerIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired UserRepository userRepository;
    @Autowired AppointmentRepository appointmentRepository;
    @Autowired ObjectMapper objectMapper;

    private User doctor, patient;

    @BeforeEach
    void setUp() {
        // CLEAN OUT ALL DATA so each test starts truly fresh
        appointmentRepository.deleteAll();
        userRepository.deleteAll();

        doctor = new User();
        doctor.setName("IntDoc");
        doctor.setEmail("intdoc@test");
        doctor.setPassword("pw");
        doctor.setRole(Role.DOCTOR);
        doctor = userRepository.save(doctor);

        patient = new User();
        patient.setName("IntPat");
        patient.setEmail("intpat@test");
        patient.setPassword("pw");
        patient.setRole(Role.PATIENT);
        patient = userRepository.save(patient);
    }

    @Test
    void createAndRetrieveAppointment_flow() throws Exception {
        LocalDateTime when = LocalDateTime.now().plusHours(1).withNano(0);
        var reqDto = new AppointmentRequestDto(
                doctor.getUserId(), when, 1.0, "int-test"
        );
        String body = objectMapper.writeValueAsString(reqDto);

        String respJson = mvc.perform(post("/appointments")
                        .with(user(patient.getEmail()).roles("PATIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.doctorId")
                        .value(doctor.getUserId()))
                .andExpect(jsonPath("$.patientId")
                        .value(patient.getUserId()))
                .andExpect(jsonPath("$.status")
                        .value("CONFIRMED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        AppointmentResponseDto created =
                objectMapper.readValue(respJson, AppointmentResponseDto.class);

        mvc.perform(get("/appointments")
                        .with(user(doctor.getEmail()).roles("DOCTOR"))
                        .param("doctorId", doctor.getUserId().toString())
                        .param("start", when.minusMinutes(1).toString())
                        .param("end", when.plusMinutes(1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id")
                        .value(created.getId()));
    }

    @Test
    void overlappingSecondAppointment_isCancelled() throws Exception {
        LocalDateTime when = LocalDateTime.now().plusHours(2).withNano(0);
        Appointment appt1 = Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(when)
                .duration(2.0)
                .status(AppointmentStatus.CONFIRMED)
                .build();
        appointmentRepository.save(appt1);

        var dto2 = new AppointmentRequestDto(
                doctor.getUserId(),
                when.plusHours(1),
                2.0,
                ""
        );
        String json2 = objectMapper.writeValueAsString(dto2);

        mvc.perform(post("/appointments")
                        .with(user(patient.getEmail()).roles("PATIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status")
                        .value("CANCELLED"));
    }

    @Test
    void cancelEndpoint_updatesStatusInDb() throws Exception {
        Appointment appt = Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(LocalDateTime.now().plusHours(3).withNano(0))
                .duration(1.0)
                .status(AppointmentStatus.CONFIRMED)
                .build();
        appt = appointmentRepository.save(appt);

        mvc.perform(patch("/appointments/" +
                        appt.getAppointmentId() +
                        "/cancel")
                        .with(user(patient.getEmail()).roles("PATIENT"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("CANCELLED"));

        Appointment updated = appointmentRepository
                .findById(appt.getAppointmentId()).get();
        assertThat(updated.getStatus())
                .isEqualTo(AppointmentStatus.CANCELLED);
    }
}