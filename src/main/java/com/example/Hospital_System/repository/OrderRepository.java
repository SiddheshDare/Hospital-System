package com.example.Hospital_System.repository;

import java.util.List;
import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByPatientUserId(Long patientId);
    List<Order> findByPharmacyUserId(Long pharmacyId);
}
