package com.example.Hospital_System.integration.controller;

import com.example.Hospital_System.dto.UserResponseDto;
import com.example.Hospital_System.dto.request.FollowUpNotesRequestDto;
import com.example.Hospital_System.dto.response.PrescriptionMedicineResponseDto;
import com.example.Hospital_System.dto.response.PrescriptionResponseDto;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.service.DoctorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureTestDatabase
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class DoctorControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DoctorService doctorService;

    private UserResponseDto samplePatient;
    private PrescriptionResponseDto samplePrescription;

    @BeforeEach
    void setUp() {
        samplePatient = UserResponseDto.builder()
                .id(200L)
                .name("John Doe")
                .email("john@example.com")
                .role(Role.PATIENT)
                .build();

        samplePrescription = PrescriptionResponseDto.builder()
                .prescriptionId(300L)
                .createdAt(LocalDateTime.now())
                .notes("Take twice daily")
                .doctorId(100L)
                .doctorName("Dr. Smith")
                .medicines(List.of(
                        PrescriptionMedicineResponseDto.builder()
                                .medicineId(1L)
                                .medicineName("Paracetamol")
                                .dosage("500mg")
                                .instructions("Take twice daily")
                                .build()
                ))
                .build();
    }

    @Test
    @WithMockUser(roles = {"DOCTOR"})
    void testGetMyPatients() throws Exception {
        when(doctorService.getMyPatients(100L)).thenReturn(List.of(samplePatient));

        mockMvc.perform(get("/doctor/{doctorId}/patients", 100L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(200L))
                .andExpect(jsonPath("$[0].name").value("John Doe"));
    }

    @Test
    @WithMockUser(roles = {"DOCTOR"})
    void testGetPatientHistory() throws Exception {
        when(doctorService.getPatientHistory(eq(100L), eq(200L)))
                .thenReturn(List.of(samplePrescription));

        mockMvc.perform(get("/doctor/{doctorId}/patients/{patientId}/history", 100L, 200L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].prescriptionId").value(300L))
                .andExpect(jsonPath("$[0].doctorName").value("Dr. Smith"))
                .andExpect(jsonPath("$[0].medicines[0].medicineName").value("Paracetamol"));
    }

    @Test
    @WithMockUser(roles = {"DOCTOR"})
    void testAddFollowUpNotes() throws Exception {
        FollowUpNotesRequestDto request = new FollowUpNotesRequestDto();
        request.setDoctorId(100L);
        request.setAppointmentId(400L);
        request.setNotes("Patient improving, continue meds");

        doNothing().when(doctorService).addFollowUpNotes(anyLong(), anyLong(), eq("Patient improving, continue meds"));

        mockMvc.perform(post("/doctor/appointments/follow-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("Follow-up notes added successfully"));
    }
}
