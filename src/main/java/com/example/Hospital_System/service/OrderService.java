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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {
    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponseDto placeOrder(Long patientId, OrderRequestDto requestDto) {
        log.info("Placing order for patientId: {}", patientId);

        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> {
                    log.error("Patient not found with id: {}", patientId);
                    return new ResourceNotFoundException("Patient not found with id: " + patientId);
                });

        User pharmacy = userRepository.findById(requestDto.getPharmacyId())
                .orElseThrow(() -> {
                    log.error("Pharmacy not found with id: {}", requestDto.getPharmacyId());
                    return new ResourceNotFoundException("Pharmacy not found with id: " + requestDto.getPharmacyId());
                });

        if (pharmacy.getRole() != Role.PHARMACY) {
            log.error("User with id {} is not a pharmacy", pharmacy.getUserId());
            throw new BadRequestException("Selected user is not a pharmacy");
        }

        List<Long> medicineIds = new ArrayList<>(requestDto.getMedicineQuantities().keySet());
        List<Medicine> medicines = medicineRepository.findAllById(medicineIds);

        for (Medicine med : medicines) {
            int requestedQty = requestDto.getMedicineQuantities().getOrDefault(med.getMedicineId(), 1);
            if (med.getStock() < requestedQty) {
                log.error("Insufficient stock for medicine {} (requested {}, available {})",
                        med.getName(), requestedQty, med.getStock());
                throw new IllegalArgumentException(
                        "Insufficient stock for medicine: " + med.getName());
            }
        }

        Order order = OrderMapper.toEntity(requestDto, patient, pharmacy, medicines);

        for (OrderItem item : order.getOrderItems()) {
            Medicine med = item.getMedicine();
            med.setStock(med.getStock() - item.getQuantity());
            medicineRepository.save(med);
        }

        order.setStatus(OrderStatus.PROCESSING);
        order.setCreatedAt(LocalDateTime.now());

        orderRepository.save(order);

        log.info("Order {} placed successfully for patientId {}", order.getOrderId(), patientId);
        return OrderMapper.toDto(order);
    }

    @Transactional
    public OrderResponseDto cancelOrder(Long patientId, Long orderId) {
        log.info("Patient {} attempting to cancel order {}", patientId, orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    log.error("Order not found: {}", orderId);
                    return new ResourceNotFoundException("Order not found with id: " + orderId);
                });

        if (!order.getPatient().getUserId().equals(patientId)) {
            log.error("Order {} does not belong to patient {}", orderId, patientId);
            throw new BadRequestException("You cannot cancel this order");
        }

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Order cannot be cancelled at this stage");
        }

        for (OrderItem item : order.getOrderItems()) {
            Medicine med = item.getMedicine();
            med.setStock(med.getStock() + item.getQuantity());
            medicineRepository.save(med);
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        log.info("Order {} cancelled successfully", orderId);
        return OrderMapper.toDto(order);
    }

    public List<OrderResponseDto> getOrderHistoryForPatient(Long patientId) {
        log.info("Fetching order history for patientId: {}", patientId);

        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        List<Order> orders = orderRepository.findByPatientUserId(patientId);
        log.info("Found {} orders for patientId {}", orders.size(), patientId);

        return orders.stream()
                .map(OrderMapper::toDto)
                .collect(Collectors.toList());
    }
    public List<OrderResponseDto> getOrderHistoryForPharmacy(Long pharmacyId) {
        log.info("Fetching order history for pharmacyId: {}", pharmacyId);

        User pharmacy = userRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found with id: " + pharmacyId));

        if (pharmacy.getRole() != Role.PHARMACY) {
            log.error("User with id {} is not a pharmacy", pharmacyId);
            throw new BadRequestException("User is not a pharmacy");
        }

        List<Order> orders = orderRepository.findByPharmacyUserId(pharmacyId);
        log.info("Found {} orders for pharmacyId {}", orders.size(), pharmacyId);

        return orders.stream()
                .map(OrderMapper::toDto)
                .collect(Collectors.toList());
    }


    public List<OrderResponseDto> viewAllOrders() {
        log.info("Fetching all orders for admin");

        List<Order> orders = orderRepository.findAll();
        log.info("Total {} orders found", orders.size());

        return orders.stream()
                .map(OrderMapper::toDto)
                .collect(Collectors.toList());
    }

    public OrderResponseDto getOrderById(Long orderId) {
        log.info("Fetching order with id: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        return OrderMapper.toDto(order);
    }
}
