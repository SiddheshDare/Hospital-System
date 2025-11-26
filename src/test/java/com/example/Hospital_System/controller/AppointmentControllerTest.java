package com.example.Hospital_System.controller;

import com.example.Hospital_System.dto.request.AppointmentRequestDto;
import com.example.Hospital_System.dto.response.AppointmentResponseDto;
import com.example.Hospital_System.exception.GlobalExceptionHandler;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.model.AppointmentStatus;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.UserRepository;
import com.example.Hospital_System.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AppointmentControllerTest {

    private MockMvc mvc;

    @Mock AppointmentService appointmentService;
    @Mock UserRepository   userRepository;
    @InjectMocks AppointmentController controller;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void postCreatesAppointment() throws Exception {
        LocalDateTime now = LocalDateTime.now().plusDays(1).withNano(0);
        String reqJson = """
          {"doctorId":1,"appointmentTime":"%s","duration":2.0,"notes":"meow"}
          """.formatted(now);

        User fakeUser = new User();
        fakeUser.setUserId(99L);
        fakeUser.setEmail("nour@gema.com");
        given(userRepository.findByEmail("nour@gema.com"))
                .willReturn(Optional.of(fakeUser));

        AppointmentResponseDto respDto = new AppointmentResponseDto(
                123L, 1L, "Dr. Cat", 99L, now, 2.0, "meow",
                AppointmentStatus.CONFIRMED
        );
        given(appointmentService.createAppointment(any(AppointmentRequestDto.class),
                eq(99L)))
                .willReturn(respDto);

        mvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(request -> {
                            request.setUserPrincipal(() -> "nour@gema.com");
                            return request;
                        })
                        .content(reqJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(123))
                .andExpect(jsonPath("$.doctorName").value("Dr. Cat"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void postUserNotFound_returns404() throws Exception {
        LocalDateTime now = LocalDateTime.now().plusDays(1).withNano(0);
        String reqJson = """
          {"doctorId":1,"appointmentTime":"%s","duration":1.0,"notes":""}
          """.formatted(now);

        // repository returns Optional<User>, so simulate not-found with Optional.empty()
        given(userRepository.findByEmail("safwat@gmail.com"))
                .willReturn(Optional.empty());

        mvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(request -> {
                            request.setUserPrincipal(() -> "safwat@gmail.com");
                            return request;
                        })
                        .content(reqJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void postInvalidPayload_returns400() throws Exception {
        LocalDateTime past = LocalDateTime.now().minusDays(1).withNano(0);
        String reqJson = """
          {"doctorId":1,"appointmentTime":"%s","duration":-5.0,"notes":""}
          """.formatted(past);

        // No need to stub userRepository.findByEmail() here:
        mvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(request -> {
                            request.setUserPrincipal(() -> "meow@meow.com");
                            return request;
                        })
                        .content(reqJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getByDoctorReturnsList() throws Exception {
        LocalDateTime start = LocalDateTime.now().minusDays(1).withNano(0);
        LocalDateTime end   = LocalDateTime.now().plusDays(1).withNano(0);
        AppointmentResponseDto dto1 = new AppointmentResponseDto(
                1L, 1L, "Dr Doctor", 2L,
                start.plusHours(1), 1.0, null,
                AppointmentStatus.CONFIRMED
        );
        given(appointmentService.getAppointmentsByDoctor(1L, start, end))
                .willReturn(List.of(dto1));

        mvc.perform(get("/appointments")
                        .param("doctorId", "1")
                        .param("start", start.toString())
                        .param("end", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].patientId").value(2));
    }

    @Test
    void getByDoctor_missingParams_returns400() throws Exception {
        mvc.perform(get("/appointments")
                        .param("doctorId", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getByDoctor_invalidDate_returns400() throws Exception {
        mvc.perform(get("/appointments")
                        .param("doctorId", "1")
                        .param("start", "not-a-date")
                        .param("end", "also-bad"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchCancel() throws Exception {
        AppointmentResponseDto dto = new AppointmentResponseDto(
                50L, 1L, "Dr Omar", 2L,
                LocalDateTime.now().plusDays(1), 1.0, null,
                AppointmentStatus.CANCELLED
        );
        given(appointmentService.cancelAppointment(50L))
                .willReturn(dto);

        mvc.perform(patch("/appointments/50/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void patchCancel_notFound_returns404() throws Exception {
        given(appointmentService.cancelAppointment(999L))
                .willThrow(new ResourceNotFoundException("not found"));

        mvc.perform(patch("/appointments/999/cancel"))
                .andExpect(status().isNotFound());
    }

    @Test
    void patchCancel_alreadyCancelled_returns400() throws Exception {
        given(appointmentService.cancelAppointment(50L))
                .willThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "already cancelled"));

        mvc.perform(patch("/appointments/50/cancel"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchCancel_completed_returns400() throws Exception {
        given(appointmentService.cancelAppointment(51L))
                .willThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "cannot cancel completed"));

        mvc.perform(patch("/appointments/51/cancel"))
                .andExpect(status().isBadRequest());
    }
}