package com.example.Hospital_System.mapper;

import com.example.Hospital_System.dto.request.MedicineRequestDto;
import com.example.Hospital_System.dto.response.MedicineResponseDto;
import com.example.Hospital_System.model.Medicine;
import org.springframework.stereotype.Component;

@Component
public class MedicineMapper {

    public MedicineResponseDto toResponseDto(Medicine medicine) {
        if (medicine == null) {
            return null;
        }

        return MedicineResponseDto.builder()
                .medicineId(medicine.getMedicineId())
                .name(medicine.getName())
                .description(medicine.getDescription())
                .price(medicine.getPrice())
                .stock(medicine.getStock())
                .build();
    }

    public Medicine toEntity(MedicineRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }

        Medicine medicine = new Medicine();
        medicine.setName(requestDto.getName());
        medicine.setDescription(requestDto.getDescription());
        medicine.setPrice(requestDto.getPrice());
        medicine.setStock(requestDto.getStock());

        return medicine;
    }

    public void updateEntityFromDto(Medicine medicine, MedicineRequestDto requestDto) {
        if (medicine == null || requestDto == null) {
            return;
        }

        medicine.setName(requestDto.getName());
        medicine.setDescription(requestDto.getDescription());
        medicine.setPrice(requestDto.getPrice());
        medicine.setStock(requestDto.getStock());
    }
}

