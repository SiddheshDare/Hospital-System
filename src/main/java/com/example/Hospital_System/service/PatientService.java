package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.response.*;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.model.*;
import com.example.Hospital_System.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientService {
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    private final MedicineRepository medicineRepository;
    private final PrescriptionRepository prescriptionRepository;

    private final OrderRepository orderRepository;

    public List<DoctorScheduleDto> viewAvailableDoctorSchedules() {
        log.info("Fetching all doctors to view available schedules");

        List<User> doctors = userRepository.findByRole(Role.DOCTOR);
        if (doctors.isEmpty()) {
            log.warn("No doctors found in the system");
            throw new ResourceNotFoundException("No doctors available at the moment");
        }

        return doctors.stream()
                .map(doctor -> {
                    log.info("Fetching appointments for Doctor [{} - {}]", doctor.getUserId(), doctor.getName());

                    List<Appointment> bookedAppointments = appointmentRepository
                            .findByDoctor_UserId(doctor.getUserId())
                            .stream()
                            .filter(appt -> appt.getStatus() == AppointmentStatus.PENDING
                                    || appt.getStatus() == AppointmentStatus.CONFIRMED)
                            .toList();

                    Set<LocalDateTime> occupiedTimes = new HashSet<>();
                    for (Appointment appt : bookedAppointments) {
                        LocalDateTime start = appt.getAppointmentTime();
                        for (int i = 0; i < appt.getDuration(); i++) {
                            occupiedTimes.add(start.plusHours(i));
                        }
                    }

                    LocalDate today = LocalDate.now();
                    List<LocalDateTime> workingHours = IntStream.rangeClosed(9, 23)
                            .mapToObj(hour -> today.atTime(hour, 0))
                            .toList();

                    List<LocalDateTime> availableTimes = workingHours.stream()
                            .filter(time -> !occupiedTimes.contains(time))
                            .toList();

                    return new DoctorScheduleDto(
                            doctor.getUserId(),
                            doctor.getName(),
                            availableTimes
                    );
                })
                .toList();
    }

    public List<MedicineResponseDto> viewAvailableMedicines() {
        log.info("Fetching available medicines with stock > 0");

        List<Medicine> medicines;
        try {
            medicines = medicineRepository.findByStockGreaterThan(0);
        } catch (Exception ex) {
            log.error("Error while fetching available medicines", ex);
            throw new RuntimeException("Unable to fetch medicines at this time. Please try again later.");
        }

        if (medicines.isEmpty()) {
            log.warn("No available medicines found in stock");
            throw new ResourceNotFoundException("No medicines available in stock.");
        }

        log.info("Found {} medicines available in stock", medicines.size());
        return medicines.stream()
                .map(medicine -> new MedicineResponseDto(
                        medicine.getMedicineId(),
                        medicine.getName(),
                        medicine.getDescription(),
                        medicine.getPrice(),
                        medicine.getStock()
                ))
                .collect(Collectors.toList());
    }

}
