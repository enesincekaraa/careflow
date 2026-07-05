package com.careflow.analyticsservice.event;

import java.time.LocalDate;

public record PatientCreatedEvent(
        String patientId,
        String name,
        String email,
        String address,
        LocalDate dateOfBirth
) {
}
