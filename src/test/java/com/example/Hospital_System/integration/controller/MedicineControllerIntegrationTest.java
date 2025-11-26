package com.example.Hospital_System.integration.controller;

import com.example.Hospital_System.dto.request.MedicineRequestDto;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.model.Medicine;
import com.example.Hospital_System.repository.UserRepository;
import com.example.Hospital_System.repository.MedicineRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class MedicineControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private MedicineRepository medicineRepository;

    private User pharmacy;
    private Medicine existingMedicine;

    @BeforeEach
    void setUp() {
        medicineRepository.deleteAll();
        userRepository.deleteAll();

        pharmacy = new User();
        pharmacy.setName("Test Pharmacy");
        pharmacy.setEmail("pharmacy@test.com");
        pharmacy.setPassword("password");
        pharmacy.setRole(Role.PHARMACY);
        pharmacy = userRepository.save(pharmacy);

        existingMedicine = new Medicine();
        existingMedicine.setName("Existing Medicine");
        existingMedicine.setStock(50);
        existingMedicine.setPrice(9.99);
        existingMedicine.setPharmacy(pharmacy);
        existingMedicine = medicineRepository.save(existingMedicine);
    }

    private String asJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    @WithMockUser(username = "pharmacyUser", roles = "PHARMACY")
    void createMedicine_Success() throws Exception {
        MedicineRequestDto dto = new MedicineRequestDto();
        dto.setPharmacyId(pharmacy.getUserId());

        dto.setName("Aspirin");
        dto.setStock(100);
        dto.setPrice(9.99);

        mockMvc.perform(post("/pharmacy/{pharmacyId}/medicines", pharmacy.getUserId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(dto))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.medicine.name").value("Aspirin"))
                .andExpect(jsonPath("$.medicine.stock").value(100));
    }

    @Test
    @WithMockUser(roles = "PHARMACY")
    void createMedicine_PharmacyIdMismatch() throws Exception {
        MedicineRequestDto dto = new MedicineRequestDto();
        dto.setPharmacyId(999L);
        dto.setName("Medicine");
        dto.setStock(10);
        dto.setPrice(5.50);

        mockMvc.perform(post("/pharmacy/{pharmacyId}/medicines", pharmacy.getUserId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(dto))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Pharmacy ID mismatch"));
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void createMedicine_Forbidden() throws Exception {
        MedicineRequestDto dto = new MedicineRequestDto();
        dto.setPharmacyId(pharmacy.getUserId());
        dto.setName("Medicine");
        dto.setStock(10);
        dto.setPrice(12.00);

        mockMvc.perform(post("/pharmacy/{pharmacyId}/medicines", pharmacy.getUserId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(dto))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "PHARMACY")
    void getAllMedicines() throws Exception {
        mockMvc.perform(get("/pharmacy/{pharmacyId}/medicines", pharmacy.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.medicines[0].name").value("Existing Medicine"));
    }

    @Test
    @WithMockUser(roles = "PHARMACY")
    void getMedicineById_Success() throws Exception {
        mockMvc.perform(get("/pharmacy/{pharmacyId}/medicines/{medicineId}",
                        pharmacy.getUserId(), existingMedicine.getMedicineId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.medicine.name").value("Existing Medicine"))
                .andExpect(jsonPath("$.medicine.stock").value(50));
    }

    @Test
    @WithMockUser(roles = "PHARMACY")
    void updateMedicine_Success() throws Exception {
        MedicineRequestDto dto = new MedicineRequestDto();
        dto.setPharmacyId(pharmacy.getUserId());
        dto.setName("Updated Medicine");
        dto.setStock(75);
        dto.setPrice(15.00);

        mockMvc.perform(put("/pharmacy/{pharmacyId}/medicines/{medicineId}",
                        pharmacy.getUserId(), existingMedicine.getMedicineId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(dto))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.medicine.name").value("Updated Medicine"))
                .andExpect(jsonPath("$.medicine.stock").value(75));
    }

    @Test
    @WithMockUser(roles = "PHARMACY")
    void updateMedicineStock_Invalid() throws Exception {
        mockMvc.perform(patch("/pharmacy/{pharmacyId}/medicines/{medicineId}/stock",
                        pharmacy.getUserId(), existingMedicine.getMedicineId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(Map.of("stock", -5)))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid stock value. Stock must be 0 or greater."));
    }

    @Test
    @WithMockUser(roles = "PHARMACY")
    void deleteMedicine_Success() throws Exception {
        Long id = existingMedicine.getMedicineId();

        mockMvc.perform(delete("/pharmacy/{pharmacyId}/medicines/{medicineId}", pharmacy.getUserId(), id)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Medicine deleted successfully"));

        assertFalse(medicineRepository.findById(id).isPresent());
    }

    @Test
    void createMedicine_Unauthorized() throws Exception {
        MedicineRequestDto dto = new MedicineRequestDto();
        dto.setPharmacyId(pharmacy.getUserId());
        dto.setName("Medicine");
        dto.setStock(10);
        dto.setPrice(7.25);

        mockMvc.perform(post("/pharmacy/{pharmacyId}/medicines", pharmacy.getUserId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(dto))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}
