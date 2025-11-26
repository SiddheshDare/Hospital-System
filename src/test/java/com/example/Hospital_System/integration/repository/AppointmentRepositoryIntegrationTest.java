package com.example.Hospital_System.integration.repository;

import com.example.Hospital_System.model.Appointment;
import com.example.Hospital_System.model.AppointmentStatus;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.AppointmentRepository;
import com.example.Hospital_System.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest(
        properties = {
                "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.show-sql=true"
        }
)
@EntityScan("com.example.Hospital_System.model")
class AppointmentRepositoryIntegrationTest {

    @Autowired
    AppointmentRepository appointmentRepository;

    @Autowired
    UserRepository userRepository;

    @Test
    void findByDoctorUserIdAndAppointmentTimeBetween_returnsOnlyInRange() {
        User doc = new User();
        doc.setName("Doc");
        doc.setEmail("doc@int.test");
        doc.setPassword("pw");
        doc.setRole(Role.DOCTOR);
        doc = userRepository.save(doc);

        User pat = new User();
        pat.setName("Pat");
        pat.setEmail("pat@int.test");
        pat.setPassword("pw");
        pat.setRole(Role.PATIENT);
        pat = userRepository.save(pat);

        LocalDateTime base = LocalDateTime.now().withNano(0);

        Appointment inRange = new Appointment();
        inRange.setDoctor(doc);
        inRange.setPatient(pat);
        inRange.setAppointmentTime(base.plusHours(1));
        inRange.setDuration(1.0);
        inRange.setStatus(AppointmentStatus.PENDING);
        inRange = appointmentRepository.save(inRange);

        Appointment outRange = new Appointment();
        outRange.setDoctor(doc);
        outRange.setPatient(pat);
        outRange.setAppointmentTime(base.plusHours(5));
        outRange.setDuration(1.0);
        outRange.setStatus(AppointmentStatus.PENDING);
        appointmentRepository.save(outRange);

        List<Appointment> found = appointmentRepository
                .findByDoctorUserIdAndAppointmentTimeBetween(
                        doc.getUserId(),
                        base,
                        base.plusHours(2)
                );

        assertThat(found).containsExactly(inRange);
    }
}