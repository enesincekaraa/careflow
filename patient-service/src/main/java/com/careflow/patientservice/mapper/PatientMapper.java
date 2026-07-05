package com.careflow.patientservice.mapper;

import com.careflow.patientservice.model.Patient;
import com.careflow.patientservice.model.PatientResponseDTO;

public class PatientMapper {

    public static PatientResponseDTO toResponseDTO(Patient patient) {
        return new PatientResponseDTO(
                patient.getId(),
                patient.getName(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getDateOfBirth()
        );
    }
}
