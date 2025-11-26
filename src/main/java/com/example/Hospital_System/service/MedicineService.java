package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.request.MedicineRequestDto;
import com.example.Hospital_System.dto.response.MedicineResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.MedicineMapper;
import com.example.Hospital_System.model.Medicine;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.MedicineRepository;
import com.example.Hospital_System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;
    private final MedicineMapper medicineMapper;

    // CREATE - Add new medicine
    @Transactional
    public MedicineResponseDto createMedicine(MedicineRequestDto requestDto) {
        // Find pharmacy
        User pharmacy = userRepository.findById(requestDto.getPharmacyId())
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "ID", requestDto.getPharmacyId()));

        // Convert DTO to entity
        Medicine medicine = medicineMapper.toEntity(requestDto);
        medicine.setPharmacy(pharmacy);
        medicine.setCreatedAt(Timestamp.from(Instant.now()));

        // Save and return response
        Medicine savedMedicine = medicineRepository.save(medicine);
        return medicineMapper.toResponseDto(savedMedicine);
    }

    // READ - Get all medicines for a pharmacy
    public List<MedicineResponseDto> getAllMedicinesByPharmacy(Long pharmacyId) {
        User pharmacy = userRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "ID", pharmacyId));

        List<Medicine> medicines = medicineRepository.findByPharmacy(pharmacy);
        return medicines.stream()
                .map(medicineMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    // READ - Get medicine by ID
    public MedicineResponseDto getMedicineById(Long pharmacyId, Long medicineId) {
        User pharmacy = userRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "ID", pharmacyId));

        Medicine medicine = medicineRepository.findByMedicineIdAndPharmacy(medicineId, pharmacy)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "ID", medicineId));

        return medicineMapper.toResponseDto(medicine);
    }

    // UPDATE - Update medicine
    @Transactional
    public MedicineResponseDto updateMedicine(Long pharmacyId, Long medicineId, MedicineRequestDto requestDto) {
        User pharmacy = userRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "ID", pharmacyId));

        Medicine existingMedicine = medicineRepository.findByMedicineIdAndPharmacy(medicineId, pharmacy)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "ID", medicineId));

        // Update entity with new data
        medicineMapper.updateEntityFromDto(existingMedicine, requestDto);

        Medicine updatedMedicine = medicineRepository.save(existingMedicine);
        return medicineMapper.toResponseDto(updatedMedicine);
    }

    // UPDATE - Update only stock quantity
    @Transactional
    public MedicineResponseDto updateMedicineStock(Long pharmacyId, Long medicineId, Integer newStock) {
        User pharmacy = userRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "ID", pharmacyId));

        Medicine medicine = medicineRepository.findByMedicineIdAndPharmacy(medicineId, pharmacy)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "ID", medicineId));

        if (newStock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }

        medicine.setStock(newStock);
        Medicine updatedMedicine = medicineRepository.save(medicine);
        return medicineMapper.toResponseDto(updatedMedicine);
    }

    // DELETE - Delete medicine
    @Transactional
    public void deleteMedicine(Long pharmacyId, Long medicineId) {
        User pharmacy = userRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "ID", pharmacyId));

        Medicine medicine = medicineRepository.findByMedicineIdAndPharmacy(medicineId, pharmacy)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "ID", medicineId));

        medicineRepository.delete(medicine);
    }

    // SEARCH - Search medicines by name
    public List<MedicineResponseDto> searchMedicinesByName(Long pharmacyId, String name) {
        User pharmacy = userRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "ID", pharmacyId));

        List<Medicine> medicines = medicineRepository.findByPharmacyAndNameContainingIgnoreCase(pharmacy, name);
        return medicines.stream()
                .map(medicineMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    // INVENTORY - Get low stock medicines
    public List<MedicineResponseDto> getLowStockMedicines(Long pharmacyId, Integer threshold) {
        User pharmacy = userRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "ID", pharmacyId));

        List<Medicine> medicines = medicineRepository.findLowStockMedicines(pharmacy, threshold);
        return medicines.stream()
                .map(medicineMapper::toResponseDto)
                .collect(Collectors.toList());
    }


}
