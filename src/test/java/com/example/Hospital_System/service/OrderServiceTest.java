package com.example.Hospital_System.service;
import com.example.Hospital_System.dto.request.OrderRequestDto;
import com.example.Hospital_System.dto.response.OrderResponseDto;
import com.example.Hospital_System.exception.BadRequestException;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.OrderMapper;
import com.example.Hospital_System.model.*;

import com.example.Hospital_System.repository.MedicineRepository;
import com.example.Hospital_System.repository.OrderRepository;
import com.example.Hospital_System.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService service;

    private User patient;
    private User pharmacy;
    private Medicine medicine;
    private OrderRequestDto requestDto;

    @BeforeEach
    void setup() {
        patient = new User();
        patient.setUserId(1L);
        patient.setName("Patient John");
        patient.setRole(Role.PATIENT);

        pharmacy = new User();
        pharmacy.setUserId(2L);
        pharmacy.setName("Pharmacy ABC");
        pharmacy.setRole(Role.PHARMACY);

        medicine = new Medicine();
        medicine.setMedicineId(10L);
        medicine.setName("Aspirin");
        medicine.setStock(100);
        medicine.setPrice(5.0);

        requestDto = new OrderRequestDto();
        requestDto.setPharmacyId(pharmacy.getUserId());
        requestDto.setMedicineQuantities(Map.of(medicine.getMedicineId(), 2));
    }

    @Test
    void testPlaceOrder_HappyPath() {
        when(userRepository.findById(patient.getUserId())).thenReturn(Optional.of(patient));
        when(userRepository.findById(pharmacy.getUserId())).thenReturn(Optional.of(pharmacy));
        when(medicineRepository.findAllById(List.of(medicine.getMedicineId()))).thenReturn(List.of(medicine));
        when(medicineRepository.save(any(Medicine.class))).thenReturn(medicine);

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setOrderId(100L);
            return o;
        });

        OrderResponseDto result = service.placeOrder(patient.getUserId(), requestDto);

        assertEquals(100L, result.getOrderId());
        assertEquals(List.of("Aspirin"), result.getMedicineNames());
    }

    @Test
    void testPlaceOrder_PatientNotFound() {
        when(userRepository.findById(patient.getUserId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.placeOrder(patient.getUserId(), requestDto));
    }

    @Test
    void testPlaceOrder_PharmacyNotFound() {
        when(userRepository.findById(patient.getUserId())).thenReturn(Optional.of(patient));
        when(userRepository.findById(pharmacy.getUserId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.placeOrder(patient.getUserId(), requestDto));
    }

    @Test
    void testPlaceOrder_PharmacyWrongRole() {
        User wrongRoleUser = new User();
        wrongRoleUser.setUserId(2L);
        wrongRoleUser.setRole(Role.PATIENT);

        when(userRepository.findById(patient.getUserId())).thenReturn(Optional.of(patient));
        when(userRepository.findById(pharmacy.getUserId())).thenReturn(Optional.of(wrongRoleUser));

        assertThrows(BadRequestException.class,
                () -> service.placeOrder(patient.getUserId(), requestDto));
    }

    @Test
    void testPlaceOrder_InsufficientStock() {
        medicine.setStock(1);

        when(userRepository.findById(patient.getUserId())).thenReturn(Optional.of(patient));
        when(userRepository.findById(pharmacy.getUserId())).thenReturn(Optional.of(pharmacy));
        when(medicineRepository.findAllById(List.of(medicine.getMedicineId()))).thenReturn(List.of(medicine));

        assertThrows(IllegalArgumentException.class,
                () -> service.placeOrder(patient.getUserId(), requestDto));
    }

    @Test
    void testCancelOrder_HappyPath() {
        Order order = OrderMapper.toEntity(requestDto, patient, pharmacy, List.of(medicine));
        order.setOrderId(200L);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findById(200L)).thenReturn(Optional.of(order));
        when(medicineRepository.save(any(Medicine.class))).thenReturn(medicine);
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderResponseDto result = service.cancelOrder(patient.getUserId(), 200L);

        assertEquals(OrderStatus.CANCELLED.name(), result.getStatus());
        verify(medicineRepository, times(1)).save(any(Medicine.class));
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testCancelOrder_Unauthorized() {
        Order order = OrderMapper.toEntity(requestDto, patient, pharmacy, List.of(medicine));
        order.setOrderId(201L);

        when(orderRepository.findById(201L)).thenReturn(Optional.of(order));

        assertThrows(BadRequestException.class,
                () -> service.cancelOrder(999L, 201L));
    }

    @Test
    void testGetOrderHistoryForPatient() {
        Order order = OrderMapper.toEntity(requestDto, patient, pharmacy, List.of(medicine));
        order.setOrderId(300L);

        when(userRepository.findById(patient.getUserId())).thenReturn(Optional.of(patient));
        when(orderRepository.findByPatientUserId(patient.getUserId())).thenReturn(List.of(order));

        List<OrderResponseDto> results = service.getOrderHistoryForPatient(patient.getUserId());

        assertEquals(1, results.size());
        assertEquals(300L, results.get(0).getOrderId());
    }

    @Test
    void testGetOrderHistoryForPharmacy_WrongRole() {
        User wrongRoleUser = new User();
        wrongRoleUser.setUserId(pharmacy.getUserId());
        wrongRoleUser.setRole(Role.PATIENT);

        when(userRepository.findById(pharmacy.getUserId())).thenReturn(Optional.of(wrongRoleUser));

        assertThrows(BadRequestException.class,
                () -> service.getOrderHistoryForPharmacy(pharmacy.getUserId()));
    }

    @Test
    void testViewAllOrders() {
        Order order = OrderMapper.toEntity(requestDto, patient, pharmacy, List.of(medicine));
        order.setOrderId(400L);

        when(orderRepository.findAll()).thenReturn(List.of(order));

        List<OrderResponseDto> results = service.viewAllOrders();

        assertEquals(1, results.size());
        assertEquals(400L, results.get(0).getOrderId());
    }

    @Test
    void testGetOrderById() {
        Order order = OrderMapper.toEntity(requestDto, patient, pharmacy, List.of(medicine));
        order.setOrderId(500L);

        when(orderRepository.findById(500L)).thenReturn(Optional.of(order));

        OrderResponseDto result = service.getOrderById(500L);

        assertEquals(500L, result.getOrderId());
    }
}