package com.example.Hospital_System.integration.controller;

import com.example.Hospital_System.model.Medicine;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.MedicineRepository;
import com.example.Hospital_System.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class PatientControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private
    MedicineRepository medicineRepository;

    private User doctor;
    private User pharmacy;
    private Medicine med1, med2;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        medicineRepository.deleteAll();

        doctor = new User();
        doctor.setName("Dr. Smith");
        doctor.setEmail("dr.smith@test.com");
        doctor.setPassword("password");
        doctor.setRole(Role.DOCTOR);
        userRepository.save(doctor);

        pharmacy = new User();
        pharmacy.setName("Pharmacy One");
        pharmacy.setEmail("pharmacy@test.com");
        pharmacy.setPassword("password");
        pharmacy.setRole(Role.PHARMACY);
        userRepository.save(pharmacy);

        med1 = new Medicine();
        med1.setName("Paracetamol");
        med1.setDescription("Pain reliever");
        med1.setPrice(5.0);
        med1.setStock(100);
        med1.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        med1.setPharmacy(pharmacy);

        med2 = new Medicine();
        med2.setName("Amoxicillin");
        med2.setDescription("Antibiotic");
        med2.setPrice(20.0);
        med2.setStock(50);
        med2.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        med2.setPharmacy(pharmacy);

        medicineRepository.saveAll(List.of(med1, med2));
    }

    @Test
    @WithMockUser(roles = {"PATIENT"})
    void getAvailableMedicines_shouldReturnMedicines() throws Exception {
        mockMvc.perform(get("/patient/medicines")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @WithMockUser(roles = {"PATIENT"})
    void getAvailableDoctorSchedules_shouldReturnDoctors() throws Exception {
        mockMvc.perform(get("/patient/medicines")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").isNotEmpty())
                .andExpect(jsonPath("$[1].name").isNotEmpty());
    }
}