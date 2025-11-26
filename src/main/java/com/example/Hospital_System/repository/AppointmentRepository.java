package com.example.Hospital_System.repository;

import java.time.LocalDateTime;
import java.util.List;
import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctor_UserId(Long doctorId);

    List<Appointment> findByDoctorUserIdAndAppointmentTimeBetween(
            Long doctorUserId,
            LocalDateTime start,
            LocalDateTime end
    );

    List<Appointment> findByDoctorUserId(Long doctorUserId);
    List<Appointment> findByPatientUserId(Long patientUserId);
}

