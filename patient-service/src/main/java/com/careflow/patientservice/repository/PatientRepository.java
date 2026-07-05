package com.careflow.patientservice.repository;

import com.careflow.patientservice.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient,String> {

    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, String id);
    Optional<Patient> findByEmail(String email);
}
