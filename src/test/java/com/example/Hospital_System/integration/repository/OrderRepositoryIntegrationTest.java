package com.example.Hospital_System.integration.repository;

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
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(OrderService.class)
public class OrderRepositoryIntegrationTest {
//    @MockitoBean
//    private OrderService orderService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MedicineRepository medicineRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderService orderService;
    private User patient;
    private User pharmacy;
    private Medicine med1, med2;

    @BeforeEach
    void setUp() {
        patient = new User();
        patient.setName("John Doe");
        patient.setEmail("john@example.com");
        patient.setPassword("pass123");
        patient.setRole(Role.PATIENT);
        userRepository.save(patient);

        pharmacy = new User();
        pharmacy.setName("Pharmacy One");
        pharmacy.setEmail("pharmacy@example.com");
        pharmacy.setPassword("pharma123");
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

        medicineRepository.save(med1);
        medicineRepository.save(med2);
    }

    @Test
    void testPlaceOrderAndFetchFromRepository() {
        Map<Long, Integer> medicineQuantities = new HashMap<>();
        medicineQuantities.put(med1.getMedicineId(), 2);
        medicineQuantities.put(med2.getMedicineId(), 1);

        OrderRequestDto requestDto = new OrderRequestDto();
        requestDto.setPharmacyId(pharmacy.getUserId());
        requestDto.setMedicineQuantities(medicineQuantities);

        OrderResponseDto response = orderService.placeOrder(patient.getUserId(), requestDto);

        assertThat(response).isNotNull();
        assertThat(response.getOrderId()).isNotNull();
        assertThat(response.getPharmacyId()).isEqualTo(pharmacy.getUserId());
        assertThat(response.getMedicineNames()).containsExactlyInAnyOrder("Paracetamol", "Amoxicillin");

        assertThat(orderRepository.findAll()).hasSize(1);
    }

    @Test
    void testCancelOrder() {
        Map<Long, Integer> medicineQuantities = new HashMap<>();
        medicineQuantities.put(med1.getMedicineId(), 1);

        OrderRequestDto requestDto = new OrderRequestDto();
        requestDto.setPharmacyId(pharmacy.getUserId());
        requestDto.setMedicineQuantities(medicineQuantities);

        OrderResponseDto placedOrder = orderService.placeOrder(patient.getUserId(), requestDto);

        OrderResponseDto cancelledOrder = orderService.cancelOrder(patient.getUserId(), placedOrder.getOrderId());

        assertThat(cancelledOrder).isNotNull();
        assertThat(cancelledOrder.getStatus()).isEqualTo("CANCELLED");

        assertThat(orderRepository.findById(placedOrder.getOrderId()))
                .get()
                .extracting("status")
                .isEqualTo(com.example.Hospital_System.model.OrderStatus.CANCELLED);
    }

    @Test
    void testOrderHistoryForPatient() {
        // Place an order
        Map<Long, Integer> medicineQuantities = new HashMap<>();
        medicineQuantities.put(med1.getMedicineId(), 1);

        OrderRequestDto requestDto = new OrderRequestDto();
        requestDto.setPharmacyId(pharmacy.getUserId());
        requestDto.setMedicineQuantities(medicineQuantities);

        orderService.placeOrder(patient.getUserId(), requestDto);

        List<OrderResponseDto> history = orderService.getOrderHistoryForPatient(patient.getUserId());
        assertThat(history).hasSize(1);
        assertThat(history.get(0).getPharmacyName()).isEqualTo("Pharmacy One");
    }
}