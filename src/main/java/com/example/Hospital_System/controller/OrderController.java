package com.example.Hospital_System.controller;

import com.example.Hospital_System.dto.request.OrderRequestDto;
import com.example.Hospital_System.dto.response.OrderResponseDto;
import com.example.Hospital_System.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {
    private final OrderService orderService;

    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping("/place")
    public ResponseEntity<OrderResponseDto> placeOrder(@RequestBody OrderRequestDto requestDto, @RequestParam Long patientId) {
        log.info("Patient {} is placing an order to pharmacy {}", patientId, requestDto.getPharmacyId());
        OrderResponseDto response = orderService.placeOrder(patientId, requestDto);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponseDto>> getMyOrders(@RequestParam Long patientId) {
        log.info("Fetching orders for patient {}", patientId);
        List<OrderResponseDto> orders = orderService.getOrderHistoryForPatient(patientId);
        return ResponseEntity.ok(orders);
    }

    @PreAuthorize("hasRole('PHARMACY')")
    @GetMapping("/pharmacy-orders")
    public ResponseEntity<List<OrderResponseDto>> getOrdersForPharmacy(@RequestParam Long pharmacyId) {
        log.info("Fetching orders for pharmacy {}", pharmacyId);
        List<OrderResponseDto> orders = orderService.getOrderHistoryForPharmacy(pharmacyId);
        return ResponseEntity.ok(orders);
    }

    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping("/cancel/{orderId}")
    public ResponseEntity<OrderResponseDto> cancelOrder(@PathVariable Long orderId,
                                                        @RequestParam Long patientId) {
        log.info("Patient {} is cancelling order {}", patientId, orderId);
        OrderResponseDto response = orderService.cancelOrder(patientId, orderId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<OrderResponseDto>> viewAllOrders() {
        log.info("Fetching all orders (admin)");
        List<OrderResponseDto> orders = orderService.viewAllOrders();
        return ResponseEntity.ok(orders);
    }
}
