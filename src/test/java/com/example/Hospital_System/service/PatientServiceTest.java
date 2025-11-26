package com.example.Hospital_System.service;
import com.example.Hospital_System.dto.request.OrderRequestDto;
import com.example.Hospital_System.dto.response.DoctorScheduleDto;
import com.example.Hospital_System.dto.response.MedicineResponseDto;
import com.example.Hospital_System.dto.response.OrderResponseDto;
import com.example.Hospital_System.exception.BadRequestException;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.OrderMapper;
import com.example.Hospital_System.model.*;

import com.example.Hospital_System.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private MedicineRepository medicineRepository;
    @Mock
    private PrescriptionRepository prescriptionRepository;
    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private PatientService service;

    private User doctor;

    @BeforeEach
    void setup() {
        doctor = new User();
        doctor.setUserId(1L);
        doctor.setName("Dr. Alice");
        doctor.setRole(Role.DOCTOR);
    }

    @Test
    void testViewAvailableDoctorSchedules_HappyPath() {
        when(userRepository.findByRole(Role.DOCTOR)).thenReturn(List.of(doctor));

        Appointment appt1 = new Appointment();
        appt1.setAppointmentTime(LocalDateTime.of(LocalDate.now(), LocalTime.of(10, 0)));
        appt1.setDuration(2.0);
        appt1.setStatus(AppointmentStatus.PENDING);

        when(appointmentRepository.findByDoctor_UserId(doctor.getUserId()))
                .thenReturn(List.of(appt1));

        List<DoctorScheduleDto> schedules = service.viewAvailableDoctorSchedules();

        assertEquals(1, schedules.size());
        DoctorScheduleDto dto = schedules.get(0);
        assertEquals(doctor.getUserId(), dto.getDoctorId());
        assertEquals(doctor.getName(), dto.getDoctorName());
        // The unavailable hours (10 and 11) should not appear
        assertFalse(dto.getAvailableTimes().contains(appt1.getAppointmentTime()));
        assertFalse(dto.getAvailableTimes().contains(appt1.getAppointmentTime().plusHours(1)));
    }

    @Test
    void testViewAvailableDoctorSchedules_NoDoctors() {
        when(userRepository.findByRole(Role.DOCTOR)).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> service.viewAvailableDoctorSchedules());
    }

    @Test
    void testViewAvailableMedicines_HappyPath() {
        Medicine med1 = new Medicine();
        med1.setMedicineId(100L);
        med1.setName("Aspirin");
        med1.setDescription("Painkiller");
        med1.setPrice(5.0);
        med1.setStock(10);

        when(medicineRepository.findByStockGreaterThan(0)).thenReturn(List.of(med1));

        List<MedicineResponseDto> result = service.viewAvailableMedicines();

        assertEquals(1, result.size());
        MedicineResponseDto dto = result.get(0);
        assertEquals(med1.getMedicineId(), dto.getMedicineId());
        assertEquals(med1.getName(), dto.getName());
        assertEquals(med1.getDescription(), dto.getDescription());
        assertEquals(med1.getPrice(), dto.getPrice());
        assertEquals(med1.getStock(), dto.getStock());
    }

    @Test
    void testViewAvailableMedicines_NoStock() {
        when(medicineRepository.findByStockGreaterThan(0)).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> service.viewAvailableMedicines());
    }

    @Test
    void testViewAvailableMedicines_RepositoryThrows() {
        when(medicineRepository.findByStockGreaterThan(0)).thenThrow(new RuntimeException("DB down"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.viewAvailableMedicines());
        assertTrue(ex.getMessage().contains("Unable to fetch medicines"));
    }
}
