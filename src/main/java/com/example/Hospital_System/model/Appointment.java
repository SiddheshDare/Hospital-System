package com.example.Hospital_System.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "Appointments")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long appointmentId;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "doctorId", nullable = false)
    private User doctor;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "patientId", nullable = false)
    private User patient;

    @NotNull
    @Future
    @Column(nullable = false)
    private LocalDateTime appointmentTime;

    @Positive
    private Double duration;

    private String notes;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;
}