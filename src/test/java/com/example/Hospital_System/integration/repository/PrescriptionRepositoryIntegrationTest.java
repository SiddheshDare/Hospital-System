package com.example.Hospital_System.integration.repository;

import com.example.Hospital_System.model.Medicine;
import com.example.Hospital_System.model.Prescription;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.MedicineRepository;
import com.example.Hospital_System.repository.PrescriptionRepository;
import com.example.Hospital_System.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
@DataJpaTest
@ActiveProfiles("test")
public class PrescriptionRepositoryIntegrationTest {
    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private UserRepository userRepository;

    private User pharmacy;
    private Medicine med1, med2;

    @BeforeEach
    void setUp() {
        pharmacy = new User();
        pharmacy.setName("Pharmacy A");
        pharmacy.setEmail("pharmacy@example.com");
        pharmacy.setPassword("pass123");
        pharmacy.setRole(com.example.Hospital_System.model.Role.PHARMACY);
        userRepository.save(pharmacy);

        med1 = new Medicine();
        med1.setName("Aspirin");
        med1.setDescription("Pain killer");
        med1.setPrice(10.0);
        med1.setStock(50);
        med1.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        med1.setPharmacy(pharmacy);

        med2 = new Medicine();
        med2.setName("Ibuprofen");
        med2.setDescription("Anti-inflammatory");
        med2.setPrice(15.0);
        med2.setStock(30);
        med2.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        med2.setPharmacy(pharmacy);

        medicineRepository.save(med1);
        medicineRepository.save(med2);
    }

    @Test
    void testFindAllMedicines() {
        List<Medicine> medicines = medicineRepository.findAll();
        assertThat(medicines).hasSize(2);
        assertThat(medicines).extracting("name").containsExactlyInAnyOrder("Aspirin", "Ibuprofen");
    }

    @Test
    void testFindById() {
        Medicine found = medicineRepository.findById(med1.getMedicineId()).orElse(null);
        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo("Aspirin");
    }

    @Test
    void testDeleteMedicine() {
        medicineRepository.delete(med1);
        List<Medicine> medicines = medicineRepository.findAll();
        assertThat(medicines).hasSize(1);
        assertThat(medicines.get(0).getName()).isEqualTo("Ibuprofen");
    }

}
