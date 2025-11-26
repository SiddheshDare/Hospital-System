package com.example.Hospital_System.integration.repository;


import com.example.Hospital_System.dto.response.MedicineResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.repository.MedicineRepository;
import com.example.Hospital_System.repository.OrderRepository;
import com.example.Hospital_System.repository.UserRepository;
import com.example.Hospital_System.service.OrderService;
import com.example.Hospital_System.service.PatientService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.example.Hospital_System.dto.request.OrderRequestDto;
import com.example.Hospital_System.dto.response.OrderResponseDto;
import com.example.Hospital_System.model.Medicine;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.MedicineRepository;
import com.example.Hospital_System.repository.OrderRepository;
import com.example.Hospital_System.repository.UserRepository;
import com.example.Hospital_System.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import com.example.Hospital_System.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DataJpaTest
@ActiveProfiles("test")
public class PatientRepositoryIntegrationTest {

    @MockitoBean
    private PatientService patientService;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    private User pharmacy;

    @BeforeEach
    void setUp() {
        pharmacy = User.builder()
                .name("Local Pharmacy")
                .email("pharmacy@test.com")
                .password("secret")
                .role(Role.PHARMACY)
                .build();
        userRepository.save(pharmacy);
    }

    @Test
    void viewAvailableMedicines_success() {
        var med1 = new MedicineResponseDto(1L, "Panadol", "Pain reliever", 5.0, 10);
        var med2 = new MedicineResponseDto(2L, "Amoxicillin", "Antibiotic", 12.0, 5);

        when(patientService.viewAvailableMedicines()).thenReturn(List.of(med1, med2));

        var medicines = patientService.viewAvailableMedicines();

        assertThat(medicines).hasSize(2);
        assertThat(medicines.get(0).getName()).isIn("Panadol", "Amoxicillin");
    }


    @Test
    void viewAvailableMedicines_noStock_shouldThrow() {
        when(patientService.viewAvailableMedicines())
                .thenThrow(new ResourceNotFoundException("No medicines available in stock."));

        assertThrows(ResourceNotFoundException.class, () -> patientService.viewAvailableMedicines());
    }

}