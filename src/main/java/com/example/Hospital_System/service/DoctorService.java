package com.example.Hospital_System.service;


import com.example.Hospital_System.dto.UserResponseDto;
import com.example.Hospital_System.dto.response.PrescriptionResponseDto;
import com.example.Hospital_System.exception.BadRequestException;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.PrescriptionMapper;
import com.example.Hospital_System.mapper.UserMapper;
import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.Prescription;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.AppointmentRepository;
import com.example.Hospital_System.repository.PrescriptionRepository;
import com.example.Hospital_System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.ResourceClosedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorService {
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;


    public List<UserResponseDto> getMyPatients(Long doctorId){
        log.info("Getting all patients that belong to doctor with id: " + doctorId);
        userRepository.findById(doctorId).orElseThrow(()-> new ResourceNotFoundException("Didn't find doctor with id: " + doctorId));
        Set<User> patients = appointmentRepository.findByDoctor_UserId(doctorId)
                                                    .stream()
                                                    .map(Appointment::getPatient)
                                                    .collect(Collectors.toSet());
        return patients.stream().map(UserMapper::toResponseDto).collect(Collectors.toList());
    }

    public List<PrescriptionResponseDto> getPatientHistory(Long doctorId , Long patientId){
        log.info("Getting patient history for patient with id: " + patientId);
        User doctor = userRepository.findById(doctorId).orElseThrow(()-> new ResourceNotFoundException("Didn't find doctor with id: " + doctorId));
        User patient = userRepository.findById(patientId).orElseThrow(()-> new ResourceNotFoundException("Didn't find patient with id: " + patientId));
        List<Prescription> prescriptions = prescriptionRepository.findByDoctor(doctor)
                                                                    .stream()
                                                                    .filter(p -> p.getPatient().getUserId().equals(patientId))
                                                                    .toList();
        return prescriptions.stream().map(PrescriptionMapper::toResponseDto).collect(Collectors.toList());
    }

    public void addFollowUpNotes(Long doctorId, Long appointmentId, String notes){
        log.info("adding a follow up note by doctor with id: "+ doctorId + " at appointment with id: " + appointmentId);
        User doctor = userRepository.findById(doctorId).orElseThrow(()-> new ResourceNotFoundException("Didn't find doctor with id: " + doctorId));
        Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow(()-> new ResourceNotFoundException("Didn't find appointment with id: "+ appointmentId));
        if(!appointment.getDoctor().getUserId().equals(doctorId)){
            throw new BadRequestException("Doctor is not assigned to this appointment");
        }
        appointment.setNotes(notes);
        appointmentRepository.save(appointment);
    }
}
