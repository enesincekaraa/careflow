package com.careflow.analyticsservice.model;

import io.hypersistence.tsid.TSID;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patient_events")
@Getter
public class PatientEvent {

    @Id
    private String id;

    @Column(name = "patient_id", nullable = false)
    private String patientId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String address;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(name = "received_at", nullable = false, updatable = false)
    private LocalDateTime receivedAt;

    protected PatientEvent() {
    }
    private PatientEvent(String id, String patientId, String name, String email,
                         String address, LocalDate dateOfBirth, LocalDateTime receivedAt) {
        this.id = id;
        this.patientId = patientId;
        this.name = name;
        this.email = email;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.receivedAt = receivedAt;
    }

    public static PatientEvent create(String patientId,String name, String email, String address, LocalDate dateOfBirth) {
        return new PatientEvent(
            TSID.fast().toString(),
            patientId,
            name,
            email,
            address,
            dateOfBirth,
            LocalDateTime.now()
        );
    }

}
