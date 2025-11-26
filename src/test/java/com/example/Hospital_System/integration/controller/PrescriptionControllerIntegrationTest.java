package com.example.Hospital_System.integration.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import com.example.Hospital_System.dto.request.PrescriptionRequestDto;
import com.example.Hospital_System.dto.response.PrescriptionMedicineResponseDto;
import com.example.Hospital_System.dto.response.PrescriptionResponseDto;
import com.example.Hospital_System.service.PrescriptionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
//@WebMvcTest(PrescriptionController.class)
public class PrescriptionControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PrescriptionService prescriptionService;

    private PrescriptionResponseDto prescriptionResponse;

    @BeforeEach
    void setUp() {
        PrescriptionMedicineResponseDto medDto = new PrescriptionMedicineResponseDto();
        medDto.setMedicineId(1L);
        medDto.setMedicineName("Paracetamol");
        medDto.setDosage("500mg");
        medDto.setInstructions("Take twice daily");

        prescriptionResponse = new PrescriptionResponseDto();
        prescriptionResponse.setPrescriptionId(100L);
        prescriptionResponse.setCreatedAt(LocalDateTime.now());
        prescriptionResponse.setNotes("Rest well");
        prescriptionResponse.setDoctorId(10L);
        prescriptionResponse.setDoctorName("Dr. Smith");
        prescriptionResponse.setMedicines(List.of(medDto));
    }

    @Test
    @WithMockUser(roles = {"DOCTOR"})
    void testCreatePrescription() throws Exception {
        PrescriptionRequestDto requestDto = new PrescriptionRequestDto();
        requestDto.setPatientId(20L);
        requestDto.setNotes("Take medicine after meals");

        when(prescriptionService.createPrescription(eq(10L), any(PrescriptionRequestDto.class)))
                .thenReturn(prescriptionResponse);

        mockMvc.perform(post("/prescription/doctor/{doctorId}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prescriptionId").value(100L))
                .andExpect(jsonPath("$.doctorName").value("Dr. Smith"))
                .andExpect(jsonPath("$.medicines[0].medicineName").value("Paracetamol"));
    }

    @Test
    @WithMockUser(roles = {"DOCTOR"})
    void testUpdatePrescription() throws Exception {
        PrescriptionRequestDto requestDto = new PrescriptionRequestDto();
        requestDto.setPatientId(20L);
        requestDto.setNotes("Updated notes");

        when(prescriptionService.updatePrescription(eq(10L), eq(100L), any(PrescriptionRequestDto.class)))
                .thenReturn(prescriptionResponse);

        mockMvc.perform(put("/prescription/{prescriptionId}/doctor/{doctorId}", 100L, 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prescriptionId").value(100L));
    }

    @Test
    @WithMockUser(roles = {"DOCTOR"})
    void testDeletePrescription() throws Exception {
        doNothing().when(prescriptionService).deletePrescription(10L, 100L);

        mockMvc.perform(delete("/prescription/{prescriptionId}/doctor/{doctorId}", 100L, 10L)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = {"DOCTOR"})
    void testGetDoctorPrescriptions() throws Exception {
        when(prescriptionService.getDoctorPrescriptions(10L))
                .thenReturn(List.of(prescriptionResponse));

        mockMvc.perform(get("/prescription/doctor/{doctorId}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].doctorName").value("Dr. Smith"));
    }

    @Test
    @WithMockUser(roles = {"PATIENT"})
    void testGetPatientPrescriptions() throws Exception {
        when(prescriptionService.getPatientPrescriptions(10L))
                .thenReturn(List.of(prescriptionResponse));

        mockMvc.perform(get("/prescription/patient/{patientId}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].doctorId").value(10L));
    }
}
