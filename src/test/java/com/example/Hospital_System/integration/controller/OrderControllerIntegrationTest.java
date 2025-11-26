package com.example.Hospital_System.integration.controller;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import com.example.Hospital_System.dto.request.OrderRequestDto;
import com.example.Hospital_System.dto.response.OrderResponseDto;
import com.example.Hospital_System.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

@AutoConfigureTestDatabase
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class OrderControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService orderService;

    private OrderResponseDto sampleOrder;

    @BeforeEach
    void setUp() {
        sampleOrder = new OrderResponseDto();
        sampleOrder.setOrderId(101L);
        sampleOrder.setTotalAmount(150.0);
        sampleOrder.setStatus("PLACED");
        sampleOrder.setCreatedAt(LocalDateTime.now());
        sampleOrder.setPharmacyId(50L);
        sampleOrder.setPharmacyName("City Pharmacy");
        sampleOrder.setMedicineNames(List.of("Paracetamol", "Ibuprofen"));
    }

    @Test
    @WithMockUser(roles = {"PATIENT"})
    void testPlaceOrder() throws Exception {
        OrderRequestDto requestDto = new OrderRequestDto();
        requestDto.setPharmacyId(50L);
        requestDto.setMedicineQuantities(Map.of(1L, 2, 2L, 1));

        when(orderService.placeOrder(eq(10L), any(OrderRequestDto.class)))
                .thenReturn(sampleOrder);

        mockMvc.perform(post("/orders/place")
                        .param("patientId", "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(101L))
                .andExpect(jsonPath("$.pharmacyName").value("City Pharmacy"))
                .andExpect(jsonPath("$.medicineNames[0]").value("Paracetamol"));
    }

    @Test
    @WithMockUser(roles = {"PATIENT"})
    void testGetMyOrders() throws Exception {
        when(orderService.getOrderHistoryForPatient(10L))
                .thenReturn(List.of(sampleOrder));

        mockMvc.perform(get("/orders/my-orders")
                        .param("patientId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(101L));
    }

    @Test
    @WithMockUser(roles = {"PHARMACY"})
    void testGetOrdersForPharmacy() throws Exception {
        when(orderService.getOrderHistoryForPharmacy(50L))
                .thenReturn(List.of(sampleOrder));

        mockMvc.perform(get("/orders/pharmacy-orders")
                        .param("pharmacyId", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].pharmacyName").value("City Pharmacy"));
    }

    @Test
    @WithMockUser(roles = {"PATIENT"})
    void testCancelOrder() throws Exception {
        when(orderService.cancelOrder(10L, 101L))
                .thenReturn(sampleOrder);

        mockMvc.perform(post("/orders/cancel/{orderId}", 101L)
                        .param("patientId", "10")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLACED")); // sampleOrder has status=PLACED
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testViewAllOrders() throws Exception {
        when(orderService.viewAllOrders())
                .thenReturn(List.of(sampleOrder));

        mockMvc.perform(get("/orders/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(101L));
    }
}
