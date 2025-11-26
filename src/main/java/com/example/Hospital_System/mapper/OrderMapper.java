package com.example.Hospital_System.mapper;

import com.example.Hospital_System.dto.request.OrderRequestDto;
import com.example.Hospital_System.dto.response.OrderResponseDto;
import com.example.Hospital_System.model.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class OrderMapper {
    public static OrderResponseDto toDto(Order order) {
        if (order == null) {
            return null;
        }

        OrderResponseDto dto = new OrderResponseDto();
        dto.setOrderId(order.getOrderId());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus().name());
        dto.setCreatedAt(order.getCreatedAt());

        if (order.getPharmacy() != null) {
            dto.setPharmacyId(order.getPharmacy().getUserId());
            dto.setPharmacyName(order.getPharmacy().getName());
        }
        if (order.getOrderItems() != null) {
            dto.setMedicineNames(
                    order.getOrderItems().stream()
                            .map(orderItem -> orderItem.getMedicine().getName())
                            .collect(Collectors.toList())
            );
        }

        return dto;
    }
    public static Order toEntity(OrderRequestDto requestDto, User patient, User pharmacy, List<Medicine> medicines) {
        if (requestDto == null || patient == null || pharmacy == null || medicines == null) {
            return null;
        }

        Order order = new Order();
        order.setPatient(patient);
        order.setPharmacy(pharmacy);
        order.setStatus(OrderStatus.PENDING);

        Map<Long, Integer> quantities = requestDto.getMedicineQuantities();

        List<OrderItem> orderItems = medicines.stream().map(medicine -> {
            OrderItem orderItem = new OrderItem();
            orderItem.setMedicine(medicine);
            orderItem.setOrder(order);

            int quantity = quantities.getOrDefault(medicine.getMedicineId(), 1);
            orderItem.setQuantity(quantity);

            orderItem.setPrice(medicine.getPrice() * quantity);
            return orderItem;
        }).collect(Collectors.toList());

        order.setOrderItems(orderItems);

        double totalAmount = orderItems.stream()
                .mapToDouble(OrderItem::getPrice)
                .sum();
        order.setTotalAmount(totalAmount);

        return order;
    }
}
