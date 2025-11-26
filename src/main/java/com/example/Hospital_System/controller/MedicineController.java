package com.example.Hospital_System.controller;

import com.example.Hospital_System.dto.request.MedicineRequestDto;
import com.example.Hospital_System.dto.response.MedicineResponseDto;
import com.example.Hospital_System.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pharmacy/{pharmacyId}/medicines")

public class MedicineController {

    @Autowired
    private MedicineService medicineService;


    @PostMapping
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Map<String, Object>> createMedicine(
            @PathVariable Long pharmacyId,
            @Valid @RequestBody MedicineRequestDto requestDto) {

        // Validate that pharmacyId in path matches requestDto
        if (!pharmacyId.equals(requestDto.getPharmacyId())) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Pharmacy ID mismatch");
            return ResponseEntity.badRequest().body(response);
        }

        MedicineResponseDto createdMedicine = medicineService.createMedicine(requestDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Medicine added successfully");
        response.put("medicine", createdMedicine);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // READ - Get all medicines
    @GetMapping
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Map<String, Object>> getAllMedicines(@PathVariable Long pharmacyId) {
        List<MedicineResponseDto> medicines = medicineService.getAllMedicinesByPharmacy(pharmacyId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("medicines", medicines);
        response.put("count", medicines.size());
        return ResponseEntity.ok(response);
    }

    // READ - Get medicine by ID
    @GetMapping("/{medicineId}")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Map<String, Object>> getMedicineById(
            @PathVariable Long pharmacyId,
            @PathVariable Long medicineId) {

        MedicineResponseDto medicine = medicineService.getMedicineById(pharmacyId, medicineId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("medicine", medicine);
        return ResponseEntity.ok(response);
    }

    // UPDATE - Update medicine
    @PutMapping("/{medicineId}")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Map<String, Object>> updateMedicine(
            @PathVariable Long pharmacyId,
            @PathVariable Long medicineId,
            @Valid @RequestBody MedicineRequestDto requestDto) {

        // Validate that pharmacyId in path matches requestDto
        if (!pharmacyId.equals(requestDto.getPharmacyId())) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Pharmacy ID mismatch");
            return ResponseEntity.badRequest().body(response);
        }

        MedicineResponseDto updatedMedicine = medicineService.updateMedicine(pharmacyId, medicineId, requestDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Medicine updated successfully");
        response.put("medicine", updatedMedicine);
        return ResponseEntity.ok(response);
    }

    // UPDATE - Update only stock (for quick inventory adjustments)
    @PatchMapping("/{medicineId}/stock")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Map<String, Object>> updateMedicineStock(
            @PathVariable Long pharmacyId,
            @PathVariable Long medicineId,
            @RequestBody Map<String, Integer> stockUpdate) {

        Integer newStock = stockUpdate.get("stock");
        if (newStock == null || newStock < 0) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid stock value. Stock must be 0 or greater.");
            return ResponseEntity.badRequest().body(response);
        }

        MedicineResponseDto updatedMedicine = medicineService.updateMedicineStock(pharmacyId, medicineId, newStock);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Medicine stock updated successfully");
        response.put("medicine", updatedMedicine);
        return ResponseEntity.ok(response);
    }

    // DELETE - Delete medicine
    @DeleteMapping("/{medicineId}")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Map<String, Object>> deleteMedicine(
            @PathVariable Long pharmacyId,
            @PathVariable Long medicineId) {

        medicineService.deleteMedicine(pharmacyId, medicineId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Medicine deleted successfully");
        return ResponseEntity.ok(response);
    }

    // SEARCH - Search medicines by name
    @GetMapping("/search")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Map<String, Object>> searchMedicines(
            @PathVariable Long pharmacyId,
            @RequestParam String name) {

        List<MedicineResponseDto> medicines = medicineService.searchMedicinesByName(pharmacyId, name);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("medicines", medicines);
        response.put("count", medicines.size());
        response.put("searchTerm", name);
        return ResponseEntity.ok(response);
    }

    // INVENTORY ALERTS - Get low stock medicines
    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Map<String, Object>> getLowStockMedicines(
            @PathVariable Long pharmacyId,
            @RequestParam(defaultValue = "10") Integer threshold) {

        List<MedicineResponseDto> medicines = medicineService.getLowStockMedicines(pharmacyId, threshold);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("medicines", medicines);
        response.put("count", medicines.size());
        response.put("threshold", threshold);
        return ResponseEntity.ok(response);
    }


}