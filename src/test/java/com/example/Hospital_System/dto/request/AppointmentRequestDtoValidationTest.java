package com.example.Hospital_System.dto.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

class AppointmentRequestDtoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        ValidatorFactory f = Validation.buildDefaultValidatorFactory();
        validator = f.getValidator();
    }

    @Test
    void validDto_noViolations() {
        var dto = new AppointmentRequestDto(
                1L,
                LocalDateTime.now().plusDays(1),
                1.0,
                null
        );
        Set<ConstraintViolation<AppointmentRequestDto>> v =
                validator.validate(dto);
        assertThat(v).isEmpty();
    }

    @Test
    void pastAppointmentTime_violation() {
        var dto = new AppointmentRequestDto(
                1L,
                LocalDateTime.now().minusMinutes(1),
                1.0,
                null
        );
        Set<ConstraintViolation<AppointmentRequestDto>> v =
                validator.validate(dto);
        assertThat(v)
                .anySatisfy(cv -> assertThat(cv.getPropertyPath().toString())
                        .isEqualTo("appointmentTime"));
    }

    @Test
    void negativeDuration_violation() {
        var dto = new AppointmentRequestDto(
                1L,
                LocalDateTime.now().plusHours(1),
                -1.0,
                null
        );
        Set<ConstraintViolation<AppointmentRequestDto>> v =
                validator.validate(dto);
        assertThat(v)
                .anySatisfy(cv -> assertThat(cv.getPropertyPath().toString())
                        .isEqualTo("duration"));
    }
}