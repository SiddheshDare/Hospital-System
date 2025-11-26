package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.request.MedicineRequestDto;
import com.example.Hospital_System.dto.response.MedicineResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.MedicineMapper;
import com.example.Hospital_System.model.Medicine;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.MedicineRepository;
import com.example.Hospital_System.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;



@ExtendWith(MockitoExtension.class)
class MedicineServiceTest {

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private MedicineMapper medicineMapper;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MedicineService medicineService;

    private Medicine medicine;
    private MedicineRequestDto requestDto;
    private MedicineResponseDto responseDto;
    private User pharmacy;

    @BeforeEach
    void setUp() {



        pharmacy = new User();
        pharmacy.setUserId(1L);
        pharmacy.setName("City Pharmacy");
        pharmacy.setEmail("pharmacy@example.com");
        pharmacy.setPassword("pharmacypass");
        pharmacy.setRole(Role.PHARMACY);


        medicine = new Medicine();
        medicine.setMedicineId(1L);
        medicine.setName("Aspirin");
        medicine.setStock(20);
        medicine.setPharmacy(pharmacy);


        requestDto = new MedicineRequestDto();
        requestDto.setPharmacyId(1L);
        requestDto.setName("Aspirin");
        requestDto.setStock(20);


        responseDto = MedicineResponseDto.builder()
                .medicineId(1L)
                .name("Aspirin")
                .stock(20)
                .build();
    }

    @Test
    void testCreateMedicine() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(pharmacy));

        when(medicineMapper.toEntity(requestDto)).thenReturn(medicine);
        when(medicineRepository.save(any(Medicine.class))).thenReturn(medicine);
        when(medicineMapper.toResponseDto(medicine)).thenReturn(responseDto);

        MedicineResponseDto result = medicineService.createMedicine(requestDto);

        assertNotNull(result);
        assertEquals("Aspirin", result.getName());
        verify(medicineRepository, times(1)).save(any(Medicine.class));
    }


    @Test
    void testGetAllMedicinesByPharmacy() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(pharmacy));
        when(medicineRepository.findByPharmacy(pharmacy))
                .thenReturn(Arrays.asList(medicine));
        when(medicineMapper.toResponseDto(medicine)).thenReturn(responseDto);

        List<MedicineResponseDto> result = medicineService.getAllMedicinesByPharmacy(1L);

        assertEquals(1, result.size());
        assertEquals("Aspirin", result.get(0).getName());
    }


    @Test
    void testGetMedicineById_found() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(pharmacy));
        when(medicineRepository.findByMedicineIdAndPharmacy(1L, pharmacy))
                .thenReturn(Optional.of(medicine));
        when(medicineMapper.toResponseDto(medicine)).thenReturn(responseDto);

        MedicineResponseDto result = medicineService.getMedicineById(1L, 1L);

        assertNotNull(result);
        assertEquals("Aspirin", result.getName());
    }

    @Test
    void testGetMedicineById_notFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(pharmacy));
        when(medicineRepository.findByMedicineIdAndPharmacy(99L, pharmacy))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                medicineService.getMedicineById(1L, 99L)
        );
    }


    @Test
    void testUpdateMedicine() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(pharmacy));
        when(medicineRepository.findByMedicineIdAndPharmacy(1L, pharmacy))
                .thenReturn(Optional.of(medicine));
        doAnswer(invocation -> {
            medicine.setName(requestDto.getName());
            return null;
        }).when(medicineMapper).updateEntityFromDto(medicine, requestDto);
        when(medicineRepository.save(medicine)).thenReturn(medicine);
        when(medicineMapper.toResponseDto(medicine)).thenReturn(responseDto);

        MedicineResponseDto result = medicineService.updateMedicine(1L, 1L, requestDto);

        assertEquals("Aspirin", result.getName());
        verify(medicineRepository, times(1)).save(medicine);
    }


    @Test
    void testDeleteMedicine() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(pharmacy));
        when(medicineRepository.findByMedicineIdAndPharmacy(1L, pharmacy))
                .thenReturn(Optional.of(medicine));

        medicineService.deleteMedicine(1L, 1L);

        verify(medicineRepository, times(1)).delete(medicine);
    }

    @Test
    void testDeleteMedicine_notFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(pharmacy));
        when(medicineRepository.findByMedicineIdAndPharmacy(99L, pharmacy))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                medicineService.deleteMedicine(1L, 99L)
        );
    }
}
