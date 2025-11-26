package com.example.Hospital_System.model;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "Users")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private String phone;

    private String address;

    private String gender;

    private LocalDate dateOfBirth;

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "doctor")
    private List<Appointment> doctorAppointments;

    @OneToMany(mappedBy = "patient")
    private List<Appointment> patientAppointments;

    @OneToMany(mappedBy = "pharmacy")
    private List<Medicine> medicines;

    @OneToMany(mappedBy = "doctor")
    private List<Prescription> doctorPrescriptions;

    @OneToMany(mappedBy = "patient")
    private List<Prescription> patientPrescriptions;

    @OneToMany(mappedBy = "sender")
    private List<Message> sentMessages;

    @OneToMany(mappedBy = "receiver")
    private List<Message> receivedMessages;

    @OneToMany(mappedBy = "patient")
    private List<Order> patientOrders;

    @OneToMany(mappedBy = "pharmacy")
    private List<Order> pharmacyOrders;

}
