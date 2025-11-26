package com.example.Hospital_System.repository;

import com.example.Hospital_System.model.Medicine;
import com.example.Hospital_System.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByStockGreaterThan(int stock);

    List<Medicine> findByPharmacy(User pharmacy);


    // Find medicine by ID and pharmacy (for security)
    Optional<Medicine> findByMedicineIdAndPharmacy(Long medicineId, User pharmacy);


    @Query("SELECT m FROM Medicine m WHERE m.pharmacy = :pharmacy AND LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Medicine> findByPharmacyAndNameContainingIgnoreCase(@Param("pharmacy") User pharmacy, @Param("name") String name);


    @Query("SELECT m FROM Medicine m WHERE m.pharmacy = :pharmacy AND m.stock <= :threshold")
    List<Medicine> findLowStockMedicines(@Param("pharmacy") User pharmacy, @Param("threshold") Integer threshold);
}