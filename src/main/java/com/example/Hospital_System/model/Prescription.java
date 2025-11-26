package com.example.Hospital_System.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "Prescriptions")
@Setter
@Getter
@NoArgsConstructor
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long prescriptionId;

    private LocalDateTime createdAt = LocalDateTime.now();
    private String notes;

    @ManyToOne
    @JoinColumn(name = "doctorId", nullable = false)
    private User doctor;

    @ManyToOne
    @JoinColumn(name = "patientId", nullable = false)
    private User patient;

    @OneToMany(mappedBy = "prescription", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PrescriptionMedicine> prescriptionMedicines;

}
